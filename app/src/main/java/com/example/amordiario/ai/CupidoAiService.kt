package com.example.amordiario.ai

import android.net.Uri
import android.util.Log
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.CoupleContentRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.LatLng
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.ToolConfig
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.retrievalConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "VarkaAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val FAILOVER_BACKOFF_MS = 1_100L
private const val FALLBACK_RETRY_BACKOFF_MS = 1_800L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class CupidoAiMode(val label: String, val emoji: String, val description: String) {
    LOVE_LETTER("Carta Romántica", "💌", "Poemas o cartas personalizadas para tu pareja"),
    MOVIES_SERIES("Pelis y Series", "🎬", "Recomendaciones inteligentes de películas y series para ver juntos"),
    SMART_COACH("Varka Pro", "🧠", "Consejos inteligentes con el contexto real de su relación, clima y gustos"),
    DISTANCE_DATE("Cita a Distancia", "🌍", "Planes creativos para hacer juntos desde lejos"),
    MOOD_ADVICE("Consejo de Pareja", "💞", "Empatía y gestos según cómo se siente tu pareja"),
    DAILY_QUESTION("Pregunta Profunda", "✨", "Genera una pregunta única para conocerse más"),
    KARAOKE_DUET("Dueto Karaoke", "🎤", "Crea una letra romántica de dueto con turnos para cantar"),
    TASTE_PLANNER("Planificador", "🗓️", "Arma un plan de cita exacto según sus gustos favoritos")
}

data class GroundedMapPlace(
    val title: String,
    val uri: String,
    val placeId: String?
)

data class GoogleMapsDiscoveryResult(
    val summaryText: String,
    val places: List<GroundedMapPlace>
)

class CupidoAiService {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "Eres Varka, la inteligencia emocional y creativa de Amor Diario experta en vínculos cercanos " +
                        "(tanto parejas como mejores amigos, presenciales y a distancia). Tienes memoria del contexto que te pasan (nombres, días vinculados, " +
                        "clima real de cada ciudad, estado de ánimo, distancia, modo Pareja o Amigos y gustos compartidos). " +
                        "Responde en español natural, cercano, práctico y específico — evitando clichés vacíos — " +
                        "con formato claro usando viñetas o secciones cortas cuando recomiendes películas, series o planes."
                )
            },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun extractErrorChainText(error: Throwable?): String {
        if (error == null) return ""
        return generateSequence(error) { it.cause }
            .take(6)
            .joinToString(" | ") { "${it::class.java.simpleName}: ${it.message.orEmpty()}" }
            .lowercase()
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        val causes = generateSequence(e as Throwable) { it.cause }.take(6).toList()
        if (causes.any { it is RequestTimeoutException || it is QuotaExceededException }) {
            return true
        }
        val fullMessage = extractErrorChainText(e)
        if ("app check" in fullMessage || "attestation" in fullMessage || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(fullMessage)) {
            return false
        }
        if (causes.any { it is ServerException }) {
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(fullMessage) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in fullMessage }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary Gemini model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary Gemini model overloaded/transient; backing off before failover", e)
            delay(FAILOVER_BACKOFF_MS)
        }

        var lastFallbackError: Exception? = null
        val fallbackDelaysMs = longArrayOf(0L, FALLBACK_RETRY_BACKOFF_MS)
        for ((attempt, waitMs) in fallbackDelaysMs.withIndex()) {
            if (waitMs > 0L) delay(waitMs)
            currentCoroutineContext().ensureActive()
            try {
                return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                lastFallbackError = e
                Log.w(TAG, "Fallback Gemini attempt ${attempt + 1} timed out", e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientAiFailure(e)) throw e
                lastFallbackError = e
                Log.w(TAG, "Fallback Gemini attempt ${attempt + 1} hit transient overload", e)
            }
        }
        throw lastFallbackError ?: IllegalStateException("Varka temporarily overloaded")
    }

    fun streamCupidoPrompt(
        mode: CupidoAiMode,
        userContext: String,
        myName: String,
        partnerName: String,
        partnerMood: String? = null,
        distanceKm: Int? = null,
        coupleTastes: String? = null,
        weatherSummary: String? = null,
        daysTogether: Long? = null,
        bondMode: BondMode = BondMode.COUPLE
    ): Flow<String> = flow {
        val isFriends = bondMode == BondMode.FRIENDS
        val relationNoun = if (isFriends) "mejores amigos" else "pareja"
        val distanceContext = if (distanceKm != null && distanceKm > 0) {
            " Están separados por $distanceKm km."
        } else ""
        val moodContext = if (!partnerMood.isNullOrBlank()) {
            " Estado de ánimo actual de $partnerName: $partnerMood."
        } else ""
        val tastesContext = if (!coupleTastes.isNullOrBlank()) {
            " Gustos guardados en común: $coupleTastes."
        } else ""
        val weatherContext = if (!weatherSummary.isNullOrBlank()) {
            " Clima actual real: $weatherSummary."
        } else ""
        val daysContext = if (daysTogether != null && daysTogether > 0) {
            if (isFriends) " Llevan $daysTogether días compartiendo amistad." else " Llevan $daysTogether días juntos."
        } else ""
        val fullProfileCtx = " Tipo de vínculo: $relationNoun.$daysContext$distanceContext$moodContext$tastesContext$weatherContext"

        val prompt = when (mode) {
            CupidoAiMode.LOVE_LETTER ->
                if (isFriends) {
                    "Escribe una nota emotiva, auténtica y de gran aprecio de $myName para su amistad $partnerName.$fullProfileCtx " +
                        "Contexto extra: ${userContext.ifBlank { "Quiero agradecerle su amistad y lo bien que la pasamos." }}"
                } else {
                    "Escribe una carta de amor emotiva y muy personal de $myName para $partnerName.$fullProfileCtx " +
                        "Contexto extra: ${userContext.ifBlank { "Quiero recordarle lo especial que es para mí." }}"
                }
            CupidoAiMode.MOVIES_SERIES ->
                "Recomienda 4 películas o series reales y excelentes para que $myName y $partnerName vean juntos hoy " +
                    "(en modo $relationNoun, presencial o por videollamada).$fullProfileCtx " +
                    "Preferencia o género pedido: ${userContext.ifBlank { if (isFriends) "Comedia, aventura, suspenso y alguna serie adictiva" else "Mix romántico, comedia ligera y alguna serie adictiva" }}. " +
                    "Para cada recomendación indica: 🎬 Título real (y si es Película o Serie), 🎭 Género/Vibra, " +
                    "💬 Por qué es perfecta para ellos según su ánimo/clima, y 🍿 Tip para verla juntos (ej. snack o dinámica)."
            CupidoAiMode.SMART_COACH ->
                "Actúa como consejero inteligente en Amor Diario para $myName y $partnerName ($relationNoun).$fullProfileCtx " +
                    "Consulta o situación del usuario: ${userContext.ifBlank { "Quiero ideas concretas para sorprender hoy y fortalecer nuestra conexión." }} " +
                    "Da 3 acciones concretas, personalizadas al clima, ánimo y gustos, listas para hacer hoy."
            CupidoAiMode.DISTANCE_DATE ->
                "Propón 3 ideas detalladas y fáciles de hacer hoy para un plan a distancia entre $myName y $partnerName ($relationNoun).$fullProfileCtx " +
                    "Preferencias: ${userContext.ifBlank { "Algo entretenido para disfrutar por videollamada, dibujo o mensaje." }}"
            CupidoAiMode.MOOD_ADVICE ->
                "Ayuda a $myName a sorprender o apoyar con empatía a $partnerName ($relationNoun).$fullProfileCtx " +
                    "Situación: ${userContext.ifBlank { "Quiero alegrarle el día y hacerle sentir muy valorado." }}"
            CupidoAiMode.DAILY_QUESTION ->
                "Crea 1 pregunta original, profunda o divertida para que $myName y $partnerName ($relationNoun) conversen hoy, " +
                    "más una breve explicación de por qué los conecta.$fullProfileCtx " +
                    "Tema preferido: ${userContext.ifBlank { "anécdotas, sueños y recuerdos" }}"
            CupidoAiMode.KARAOKE_DUET ->
                "Escribe la letra corta de una canción en formato karaoke dueto entre $myName y $partnerName ($relationNoun).$fullProfileCtx " +
                    "Marca cada verso con [Tú], [$partnerName] o [Juntos]. Estilo o canción inspirada: ${userContext.ifBlank { if (isFriends) "himno alegre pop/rock para cantar a todo pulmón" else "balada romántica alegre para YouTube Music" }}"
            CupidoAiMode.TASTE_PLANNER ->
                "Diseña un plan paso a paso para una salida o plan memorable entre $myName y $partnerName ($relationNoun).$fullProfileCtx " +
                    "Gustos y detalles compartidos: ${userContext.ifBlank { "comida rica, música genial, paisaje bonito y buena charla" }}"
        }

        val fullBuffer = StringBuilder()
        runWithFallback { model ->
            fullBuffer.clear()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    fullBuffer.append(delta)
                    emit(fullBuffer.toString())
                }
            }
        }
    }

    suspend fun discoverNearbyCouplePlaces(
        categoryQuery: String,
        latitude: Double?,
        longitude: Double?,
        cityLabel: String?
    ): GoogleMapsDiscoveryResult {
        val retrieval = retrievalConfig {
            latLng = if (latitude != null && longitude != null) LatLng(latitude, longitude) else null
            languageCode = "es"
        }
        val mapsToolConfig = ToolConfig(retrievalConfig = retrieval)

        val locationHint = when {
            !cityLabel.isNullOrBlank() -> "cerca de $cityLabel"
            latitude != null && longitude != null -> "cerca de las coordenadas $latitude, $longitude"
            else -> "en lugares públicos populares para parejas"
        }

        val prompt = "Recomienda 4 lugares reales y específicos $locationHint que coincidan con: $categoryQuery. " +
            "Describe brevemente por qué son ideales para una cita en pareja o para disfrutar paisajes bonitos."

        val response = try {
            val primaryMapsModel = Firebase.ai.generativeModel(
                modelName = "gemini-4-hydrogen",
                tools = listOf(Tool.googleMaps()),
                toolConfig = mapsToolConfig
            )
            runWithMapsFallback(primaryMapsModel, mapsToolConfig, prompt)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "discoverNearbyCouplePlaces falling back to curated catalog: ${e.message}")
            return buildLocalMapsFallback(categoryQuery, cityLabel)
        }

        val chunks = response.candidates.firstOrNull()
            ?.groundingMetadata
            ?.groundingChunks
            .orEmpty()
            .mapNotNull { chunk ->
                val maps = chunk.maps ?: return@mapNotNull null
                val title = maps.title?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val uri = maps.uri?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                GroundedMapPlace(title = title, uri = uri, placeId = maps.placeId)
            }
            .distinctBy { it.uri }

        if (chunks.isEmpty()) {
            return buildLocalMapsFallback(categoryQuery, cityLabel)
        }

        return GoogleMapsDiscoveryResult(
            summaryText = response.text.orEmpty().ifBlank {
                "Lugares sugeridos en Google Maps para disfrutar en pareja."
            },
            places = chunks
        )
    }

    private suspend fun runWithMapsFallback(
        primaryMapsModel: GenerativeModel,
        mapsToolConfig: ToolConfig,
        prompt: String
    ): com.google.firebase.ai.type.GenerateContentResponse {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { primaryMapsModel.generateContent(prompt) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary Maps Gemini model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary Maps Gemini model hit overload; backing off before failover", e)
            delay(FAILOVER_BACKOFF_MS)
        }

        val fallbackMapsModel = Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            tools = listOf(Tool.googleMaps()),
            toolConfig = mapsToolConfig
        )
        var lastError: Exception? = null
        val delays = longArrayOf(0L, FALLBACK_RETRY_BACKOFF_MS)
        for (waitMs in delays) {
            if (waitMs > 0L) delay(waitMs)
            currentCoroutineContext().ensureActive()
            try {
                return withTimeout(FALLBACK_TIMEOUT_MS) { fallbackMapsModel.generateContent(prompt) }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                lastError = e
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientAiFailure(e)) throw e
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("Varka Maps temporarily overloaded")
    }

    private fun buildLocalMapsFallback(
        categoryQuery: String,
        cityLabel: String?
    ): GoogleMapsDiscoveryResult {
        val matchedCategory = CoupleContentRepository.romanticSpotCategories.firstOrNull {
            categoryQuery.contains(it.title, ignoreCase = true) ||
                categoryQuery.contains(it.id, ignoreCase = true) ||
                it.mapsQuery.equals(categoryQuery, ignoreCase = true)
        } ?: CoupleContentRepository.romanticSpotCategories.first()
        val ideas = CoupleContentRepository.spotsForCategory(matchedCategory.id)
        val locationLabel = cityLabel?.takeIf { it.isNotBlank() } ?: "tu ubicación"
        return GoogleMapsDiscoveryResult(
            summaryText = "Sugerencias seleccionadas de ${matchedCategory.title.lowercase()} cerca de $locationLabel para ir en pareja:",
            places = ideas.map { idea ->
                val query = CoupleContentRepository.buildCoupleMapsQuery(idea.mapsSearchTerms, cityLabel)
                GroundedMapPlace(
                    title = "${idea.emoji} ${idea.title} · ${idea.spotType}",
                    uri = "https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}",
                    placeId = idea.id
                )
            }
        )
    }

    fun sanitizeAiErrorSpanish(error: Throwable?): String {
        if (error == null) return "Varka no pudo responder ahora. Intenta de nuevo en un momento."
        val causes = generateSequence(error) { it.cause }.take(6).toList()
        val msg = extractErrorChainText(error)
        val isQuotaOrRate = causes.any { it is QuotaExceededException } ||
            TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
            TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg } ||
            "exceeded" in msg ||
            "billing" in msg
        val isNetworkIssue = "unknownhost" in msg ||
            "unable to resolve" in msg ||
            "failed to connect" in msg ||
            "network" in msg ||
            "socket" in msg ||
            "connectexception" in msg
        val isAppCheckOrAuth = "app check" in msg ||
            "attestation" in msg ||
            "recaptcha" in msg ||
            "401" in msg ||
            "403" in msg ||
            "permission_denied" in msg
        return when {
            causes.any { it is TimeoutCancellationException || it is RequestTimeoutException } ->
                "Varka tardó un poquito más de lo normal. Intenta nuevamente ✨"
            isNetworkIssue ->
                "No hay conexión estable con Varka ahora mismo. Revisa tu internet e intenta de nuevo ✨"
            isQuotaOrRate ->
                "Varka está temporalmente ocupado por alta demanda. Toca Reintentar en unos segundos ✨"
            isAppCheckOrAuth ->
                if (!appCheckConfigIssue.isNullOrBlank()) {
                    "Falta configurar la verificación segura de esta compilación para conectar con Varka."
                } else {
                    "No se pudo verificar la conexión segura con Varka en esta versión. Si compilaste el APK con otra firma, registra su huella SHA-256 en Firebase Console."
                }
            else ->
                "Varka tuvo un pequeño contratiempo al inspirarse. Intenta otra vez ✨"
        }
    }
}
