package com.example.amordiario

import com.example.amordiario.data.AutoSleepTrackerState
import com.example.amordiario.data.SleepDetectionLogic
import com.example.amordiario.data.SleepHelper
import com.example.amordiario.data.SleepQualityLevel
import com.example.amordiario.data.SleepRecordDoc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class SleepDetectionLogicTest {

    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    private fun utcMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance(utc).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun shortLockUnder30MinutesIsIgnored() {
        val bedMs = utcMillis(2026, 12, 8, 23, 0)
        val unlockMs = utcMillis(2026, 12, 8, 23, 22)

        val afterOff = SleepDetectionLogic.onScreenOff(AutoSleepTrackerState(), bedMs, utc).nextState
        assertEquals(bedMs, afterOff.candidateBedMillis)

        val afterWake = SleepDetectionLogic.onUserWakeActivity(
            state = afterOff,
            nowMs = unlockMs,
            isInteractiveWake = true,
            timeZone = utc
        )
        assertNull(afterWake.detectedCandidate)
        assertFalse(afterWake.shouldScheduleSync)
        assertEquals(0L, afterWake.nextState.candidateBedMillis)
    }

    @Test
    fun briefNightWakeBridgesOriginalBedtime() {
        val bedMs = utcMillis(2026, 12, 8, 23, 30)
        val glanceOnMs = utcMillis(2026, 12, 9, 3, 0)
        val backOffMs = utcMillis(2026, 12, 9, 3, 5)
        val morningMs = utcMillis(2026, 12, 9, 7, 30)

        var state = SleepDetectionLogic.onScreenOff(AutoSleepTrackerState(), bedMs, utc).nextState
        state = SleepDetectionLogic.onUserWakeActivity(state, glanceOnMs, isInteractiveWake = true, timeZone = utc).nextState
        state = SleepDetectionLogic.onScreenOff(state, backOffMs, utc).nextState
        assertEquals(bedMs, state.candidateBedMillis)
        assertEquals(0L, state.pendingWakeMillis)

        val morning = SleepDetectionLogic.onUserWakeActivity(state, morningMs, isInteractiveWake = true, timeZone = utc)
        val candidate = requireNotNull(morning.detectedCandidate)
        assertEquals(23 * 60 + 30, candidate.bedTimeMinutes)
        assertEquals(7 * 60 + 30, candidate.wakeTimeMinutes)
        assertEquals(480, candidate.durationMinutes)
        assertEquals(SleepQualityLevel.FULL, candidate.quality)
        assertTrue(morning.shouldScheduleSync)
        assertEquals(0L, morning.delayMinutes)
    }

    @Test
    fun daytimePauseOutsideRestWindowDoesNotAutoLog() {
        val afternoonOffMs = utcMillis(2026, 12, 9, 14, 0)
        val afternoonOnMs = utcMillis(2026, 12, 9, 16, 30)

        val afterOff = SleepDetectionLogic.onScreenOff(AutoSleepTrackerState(), afternoonOffMs, utc).nextState
        assertEquals(0L, afterOff.candidateBedMillis)

        val afterWake = SleepDetectionLogic.onUserWakeActivity(afterOff, afternoonOnMs, isInteractiveWake = true, timeZone = utc)
        assertNull(afterWake.detectedCandidate)
        assertFalse(afterWake.shouldScheduleSync)
    }

    @Test
    fun manualEntrySameDayPreventsAutoOverwrite() {
        val bedMs = utcMillis(2026, 12, 8, 23, 0)
        val morningMs = utcMillis(2026, 12, 9, 7, 0)

        val initial = AutoSleepTrackerState(manualDayKey = "2026-12-09")
        val afterOff = SleepDetectionLogic.onScreenOff(initial, bedMs, utc).nextState
        val afterWake = SleepDetectionLogic.onUserWakeActivity(afterOff, morningMs, isInteractiveWake = true, timeZone = utc)

        assertNull(afterWake.detectedCandidate)
        assertFalse(afterWake.shouldScheduleSync)
        assertFalse(afterWake.nextState.hasPendingSync)
    }

    @Test
    fun sleepRecordDocIdentifiesAutoVsManual() {
        val autoDoc = SleepRecordDoc(note = SleepHelper.AUTO_NOTE_DEFAULT)
        val manualDoc = SleepRecordDoc(note = "Dormí súper bien")
        val emptyNoteDoc = SleepRecordDoc(note = null)

        assertTrue(autoDoc.isAutoDetected())
        assertFalse(manualDoc.isAutoDetected())
        assertFalse(emptyNoteDoc.isAutoDetected())
    }
}
