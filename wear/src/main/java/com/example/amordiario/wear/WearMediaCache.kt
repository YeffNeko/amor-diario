package com.example.amordiario.wear

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest

/**
 * In-memory bounded LRU caches and off-main-thread decoders for Wear OS media.
 * Prevents repeated Base64 decoding of large audio notes or avatar payloads across
 * recompositions and keeps all decoding/downscaling work on [Dispatchers.IO].
 */
object WearMediaCache {
    private const val MAX_AUDIO_CACHE_BYTES = 512 * 1024 // 512 KB
    private const val MAX_AVATAR_CACHE_BYTES = 256 * 1024 // 256 KB
    private const val MAX_AVATAR_DIMENSION_PX = 96

    private val audioCache = object : LruCache<String, ByteArray>(MAX_AUDIO_CACHE_BYTES) {
        override fun sizeOf(key: String, value: ByteArray): Int = value.size.coerceAtLeast(1)
    }

    private val avatarBitmapCache = object : LruCache<String, Bitmap>(MAX_AVATAR_CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount.coerceAtLeast(1)
    }

    private fun compactKey(prefix: String, base64: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(base64.toByteArray(Charsets.UTF_8))
        val hex = buildString(16) {
            for (i in 0 until 8) {
                append("%02x".format(digest[i]))
            }
        }
        return "${prefix}_${base64.length}_$hex"
    }

    private fun stripDataUrlPrefix(raw: String): String {
        val trimmed = raw.trim()
        val commaIdx = trimmed.indexOf(',')
        return if (trimmed.startsWith("data:", ignoreCase = true) && commaIdx > 0) {
            trimmed.substring(commaIdx + 1)
        } else {
            trimmed
        }
    }

    fun getCachedAudioBytes(base64Audio: String): ByteArray? {
        if (base64Audio.isBlank()) return null
        val key = compactKey("aud", base64Audio)
        return audioCache.get(key)
    }

    suspend fun decodeAudioBytes(base64Audio: String): ByteArray? {
        if (base64Audio.isBlank()) return null
        val key = compactKey("aud", base64Audio)
        audioCache.get(key)?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                val cleaned = stripDataUrlPrefix(base64Audio)
                val decoded = Base64.decode(cleaned, Base64.DEFAULT)
                if (decoded.isNotEmpty() && decoded.size <= MAX_AUDIO_CACHE_BYTES) {
                    audioCache.put(key, decoded)
                }
                decoded.takeIf { it.isNotEmpty() }
            }.getOrNull()
        }
    }

    fun getCachedAvatarBitmap(cacheKey: String, maxSizePx: Int = MAX_AVATAR_DIMENSION_PX): Bitmap? {
        if (cacheKey.isBlank()) return null
        return avatarBitmapCache.get("${cacheKey}_$maxSizePx")
    }

    /**
     * Decodes and downscales an avatar Base64 payload off the main thread for Wear OS screens,
     * caching the resulting reduced-size [Bitmap] in memory.
     */
    suspend fun decodeAvatarBitmap(
        cacheKey: String,
        base64Image: String,
        maxSizePx: Int = MAX_AVATAR_DIMENSION_PX
    ): Bitmap? {
        if (base64Image.isBlank()) return null
        val safeMaxPx = maxSizePx.coerceIn(32, 160)
        val finalKey = if (cacheKey.isNotBlank()) {
            "${cacheKey}_${base64Image.length}_$safeMaxPx"
        } else {
            "${compactKey("img", base64Image)}_$safeMaxPx"
        }
        avatarBitmapCache.get(finalKey)?.let { if (!it.isRecycled) return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                val cleaned = stripDataUrlPrefix(base64Image)
                val rawBytes = Base64.decode(cleaned, Base64.DEFAULT)
                if (rawBytes.isEmpty()) return@withContext null

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

                var sampleSize = 1
                while (
                    (bounds.outWidth / sampleSize) > safeMaxPx * 2 ||
                    (bounds.outHeight / sampleSize) > safeMaxPx * 2
                ) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                val sampled = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                    ?: return@withContext null

                val longest = maxOf(sampled.width, sampled.height)
                val finalBmp = if (longest > safeMaxPx) {
                    val scale = safeMaxPx.toFloat() / longest.toFloat()
                    val w = (sampled.width * scale).toInt().coerceAtLeast(1)
                    val h = (sampled.height * scale).toInt().coerceAtLeast(1)
                    Bitmap.createScaledBitmap(sampled, w, h, true).also {
                        if (it !== sampled) sampled.recycle()
                    }
                } else {
                    sampled
                }
                if (finalBmp.byteCount <= MAX_AVATAR_CACHE_BYTES) {
                    avatarBitmapCache.put(finalKey, finalBmp)
                }
                finalBmp
            }.getOrNull()
        }
    }

    fun clear() {
        audioCache.evictAll()
        avatarBitmapCache.evictAll()
    }
}
