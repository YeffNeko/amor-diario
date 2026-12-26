package com.example.amordiario.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class AutoSleepTrackerState(
    val enabled: Boolean = true,
    val windowStartMinutes: Int = SleepDetectionLogic.localFallbackBedtimeMinutes(),
    val windowEndMinutes: Int = SleepDetectionLogic.DEFAULT_WINDOW_END_MIN,
    val windowCustomized: Boolean = false,
    val recentActivityMillis: List<Long> = emptyList(),
    val candidateBedMillis: Long = 0L,
    val pendingWakeMillis: Long = 0L,
    val lastActivityMillis: Long = 0L,
    val lastSyncedDayKey: String = "",
    val manualDayKey: String = "",
    val pendingSyncDayKey: String = "",
    val pendingSyncBedMinutes: Int = -1,
    val pendingSyncWakeMinutes: Int = -1,
    val pendingSyncNote: String = "",
    val lastDetectedSummary: String = ""
) {
    val hasPendingSync: Boolean
        get() = pendingSyncDayKey.isNotBlank() && pendingSyncBedMinutes in 0..1439 && pendingSyncWakeMinutes in 0..1439
}

data class DetectedSleepCandidate(
    val dayKey: String,
    val bedTimeMinutes: Int,
    val wakeTimeMinutes: Int,
    val durationMinutes: Int,
    val quality: SleepQualityLevel,
    val bedMillis: Long,
    val wakeMillis: Long
)

data class AutoSleepTransition(
    val nextState: AutoSleepTrackerState,
    val detectedCandidate: DetectedSleepCandidate? = null,
    val shouldScheduleSync: Boolean = false,
    val delayMinutes: Long = 0L
)

object SleepDetectionLogic {
    const val DEFAULT_WINDOW_START_MIN = 22 * 60 + 30 // 22:30 adaptive base (replaces fixed 21:00)
    const val DEFAULT_WINDOW_END_MIN = 12 * 60   // 12:00

    const val MIN_PAUSE_IGNORE_MS = 30 * 60_000L // Ignore short locks/pauses < 30 min
    const val MIN_SLEEP_DURATION_MS = 90 * 60_000L // Minimum continuous rest to log automatically
    const val MAX_SLEEP_DURATION_MS = 15 * 60 * 60_000L // Cap outliers

    /**
     * Derives a gentle local-timezone bedtime fallback based on day of week
     * (22:30 Sun-Thu, 23:00 Fri-Sat) so no rigid 21:00 default is ever imposed.
     */
    fun localFallbackBedtimeMinutes(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Int {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.FRIDAY, Calendar.SATURDAY -> 23 * 60
            else -> 22 * 60 + 30
        }
    }

    fun minuteOfDayFromMillis(
        timestampMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Int {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = timestampMillis }
        return (cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)).coerceIn(0, 1439)
    }

    fun dayKeyFromMillis(
        timestampMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            this.timeZone = timeZone
        }
        return fmt.format(Date(timestampMillis))
    }

    fun isWithinRestWindow(
        timestampMillis: Long,
        windowStartMinutes: Int,
        windowEndMinutes: Int,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Boolean {
        val start = windowStartMinutes.coerceIn(0, 1439)
        val end = windowEndMinutes.coerceIn(0, 1439)
        if (start == end) return true
        val minute = minuteOfDayFromMillis(timestampMillis, timeZone)
        return if (start > end) {
            minute >= start || minute <= end
        } else {
            minute in start..end
        }
    }

    fun onScreenOff(
        state: AutoSleepTrackerState,
        nowMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): AutoSleepTransition {
        if (!state.enabled) {
            return AutoSleepTransition(state)
        }

        val currentCandidate = state.candidateBedMillis
        if (currentCandidate > 0L) {
            if (state.pendingWakeMillis > 0L) {
                val awakeGapMs = (nowMs - state.pendingWakeMillis).coerceAtLeast(0L)
                if (awakeGapMs < MIN_PAUSE_IGNORE_MS) {
                    // Brief wake check (< 30 min): bridge rest and keep original bedtime.
                    return AutoSleepTransition(
                        nextState = state.copy(
                            pendingWakeMillis = 0L,
                            lastActivityMillis = nowMs
                        )
                    )
                }
            } else {
                // Already resting from currentCandidate.
                return AutoSleepTransition(state)
            }
        }

        // Start a new candidate bedtime if turning off inside the user's rest window.
        val nextCandidate = if (isWithinRestWindow(nowMs, state.windowStartMinutes, state.windowEndMinutes, timeZone)) {
            nowMs
        } else {
            0L
        }
        return AutoSleepTransition(
            nextState = state.copy(
                candidateBedMillis = nextCandidate,
                pendingWakeMillis = 0L,
                lastActivityMillis = nowMs
            )
        )
    }

    fun onUserWakeActivity(
        state: AutoSleepTrackerState,
        nowMs: Long,
        isInteractiveWake: Boolean,
        timeZone: TimeZone = TimeZone.getDefault()
    ): AutoSleepTransition {
        if (!state.enabled) {
            return AutoSleepTransition(state.copy(lastActivityMillis = nowMs))
        }

        val bedMs = state.candidateBedMillis
        if (bedMs <= 0L) {
            return AutoSleepTransition(
                nextState = state.copy(
                    pendingWakeMillis = 0L,
                    lastActivityMillis = nowMs
                )
            )
        }

        val elapsedMs = (nowMs - bedMs).coerceAtLeast(0L)
        if (elapsedMs < MIN_PAUSE_IGNORE_MS) {
            // Short screen lock < 30 min: ignore completely.
            return AutoSleepTransition(
                nextState = state.copy(
                    candidateBedMillis = 0L,
                    pendingWakeMillis = 0L,
                    lastActivityMillis = nowMs
                )
            )
        }

        if (elapsedMs > MAX_SLEEP_DURATION_MS) {
            // Unreasonably long gap (>15h): discard stale candidate cleanly.
            return AutoSleepTransition(
                nextState = state.copy(
                    candidateBedMillis = 0L,
                    pendingWakeMillis = 0L,
                    lastActivityMillis = nowMs
                )
            )
        }

        if (elapsedMs < MIN_SLEEP_DURATION_MS) {
            // Between 30m and 89m: wait to see if user stays awake >= 30m or goes right back to sleep.
            val existingPending = state.pendingWakeMillis
            return if (existingPending > 0L && (nowMs - existingPending) >= MIN_PAUSE_IGNORE_MS) {
                AutoSleepTransition(
                    nextState = state.copy(
                        candidateBedMillis = 0L,
                        pendingWakeMillis = 0L,
                        lastActivityMillis = nowMs
                    )
                )
            } else {
                AutoSleepTransition(
                    nextState = state.copy(
                        pendingWakeMillis = if (existingPending > 0L) existingPending else nowMs,
                        lastActivityMillis = nowMs
                    )
                )
            }
        }

        // Valid sleep segment (>= 90m and <= 15h)!
        val wakeMs = if (state.pendingWakeMillis > 0L && !isInteractiveWake) {
            state.pendingWakeMillis
        } else {
            nowMs
        }
        val dayKey = dayKeyFromMillis(wakeMs, timeZone)
        val bedMin = minuteOfDayFromMillis(bedMs, timeZone)
        val wakeMin = minuteOfDayFromMillis(wakeMs, timeZone)
        val durationMin = SleepHelper.computeDurationMinutes(bedMin, wakeMin)
        val quality = SleepHelper.evaluateQuality(durationMin)

        val candidate = DetectedSleepCandidate(
            dayKey = dayKey,
            bedTimeMinutes = bedMin,
            wakeTimeMinutes = wakeMin,
            durationMinutes = durationMin,
            quality = quality,
            bedMillis = bedMs,
            wakeMillis = wakeMs
        )

        val awakeSinceFirstCheck = if (state.pendingWakeMillis > 0L) (nowMs - state.pendingWakeMillis) else 0L
        val shouldClearCandidate = awakeSinceFirstCheck >= MIN_PAUSE_IGNORE_MS
        val isDeepNight = minuteOfDayFromMillis(wakeMs, timeZone) < 5 * 60 && elapsedMs < 4 * 60 * 60_000L

        // Don't overwrite a manually confirmed entry for the same day.
        val blockedByManual = state.manualDayKey == dayKey
        val summary = if (!blockedByManual) {
            "${SleepHelper.formatClockMinutes(bedMin)} → ${SleepHelper.formatClockMinutes(wakeMin)} (${SleepHelper.formatDuration(durationMin)})"
        } else {
            state.lastDetectedSummary
        }

        val updatedState = if (blockedByManual) {
            state.copy(
                candidateBedMillis = if (shouldClearCandidate) 0L else bedMs,
                pendingWakeMillis = if (shouldClearCandidate) 0L else (state.pendingWakeMillis.takeIf { it > 0L } ?: wakeMs),
                lastActivityMillis = nowMs
            )
        } else {
            state.copy(
                candidateBedMillis = if (shouldClearCandidate) 0L else bedMs,
                pendingWakeMillis = if (shouldClearCandidate) 0L else (state.pendingWakeMillis.takeIf { it > 0L } ?: wakeMs),
                lastActivityMillis = nowMs,
                pendingSyncDayKey = dayKey,
                pendingSyncBedMinutes = bedMin,
                pendingSyncWakeMinutes = wakeMin,
                lastDetectedSummary = summary
            )
        }

        return AutoSleepTransition(
            nextState = updatedState,
            detectedCandidate = if (blockedByManual) null else candidate,
            shouldScheduleSync = !blockedByManual && isInteractiveWake,
            delayMinutes = if (isDeepNight) 15L else 0L
        )
    }

    fun evaluatePeriodicCheck(
        state: AutoSleepTrackerState,
        nowMs: Long,
        isScreenCurrentlyInteractive: Boolean,
        timeZone: TimeZone = TimeZone.getDefault()
    ): AutoSleepTransition {
        if (!state.enabled) return AutoSleepTransition(state)
        return if (isScreenCurrentlyInteractive) {
            val awakeSincePending = if (state.pendingWakeMillis > 0L) (nowMs - state.pendingWakeMillis) else 0L
            if (state.candidateBedMillis > 0L && state.pendingWakeMillis > 0L && awakeSincePending >= MIN_PAUSE_IGNORE_MS) {
                onUserWakeActivity(
                    state = state,
                    nowMs = nowMs,
                    isInteractiveWake = true,
                    timeZone = timeZone
                )
            } else {
                AutoSleepTransition(state)
            }
        } else {
            // If screen is off inside rest window and somehow receiver missed SCREEN_OFF, start candidate safely.
            if (state.candidateBedMillis <= 0L &&
                isWithinRestWindow(nowMs, state.windowStartMinutes, state.windowEndMinutes, timeZone)
            ) {
                AutoSleepTransition(
                    nextState = state.copy(
                        candidateBedMillis = nowMs,
                        pendingWakeMillis = 0L
                    )
                )
            } else {
                AutoSleepTransition(state)
            }
        }
    }
}
