package com.example.amordiario.data

import android.content.Context
import com.example.amordiario.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Disk cache repository for the official 20-animal sound catalog.
 *
 * Strictly uses real cached files, bundled `res/raw/animal_<id>` resources (when present),
 * or remote `audioUrl` downloads. Never synthesizes fallback beeps or tones.
 */
class AnimalSoundCacheRepository(context: Context) {

    private val appContext = context.applicationContext
    private val cacheDir: File = File(appContext.cacheDir, "animal_sounds").apply {
        if (!exists()) mkdirs()
        purgeLegacySyntheticCacheIfNeeded(this)
    }

    private val _cachedIds = MutableStateFlow(scanCachedIds())
    val cachedIds: StateFlow<Set<String>> = _cachedIds.asStateFlow()

    private fun purgeLegacySyntheticCacheIfNeeded(dir: File) {
        val marker = File(dir, REAL_AUDIO_MARKER)
        if (marker.exists()) return
        dir.listFiles()?.forEach { file ->
            if (file.isFile && file.name != REAL_AUDIO_MARKER) {
                runCatching { file.delete() }
            }
        }
        runCatching { marker.writeText("v1") }
    }

    private fun scanCachedIds(): Set<String> {
        val files = cacheDir.listFiles() ?: return emptySet()
        return files
            .filter {
                it.isFile &&
                    it.extension.lowercase() in SUPPORTED_EXTENSIONS &&
                    it.length() > MIN_AUDIO_BYTES
            }
            .mapTo(mutableSetOf()) { it.nameWithoutExtension.lowercase() }
    }

    fun fileFor(soundId: String, extension: String = "mp3"): File {
        val safe = soundId.trim().lowercase().replace(Regex("[^a-z0-9_]"), "")
        val existing = SUPPORTED_EXTENSIONS
            .map { ext -> File(cacheDir, "$safe.$ext") }
            .firstOrNull { it.exists() && it.length() > MIN_AUDIO_BYTES }
        if (existing != null) return existing
        val safeExt = extension.lowercase().takeIf { it in SUPPORTED_EXTENSIONS } ?: "mp3"
        return File(cacheDir, "$safe.$safeExt")
    }

    private fun bundledRawResId(soundId: String): Int {
        val safe = soundId.trim().lowercase().replace(Regex("[^a-z0-9_]"), "")
        if (safe.isBlank()) return 0
        if (safe == "foca") return R.raw.pet_seal
        return appContext.resources.getIdentifier("animal_$safe", "raw", appContext.packageName)
    }

    fun isCached(soundId: String): Boolean {
        val normalized = AnimalSoundCatalog.normalizeId(soundId) ?: soundId.trim().lowercase()
        val file = fileFor(normalized)
        return (file.exists() && file.length() > MIN_AUDIO_BYTES) || bundledRawResId(normalized) != 0
    }

    fun estimatedDurationMs(soundId: String): Int {
        return DEFAULT_AUDIO_DURATION_MS
    }

    suspend fun preloadPopular(extraIds: Set<String> = emptySet()) {
        withContext(Dispatchers.IO) {
            val targets = (AnimalSoundCatalog.popularIds + extraIds).distinct()
            targets.forEach { id ->
                if (!isCached(id)) {
                    runCatching { getOrPrepareAudioFile(id, maxRetries = 0) }
                }
            }
        }
    }

    suspend fun getOrPrepareAudioFile(soundId: String, maxRetries: Int = 2): Result<File> =
        withContext(Dispatchers.IO) {
            val normalized = AnimalSoundCatalog.normalizeId(soundId) ?: soundId.trim().lowercase()
            val item = AnimalSoundCatalog.findById(normalized)
            val cachedFile = fileFor(normalized)
            val hasCachedFile = cachedFile.exists() && cachedFile.length() > MIN_AUDIO_BYTES
            val rawResId = bundledRawResId(normalized)

            when (
                val source = AnimalSoundSourcePolicy.resolveSource(
                    item = item,
                    hasCachedFile = hasCachedFile,
                    hasBundledRaw = rawResId != 0
                )
            ) {
                is AnimalSoundSourceResolution.Cached -> {
                    if (normalized !in _cachedIds.value) {
                        _cachedIds.value = _cachedIds.value + normalized
                    }
                    Result.success(cachedFile)
                }

                is AnimalSoundSourceResolution.BundledRaw -> {
                    copyBundledRawToCache(normalized, rawResId)
                }

                is AnimalSoundSourceResolution.Remote -> {
                    downloadWithRetries(normalized, source.url, maxRetries)
                }

                is AnimalSoundSourceResolution.Unavailable -> {
                    Result.failure(IllegalStateException(source.message))
                }
            }
        }

    private fun copyBundledRawToCache(soundId: String, rawResId: Int): Result<File> {
        return runCatching {
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val tempFile = File(cacheDir, "$soundId.tmp")
            val ext = if (soundId == "foca") "wav" else "mp3"
            val targetFile = fileFor(soundId, extension = ext)
            appContext.resources.openRawResource(rawResId).use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (!tempFile.exists() || tempFile.length() <= MIN_AUDIO_BYTES) {
                tempFile.delete()
                throw IllegalStateException("Audio vacío o incompleto")
            }
            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            _cachedIds.value = _cachedIds.value + soundId
            targetFile
        }
    }

    private suspend fun downloadWithRetries(
        soundId: String,
        remoteUrl: String,
        maxRetries: Int
    ): Result<File> {
        val ext = extensionFromUrl(remoteUrl)
        val targetFile = fileFor(soundId, extension = ext)
        var lastError: Exception? = null
        for (attempt in 0..maxRetries) {
            try {
                if (!cacheDir.exists()) cacheDir.mkdirs()
                val tempFile = File(cacheDir, "$soundId.tmp")
                downloadRemoteAudio(remoteUrl, tempFile)
                if (!tempFile.exists() || tempFile.length() <= MIN_AUDIO_BYTES) {
                    tempFile.delete()
                    throw IllegalStateException("Audio vacío o incompleto")
                }
                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }
                _cachedIds.value = _cachedIds.value + soundId
                return Result.success(targetFile)
            } catch (e: Exception) {
                lastError = e
                if (attempt < maxRetries) {
                    delay(200L * (attempt + 1))
                }
            }
        }
        return Result.failure(
            lastError ?: IllegalStateException("No se pudo descargar el audio. Reintenta.")
        )
    }

    private fun extensionFromUrl(url: String): String {
        val clean = url.substringBefore('?').substringBefore('#')
        val ext = clean.substringAfterLast('.', "").lowercase()
        return ext.takeIf { it in SUPPORTED_EXTENSIONS } ?: "mp3"
    }

    private fun downloadRemoteAudio(urlString: String, destination: File) {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = 5000
            readTimeout = 7000
            requestMethod = "GET"
        }
        try {
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("HTTP ${conn.responseCode}")
            }
            conn.inputStream.use { input ->
                FileOutputStream(destination).use { output ->
                    input.copyTo(output)
                }
            }
        } finally {
            conn.disconnect()
        }
    }

    fun clearCache() {
        cacheDir.listFiles()?.forEach { file ->
            if (file.name != REAL_AUDIO_MARKER) {
                runCatching { file.delete() }
            }
        }
        _cachedIds.value = emptySet()
    }

    companion object {
        private const val MIN_AUDIO_BYTES = 128L
        private const val DEFAULT_AUDIO_DURATION_MS = 2_500
        private const val REAL_AUDIO_MARKER = ".real_audio_v1"
        private val SUPPORTED_EXTENSIONS = setOf("mp3", "ogg", "m4a", "wav")

        @Volatile
        private var INSTANCE: AnimalSoundCacheRepository? = null

        fun getInstance(context: Context): AnimalSoundCacheRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AnimalSoundCacheRepository(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
}
