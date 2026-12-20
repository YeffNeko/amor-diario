package com.example.amordiario.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import android.util.Log
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object DistanceHelper {

    fun calculateHaversineKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): Location? {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val cts = CancellationTokenSource()
        return suspendCancellableCoroutine { cont ->
            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        cont.resume(loc)
                    } else {
                        client.lastLocation
                            .addOnSuccessListener { last -> cont.resume(last) }
                            .addOnFailureListener { cont.resume(null) }
                    }
                }
                .addOnFailureListener {
                    client.lastLocation
                        .addOnSuccessListener { last -> cont.resume(last) }
                        .addOnFailureListener { cont.resume(null) }
                }
            cont.invokeOnCancellation { cts.cancel() }
        }
    }

    @Suppress("DEPRECATION")
    suspend fun resolveCityName(context: Context, lat: Double, lon: Double): String {
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                val addresses = geocoder.getFromLocation(lat, lon, 1)
                val first = addresses?.firstOrNull()
                val city = first?.locality ?: first?.subAdminArea ?: first?.adminArea
                val country = first?.countryName
                listOfNotNull(city, country).joinToString(", ").ifBlank {
                    String.format(Locale.US, "%.2f, %.2f", lat, lon)
                }
            } catch (_: Exception) {
                String.format(Locale.US, "%.2f, %.2f", lat, lon)
            }
        }
    }
}

class VoiceNoteRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startMillis: Long = 0L

    fun startRecording(): Boolean {
        return try {
            stopSilently()
            val file = File(context.cacheDir, "voice_note_${System.currentTimeMillis()}.m4a")
            outputFile = file
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(32000)
                setAudioSamplingRate(16000)
                setMaxDuration(15_000)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            startMillis = System.currentTimeMillis()
            true
        } catch (e: Exception) {
            Log.e("VoiceNoteRecorder", "Failed to start recording", e)
            stopSilently()
            false
        }
    }

    fun stopAndEncodeBase64(): Pair<String, Long>? {
        return try {
            recorder?.stop()
            recorder?.release()
            recorder = null
            val durationSec = ((System.currentTimeMillis() - startMillis) / 1000L).coerceIn(1L, 15L)
            val file = outputFile ?: return null
            if (!file.exists() || file.length() == 0L) return null
            val bytes = file.readBytes()
            file.delete()
            if (bytes.size > 240_000) {
                // Trim or reject oversized audio
                return null
            }
            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            Pair(encoded, durationSec)
        } catch (e: Exception) {
            Log.e("VoiceNoteRecorder", "Failed stopping recorder", e)
            stopSilently()
            null
        }
    }

    fun stopSilently() {
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
    }
}

class VoiceNotePlayer(private val context: Context) {
    private var player: MediaPlayer? = null
    private var activeTempFile: File? = null
    var currentlyPlayingId: String? = null
        private set

    fun playBase64(messageId: String, base64Audio: String, onCompleted: () -> Unit) {
        stop()
        var tempFile: File? = null
        var mediaPlayer: MediaPlayer? = null
        try {
            val bytes = Base64.decode(base64Audio, Base64.NO_WRAP)
            tempFile = File(context.cacheDir, "play_$messageId.m4a").also { it.writeBytes(bytes) }
            activeTempFile = tempFile
            mediaPlayer = MediaPlayer().apply {
                setDataSource(tempFile.absolutePath)
                setOnCompletionListener {
                    stop()
                    onCompleted()
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    onCompleted()
                    true
                }
                prepare()
                start()
            }
            player = mediaPlayer
            currentlyPlayingId = messageId
        } catch (e: Exception) {
            Log.e("VoiceNotePlayer", "Playback failed", e)
            runCatching { mediaPlayer?.release() }
            runCatching { tempFile?.delete() }
            activeTempFile = null
            player = null
            currentlyPlayingId = null
            onCompleted()
        }
    }

    fun stop() {
        val current = player
        player = null
        currentlyPlayingId = null
        if (current != null) {
            runCatching { current.stop() }
            runCatching { current.reset() }
            runCatching { current.release() }
        }
        activeTempFile?.let { file ->
            runCatching { file.delete() }
        }
        activeTempFile = null
    }
}
