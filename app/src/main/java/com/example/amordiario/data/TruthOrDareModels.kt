package com.example.amordiario.data

import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.Locale

enum class TruthOrDareType(val key: String, val label: String, val emoji: String) {
    TRUTH("truth", "Verdad", "💬"),
    DARE("dare", "Reto", "🔥");

    companion object {
        fun fromKey(raw: String?): TruthOrDareType =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: TRUTH
    }
}

enum class TruthOrDareSource(val key: String, val label: String) {
    VARKA("varka", "Varka IA"),
    OFFLINE("offline", "Offline");

    companion object {
        fun fromKey(raw: String?): TruthOrDareSource =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: OFFLINE
    }
}

data class TruthOrDareItem(
    val id: String,
    val type: TruthOrDareType,
    val text: String,
    val fingerprint: String = TruthOrDareNormalizer.fingerprint(type, text),
    val source: TruthOrDareSource = TruthOrDareSource.OFFLINE
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("type", type.key)
        put("text", text)
        put("fingerprint", fingerprint)
        put("source", source.key)
    }

    companion object {
        fun fromJson(obj: JSONObject): TruthOrDareItem? {
            val text = obj.optString("text").trim()
            if (text.isBlank()) return null
            val type = TruthOrDareType.fromKey(obj.optString("type"))
            val fp = obj.optString("fingerprint").trim()
                .ifBlank { TruthOrDareNormalizer.fingerprint(type, text) }
            val id = obj.optString("id").trim()
                .ifBlank { TruthOrDareNormalizer.stableId(type, text) }
            val source = TruthOrDareSource.fromKey(obj.optString("source"))
            return TruthOrDareItem(
                id = id,
                type = type,
                text = text,
                fingerprint = fp,
                source = source
            )
        }
    }
}

object TruthOrDareNormalizer {
    private val COMBINING_MARKS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val NON_ALNUM_SPACE_REGEX = Regex("[^a-z0-9\\s]")
    private val MULTI_SPACE_REGEX = Regex("\\s+")

    /**
     * Normalized text: lowercase, stripped accents/diacritics, stripped punctuation & emojis,
     * single collapsed spaces.
     */
    fun normalize(raw: String): String {
        val decomposed = Normalizer.normalize(raw.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        val withoutAccents = COMBINING_MARKS_REGEX.replace(decomposed, "")
        val alnumOnly = NON_ALNUM_SPACE_REGEX.replace(withoutAccents, " ")
        return MULTI_SPACE_REGEX.replace(alnumOnly, " ").trim()
    }

    fun fingerprint(type: TruthOrDareType, text: String): String {
        return "${type.key}:${normalize(text)}"
    }

    fun stableId(type: TruthOrDareType, text: String): String {
        val norm = normalize(text)
        var hash = 1125899906842597L
        for (ch in norm) {
            hash = 31L * hash + ch.code.toLong()
        }
        val hex = java.lang.Long.toUnsignedString(hash, 16)
        return "${type.key}_$hex"
    }
}

object TruthOrDareQueueHelper {
    const val PRELOAD_THRESHOLD = 5
    const val TARGET_BATCH_SIZE = 8

    fun dedupeAndFilter(
        candidates: List<TruthOrDareItem>,
        seenIds: Set<String>,
        seenFingerprints: Set<String>,
        existingQueue: List<TruthOrDareItem> = emptyList()
    ): List<TruthOrDareItem> {
        val blockedIds = seenIds.toMutableSet().apply {
            existingQueue.forEach { add(it.id) }
        }
        val blockedFps = seenFingerprints.toMutableSet().apply {
            existingQueue.forEach { add(it.fingerprint) }
        }
        val accepted = mutableListOf<TruthOrDareItem>()
        for (candidate in candidates) {
            val cleanText = candidate.text.trim()
            if (cleanText.length < 8) continue
            val fp = TruthOrDareNormalizer.fingerprint(candidate.type, cleanText)
            val id = candidate.id.ifBlank { TruthOrDareNormalizer.stableId(candidate.type, cleanText) }
            if (id in blockedIds || fp in blockedFps) continue
            blockedIds.add(id)
            blockedFps.add(fp)
            accepted.add(candidate.copy(id = id, text = cleanText, fingerprint = fp))
        }
        return accepted
    }

    fun encodeQueue(items: List<TruthOrDareItem>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it.toJson()) }
        return arr.toString()
    }

    fun decodeQueue(json: String?): List<TruthOrDareItem> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    TruthOrDareItem.fromJson(obj)?.let { add(it) }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun offlinePool(type: TruthOrDareType): List<TruthOrDareItem> {
        val raw = when (type) {
            TruthOrDareType.TRUTH -> OFFLINE_TRUTHS
            TruthOrDareType.DARE -> OFFLINE_DARES
        }
        return raw.mapIndexed { idx, text ->
            TruthOrDareItem(
                id = "${type.key}_offline_${idx}_${TruthOrDareNormalizer.stableId(type, text)}",
                type = type,
                text = text,
                fingerprint = TruthOrDareNormalizer.fingerprint(type, text),
                source = TruthOrDareSource.OFFLINE
            )
        }
    }

    /**
     * Pure refill decision helper shared between `TruthOrDareViewModel` and JVM unit tests.
     * Ensures an empty initial/failed queue tries AI -> offline unrepeated pool before ever
     * reporting catalog exhaustion, and never flags exhaustion when `seenCount == 0`.
     */
    data class EmptyQueueOutcome(
        val historyExhausted: Boolean,
        val statusNote: String
    )

    fun resolveEmptyQueueOutcome(
        seenCount: Int,
        refillAttemptFailed: Boolean
    ): EmptyQueueOutcome {
        return if (seenCount > 0 && !refillAttemptFailed) {
            EmptyQueueOutcome(
                historyExhausted = true,
                statusNote = "Ya vieron todos los retos disponibles. Reinicia el historial para jugar otra vez."
            )
        } else {
            EmptyQueueOutcome(
                historyExhausted = false,
                statusNote = "Varka no pudo cargar cartas en este momento. Toca Verdad o Reto para reintentar."
            )
        }
    }

    fun mergeRefillCandidates(
        type: TruthOrDareType,
        currentQueue: List<TruthOrDareItem>,
        aiCandidates: List<TruthOrDareItem>,
        seenIds: Set<String>,
        seenFingerprints: Set<String>,
        offlineCandidates: List<TruthOrDareItem> = offlinePool(type)
    ): List<TruthOrDareItem> {
        val acceptedAi = dedupeAndFilter(
            candidates = aiCandidates,
            seenIds = seenIds,
            seenFingerprints = seenFingerprints,
            existingQueue = currentQueue
        )
        var merged = currentQueue + acceptedAi
        if (merged.size < PRELOAD_THRESHOLD) {
            val acceptedOffline = dedupeAndFilter(
                candidates = offlineCandidates,
                seenIds = seenIds,
                seenFingerprints = seenFingerprints,
                existingQueue = merged
            )
            merged = merged + acceptedOffline.take(
                (TARGET_BATCH_SIZE - merged.size).coerceAtLeast(1)
            )
        }
        return merged
    }

    private val OFFLINE_TRUTHS = listOf(
        "¿Cuál fue el primer detalle mío que te hizo sonreír sin darte cuenta?",
        "¿Qué canción te recuerda inmediatamente a nosotros?",
        "¿Cuál es el recuerdo más divertido que hemos compartido hasta hoy?",
        "¿Qué cosa pequeña hago que secretamente te encanta?",
        "¿Cuál sería tu cita ideal si hoy no tuviéramos límite de tiempo?",
        "¿Qué miedo o sueño aún no te has animado a contarme del todo?",
        "¿Cuándo supiste que nuestra conexión era realmente especial?",
        "¿Qué viaje o aventura te gustaría planear juntos este año?",
        "¿Qué hábito mío te da más ternura aunque a veces te rías?",
        "Si pudieras repetir un solo día nuestro exactamente igual, ¿cuál elegirías?",
        "¿Qué cumplido mío todavía guardas en la memoria?",
        "¿Cuál es el gesto más bonito que te gustaría que hiciera más seguido?",
        "¿Qué película o serie crees que describe mejor nuestra vibra?",
        "¿Qué es lo que más admiras de cómo enfrento los días difíciles?",
        "¿En qué momento del día sueles pensarme más?",
        "¿Cuál fue la foto o mensaje nuestro que más veces has vuelto a ver?",
        "¿Qué comida te gustaría que aprendiéramos a cocinar juntos desde cero?",
        "¿Qué lugar de tu infancia te gustaría mostrarme algún día?",
        "¿Qué broma interna nuestra te sigue dando risa cada vez?",
        "¿Qué promesa sencilla te gustaría que nos hiciéramos para esta semana?",
        "¿Qué color o aroma asocias directamente conmigo?",
        "¿Cuál ha sido la sorpresa más bonita que te he dado?"
    )

    private val OFFLINE_DARES = listOf(
        "Envíame un audio de 15 segundos diciendo tres cosas que te gustan de mí.",
        "Haz un dibujo rápido en NoteIt que represente nuestro próximo plan juntos.",
        "Dedícame el coro de una canción con tu mejor actuación dramática.",
        "Escríbeme un mensaje de amor en exactamente cinco palabras inolvidables.",
        "Imita durante 20 segundos cómo reacciono cuando tengo hambre o sueño.",
        "Envía una selfie haciendo la cara más graciosa que te salga ahora mismo.",
        "Elige una foto favorita de nosotros y cuéntame la historia detrás en un audio.",
        "Inventa un apodo nuevo y tierno para mí y úsalo el resto de la tarde.",
        "Mándame un sonido de animal en el chat que represente tu humor de hoy.",
        "Planea en dos minutos nuestra próxima mini-cita y mándamela al chat.",
        "Cierra los ojos y describe en tres frases el mejor abrazo que nos hemos dado.",
        "Haz una promesa divertida para cumplir la próxima vez que nos veamos.",
        "Escribe un poema de cuatro versos improvisado sin borrar ninguna palabra.",
        "Cuéntame una anécdota vergonzosa con la voz más seria posible.",
        "Envíame tres emojis que definan cómo te sientes conmigo y explica por qué.",
        "Comparte una canción que nunca me hayas dedicado y escucha mi reacción.",
        "Haz un brindis imaginario por algo que quieras celebrar conmigo este mes.",
        "Regálame diez segundos seguidos de cumplidos sinceros sin repetir ninguno.",
        "Propón una meta de pareja o amistad para completar juntos en siete días.",
        "Mándame un mensaje como si fuéramos desconocidos intentando conquistarnos.",
        "Elige una película para nuestra próxima noche y escribe su tráiler en dos líneas.",
        "Dibuja un corazón con tu mano menos hábil en NoteIt y envíalo al chat."
    )
}
