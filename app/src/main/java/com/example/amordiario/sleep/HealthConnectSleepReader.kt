package com.example.amordiario.sleep

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.example.amordiario.data.SleepDetectionLogic
import com.example.amordiario.data.SleepHelper
import com.example.amordiario.data.SleepQualityLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.TimeZone

enum class HealthConnectAvailability {
    AVAILABLE,
    UPDATE_REQUIRED,
    UNAVAILABLE
}

data class SleepSessionSample(
    val startMillis: Long,
    val endMillis: Long,
    val fromWatch: Boolean,
    val title: String = ""
) {
    val durationMinutes: Int
        get() = ((endMillis - startMillis).coerceAtLeast(0L) / 60_000L).toInt()
}

data class HealthConnectSleepResult(
    val dayKey: String,
    val bedTimeMinutes: Int,
    val wakeTimeMinutes: Int,
    val durationMinutes: Int,
    val quality: SleepQualityLevel,
    val fromWatch: Boolean,
    val bedMillis: Long,
    val wakeMillis: Long
)

object HealthConnectSleepLogic {
    private const val MIN_SESSION_MINUTES = 30
    private const val MAX_LOOKBACK_HOURS_FOR_RECENT_END = 24L

    fun pickPrimarySleepWindow(
        samples: List<SleepSessionSample>,
        nowMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): HealthConnectSleepResult? {
        val recentCutoff = nowMs - MAX_LOOKBACK_HOURS_FOR_RECENT_END * 3_600_000L
        val valid = samples.filter { sample ->
            sample.endMillis > sample.startMillis &&
                sample.endMillis in recentCutoff..nowMs &&
                sample.durationMinutes >= MIN_SESSION_MINUTES
        }
        if (valid.isEmpty()) return null

        val best = valid.sortedWith(
            compareByDescending<SleepSessionSample> {
                SleepDetectionLogic.dayKeyFromMillis(it.endMillis, timeZone) ==
                    SleepDetectionLogic.dayKeyFromMillis(nowMs, timeZone)
            }
                .thenByDescending { it.fromWatch }
                .thenByDescending { it.durationMinutes }
                .thenByDescending { it.endMillis }
        ).first()

        val dayKey = SleepDetectionLogic.dayKeyFromMillis(best.endMillis, timeZone)
        val bedMin = SleepDetectionLogic.minuteOfDayFromMillis(best.startMillis, timeZone)
        val wakeMin = SleepDetectionLogic.minuteOfDayFromMillis(best.endMillis, timeZone)
        val durationMin = best.durationMinutes.coerceIn(15, 1440)
        return HealthConnectSleepResult(
            dayKey = dayKey,
            bedTimeMinutes = bedMin,
            wakeTimeMinutes = wakeMin,
            durationMinutes = durationMin,
            quality = SleepHelper.evaluateQuality(durationMin),
            fromWatch = best.fromWatch,
            bedMillis = best.startMillis,
            wakeMillis = best.endMillis
        )
    }
}

object HealthConnectSleepReader {
    private const val TAG = "HealthConnectSleep"
    private const val PROVIDER_PACKAGE = "com.google.android.apps.healthdata"

    val requiredPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(SleepSessionRecord::class)
    )

    fun getAvailability(context: Context): HealthConnectAvailability {
        return try {
            when (HealthConnectClient.getSdkStatus(context, PROVIDER_PACKAGE)) {
                HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
                HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.UPDATE_REQUIRED
                else -> HealthConnectAvailability.UNAVAILABLE
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Health Connect SDK status check unavailable: ${t.message}")
            HealthConnectAvailability.UNAVAILABLE
        }
    }

    suspend fun hasSleepPermission(context: Context): Boolean = withContext(Dispatchers.IO) {
        if (getAvailability(context) != HealthConnectAvailability.AVAILABLE) return@withContext false
        return@withContext runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            granted.containsAll(requiredPermissions)
        }.getOrElse { err ->
            Log.w(TAG, "Unable to inspect Health Connect permissions: ${err.message}")
            false
        }
    }

    suspend fun readLatestSleepSession(
        context: Context,
        nowMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): HealthConnectSleepResult? = withContext(Dispatchers.IO) {
        if (getAvailability(context) != HealthConnectAvailability.AVAILABLE) return@withContext null
        return@withContext runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            if (!granted.containsAll(requiredPermissions)) {
                return@runCatching null
            }

            val startInstant = Instant.ofEpochMilli(nowMs - 36L * 3_600_000L)
            val endInstant = Instant.ofEpochMilli(nowMs)
            val response = client.readRecords(
                ReadRecordsRequest(
                    recordType = SleepSessionRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(startInstant, endInstant)
                )
            )
            val samples = response.records.map { record ->
                SleepSessionSample(
                    startMillis = record.startTime.toEpochMilli(),
                    endMillis = record.endTime.toEpochMilli(),
                    fromWatch = record.metadata.device?.type == Device.TYPE_WATCH,
                    title = record.title.orEmpty()
                )
            }
            HealthConnectSleepLogic.pickPrimarySleepWindow(samples, nowMs, timeZone)
        }.getOrElse { err ->
            Log.w(TAG, "Failed reading Health Connect sleep sessions: ${err.message}")
            null
        }
    }

    fun requestPermissionsContract() =
        PermissionController.createRequestPermissionResultContract(PROVIDER_PACKAGE)

    fun buildInstallOrUpdateIntent(context: Context): Intent {
        val uriString =
            "market://details?id=$PROVIDER_PACKAGE&url=healthconnect%3A%2F%2Fonboarding"
        return Intent(Intent.ACTION_VIEW).apply {
            setPackage("com.android.vending")
            data = Uri.parse(uriString)
            putExtra("overlay", true)
            putExtra("callerId", context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun buildManagePermissionsIntent(context: Context): Intent {
        return Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
