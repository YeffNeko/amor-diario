package com.example.amordiario.ai

import android.annotation.SuppressLint
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AudioTranscriptionConfig
import com.google.firebase.ai.type.ContextWindowCompressionConfig
import com.google.firebase.ai.type.InlineData
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.LiveServerContent
import com.google.firebase.ai.type.LiveServerGoAway
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.liveGenerationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.sqrt

private const val TAG = "LiveTranslatorService"
private const val LIVE_MODEL_NAME = "gemini-3.8-live"
private const val INPUT_SAMPLE_RATE_HZ = 16_000
private const val OUTPUT_SAMPLE_RATE_HZ = 24_000
private const val INPUT_CHUNK_BYTES = 3_200 // ~100ms of 16kHz 16-bit mono PCM

enum class LiveTranslatorStatus {
    IDLE,
    CONNECTING,
    LISTENING,
    TRANSLATING,
    ERROR
}

data class LiveTranslationTurn(
    val id: String = UUID.randomUUID().toString(),
    val originalText: String,
    val translatedText: String,
    val sourceLabel: String,
    val targetLabel: String,
    val bidirectional: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)

data class LiveTranslatorUiState(
    val status: LiveTranslatorStatus = LiveTranslatorStatus.IDLE,
    val sourceLanguage: TranslationLanguage = LiveTranslationCatalog.DEFAULT_SOURCE,
    val targetLanguage: TranslationLanguage = LiveTranslationCatalog.DEFAULT_TARGET,
    val autoConversationMode: Boolean = false,
    val voicePreset: LiveVoicePreset = LiveTranslationCatalog.DEFAULT_VOICE,
    val isMicMuted: Boolean = false,
    val isSpeakerEnabled: Boolean = true,
    val micLevel: Float = 0f,
    val isModelSpeaking: Boolean = false,
    val liveInputTranscript: String = "",
    val liveOutputTranscript: String = "",
    val turns: List<LiveTranslationTurn> = emptyList(),
    val warningMessage: String? = null,
    val errorMessage: String? = null,
    val activeModelName: String = LIVE_MODEL_NAME
) {
    val isActive: Boolean
        get() = status == LiveTranslatorStatus.CONNECTING ||
            status == LiveTranslatorStatus.LISTENING ||
            status == LiveTranslatorStatus.TRANSLATING
}

/**
 * Real-time bidirectional speech-to-speech translator powered by Firebase AI Logic Live API
 * (`gemini-3.8-live`) with App Check attestation. No hardcoded API keys and no tools.
 *
 * Streams 16 kHz PCM mono microphone input up and plays 24 kHz PCM mono translated audio back
 * while surfacing live `inputAudioTranscription` and `outputAudioTranscription` captions.
 */
@OptIn(PublicPreviewAPI::class)
class LiveTranslatorService {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow(LiveTranslatorUiState())
    val state: StateFlow<LiveTranslatorUiState> = _state.asStateFlow()

    @Volatile
    private var activeSession: LiveSession? = null
    @Volatile
    private var audioRecord: AudioRecord? = null
    @Volatile
    private var audioTrack: AudioTrack? = null
    @Volatile
    private var recordJob: Job? = null
    @Volatile
    private var receiveJob: Job? = null
    @Volatile
    private var connectJob: Job? = null

    private val inputBuffer = StringBuilder()
    private val outputBuffer = StringBuilder()

    fun setSourceLanguage(lang: TranslationLanguage) {
        if (_state.value.sourceLanguage.code == lang.code) return
        val wasActive = _state.value.isActive
        _state.update { it.copy(sourceLanguage = lang, errorMessage = null) }
        if (wasActive) restartSession()
    }

    fun setTargetLanguage(lang: TranslationLanguage) {
        if (lang.isAuto) return
        if (_state.value.targetLanguage.code == lang.code) return
        val wasActive = _state.value.isActive
        _state.update { it.copy(targetLanguage = lang, errorMessage = null) }
        if (wasActive) restartSession()
    }

    fun swapLanguages() {
        val current = _state.value
        val nextSource = current.targetLanguage
        val nextTarget = if (current.sourceLanguage.isAuto) {
            if (current.targetLanguage.code.startsWith("es", ignoreCase = true)) {
                LiveTranslationCatalog.findByCode("en-US") ?: LiveTranslationCatalog.DEFAULT_TARGET
            } else {
                LiveTranslationCatalog.findByCode("es-US") ?: LiveTranslationCatalog.DEFAULT_TARGET
            }
        } else {
            current.sourceLanguage
        }
        val wasActive = current.isActive
        _state.update {
            it.copy(
                sourceLanguage = nextSource,
                targetLanguage = nextTarget,
                errorMessage = null
            )
        }
        if (wasActive) restartSession()
    }

    fun setAutoConversationMode(enabled: Boolean) {
        val current = _state.value
        if (current.autoConversationMode == enabled) return
        val wasActive = current.isActive
        val nextSource = if (enabled && current.sourceLanguage.isAuto) {
            effectiveConversationPair(current.sourceLanguage, current.targetLanguage).first
        } else {
            current.sourceLanguage
        }
        _state.update {
            it.copy(
                autoConversationMode = enabled,
                sourceLanguage = nextSource,
                errorMessage = null
            )
        }
        if (wasActive) restartSession()
    }

    fun toggleAutoConversationMode() {
        setAutoConversationMode(!_state.value.autoConversationMode)
    }

    fun effectiveConversationPair(
        source: TranslationLanguage = _state.value.sourceLanguage,
        target: TranslationLanguage = _state.value.targetLanguage
    ): Pair<TranslationLanguage, TranslationLanguage> {
        val resolvedA = if (source.isAuto || source.code.equals(target.code, ignoreCase = true)) {
            if (target.code.startsWith("es", ignoreCase = true)) {
                LiveTranslationCatalog.findByCode("en-US") ?: LiveTranslationCatalog.DEFAULT_TARGET
            } else {
                LiveTranslationCatalog.findByCode("es-US") ?: LiveTranslationCatalog.DEFAULT_TARGET
            }
        } else {
            source
        }
        val resolvedB = if (target.code.equals(resolvedA.code, ignoreCase = true)) {
            if (resolvedA.code.startsWith("es", ignoreCase = true)) {
                LiveTranslationCatalog.findByCode("en-US") ?: LiveTranslationCatalog.DEFAULT_TARGET
            } else {
                LiveTranslationCatalog.findByCode("es-US") ?: LiveTranslationCatalog.DEFAULT_TARGET
            }
        } else {
            target
        }
        return resolvedA to resolvedB
    }

    fun setVoicePreset(preset: LiveVoicePreset) {
        if (_state.value.voicePreset.id == preset.id) return
        val wasActive = _state.value.isActive
        _state.update { it.copy(voicePreset = preset, errorMessage = null) }
        if (wasActive) restartSession()
    }

    fun toggleMicMute() {
        _state.update { it.copy(isMicMuted = !it.isMicMuted, micLevel = if (!it.isMicMuted) 0f else it.micLevel) }
    }

    fun toggleSpeaker() {
        val nextEnabled = !_state.value.isSpeakerEnabled
        _state.update { it.copy(isSpeakerEnabled = nextEnabled) }
        if (!nextEnabled) {
            flushPlaybackBuffer()
        }
    }

    fun clearHistory() {
        inputBuffer.setLength(0)
        outputBuffer.setLength(0)
        _state.update {
            it.copy(
                turns = emptyList(),
                liveInputTranscript = "",
                liveOutputTranscript = "",
                warningMessage = null,
                errorMessage = null
            )
        }
    }

    fun startSession() {
        val current = _state.value
        if (current.status == LiveTranslatorStatus.CONNECTING ||
            current.status == LiveTranslatorStatus.LISTENING ||
            current.status == LiveTranslatorStatus.TRANSLATING
        ) {
            return
        }
        launchSession(current.sourceLanguage, current.targetLanguage, current.voicePreset, current.autoConversationMode)
    }

    private fun restartSession() {
        val snapshot = _state.value
        scope.launch {
            teardownSessionSync()
            launchSession(
                snapshot.sourceLanguage,
                snapshot.targetLanguage,
                snapshot.voicePreset,
                snapshot.autoConversationMode
            )
        }
    }

    private fun launchSession(
        sourceLang: TranslationLanguage,
        targetLang: TranslationLanguage,
        voicePreset: LiveVoicePreset,
        autoConversation: Boolean
    ) {
        connectJob?.cancel()
        inputBuffer.setLength(0)
        outputBuffer.setLength(0)
        val (effectiveSource, effectiveTarget) = if (autoConversation) {
            effectiveConversationPair(sourceLang, targetLang)
        } else {
            sourceLang to targetLang
        }
        _state.update {
            it.copy(
                status = LiveTranslatorStatus.CONNECTING,
                liveInputTranscript = "",
                liveOutputTranscript = "",
                micLevel = 0f,
                isModelSpeaking = false,
                warningMessage = null,
                errorMessage = null
            )
        }

        connectJob = scope.launch {
            try {
                val instruction = buildTranslatorInstruction(effectiveSource, effectiveTarget, autoConversation)
                val liveModel = Firebase.ai.liveModel(
                    modelName = LIVE_MODEL_NAME,
                    generationConfig = liveGenerationConfig {
                        responseModality = ResponseModality.AUDIO
                        speechConfig = SpeechConfig(voice = Voice(voicePreset.id))
                        inputAudioTranscription = AudioTranscriptionConfig()
                        outputAudioTranscription = AudioTranscriptionConfig()
                        contextWindowCompression = ContextWindowCompressionConfig()
                    },
                    systemInstruction = content { text(instruction) }
                )

                val session = liveModel.connect()
                currentCoroutineContext().ensureActive()
                activeSession = session

                initAudioTrack()
                _state.update { it.copy(status = LiveTranslatorStatus.LISTENING, errorMessage = null) }

                startReceivingLoop(session, effectiveSource, effectiveTarget, autoConversation)
                startRecordingLoop(session)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start live translation session", e)
                val friendly = formatFriendlyLiveError(e)
                teardownSessionSync()
                _state.update {
                    it.copy(
                        status = LiveTranslatorStatus.ERROR,
                        errorMessage = friendly,
                        micLevel = 0f,
                        isModelSpeaking = false
                    )
                }
            }
        }
    }

    fun sendTextToTranslate(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        scope.launch {
            val session = activeSession
            if (session == null || session.isClosed()) {
                _state.update {
                    it.copy(errorMessage = "Inicia el traductor primero para traducir voz o texto en vivo.")
                }
                return@launch
            }
            try {
                val current = _state.value
                inputBuffer.setLength(0)
                inputBuffer.append(text)
                outputBuffer.setLength(0)
                _state.update {
                    it.copy(
                        status = LiveTranslatorStatus.TRANSLATING,
                        liveInputTranscript = text,
                        liveOutputTranscript = "",
                        errorMessage = null
                    )
                }
                val prompt = if (current.autoConversationMode) {
                    val (langA, langB) = effectiveConversationPair(current.sourceLanguage, current.targetLanguage)
                    "Detect whether the following text is in ${langA.nameEn} (${langA.code}) or ${langB.nameEn} (${langB.code}) and translate it faithfully into the OTHER language only: $text"
                } else {
                    "Translate faithfully into ${current.targetLanguage.nameEn} (${current.targetLanguage.code}): $text"
                }
                session.send(
                    content = content("user") { text(prompt) },
                    turnComplete = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send text for live translation", e)
                _state.update { it.copy(errorMessage = formatFriendlyLiveError(e)) }
            }
        }
    }

    private fun startReceivingLoop(
        session: LiveSession,
        sourceLang: TranslationLanguage,
        targetLang: TranslationLanguage,
        autoConversation: Boolean
    ) {
        receiveJob?.cancel()
        receiveJob = scope.launch {
            try {
                session.receive().collect { message ->
                    when (message) {
                        is LiveServerContent -> {
                            handleServerContent(message, sourceLang, targetLang, autoConversation)
                        }
                        is LiveServerGoAway -> {
                            val secs = (message.timeLeft?.inWholeSeconds ?: 0L).coerceAtLeast(0L)
                            _state.update {
                                it.copy(
                                    warningMessage = "La sesión en vivo se renovará pronto (${secs}s restantes)."
                                )
                            }
                        }
                        else -> Unit
                    }
                }
                // Stream completed naturally
                if (isActive && _state.value.isActive) {
                    teardownSessionSync()
                    _state.update {
                        it.copy(
                            status = LiveTranslatorStatus.IDLE,
                            micLevel = 0f,
                            isModelSpeaking = false
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Live receive stream error", e)
                val friendly = formatFriendlyLiveError(e)
                teardownSessionSync()
                _state.update {
                    it.copy(
                        status = LiveTranslatorStatus.ERROR,
                        errorMessage = friendly,
                        micLevel = 0f,
                        isModelSpeaking = false
                    )
                }
            }
        }
    }

    private fun handleServerContent(
        contentMsg: LiveServerContent,
        sourceLang: TranslationLanguage,
        targetLang: TranslationLanguage,
        autoConversation: Boolean
    ) {
        if (contentMsg.interrupted) {
            flushPlaybackBuffer()
            _state.update { it.copy(isModelSpeaking = false) }
        }

        val inputChunk = contentMsg.inputTranscription?.text.orEmpty()
        if (inputChunk.isNotEmpty()) {
            inputBuffer.append(inputChunk)
            _state.update {
                it.copy(
                    liveInputTranscript = inputBuffer.toString().trim(),
                    status = LiveTranslatorStatus.TRANSLATING
                )
            }
        }

        val outputChunk = contentMsg.outputTranscription?.text.orEmpty()
        if (outputChunk.isNotEmpty()) {
            outputBuffer.append(outputChunk)
            _state.update {
                it.copy(
                    liveOutputTranscript = outputBuffer.toString().trim(),
                    status = LiveTranslatorStatus.TRANSLATING
                )
            }
        }

        val parts = contentMsg.content?.parts.orEmpty()
        for (part in parts) {
            if (part is InlineDataPart && part.mimeType.startsWith("audio/pcm", ignoreCase = true)) {
                val pcmBytes = part.inlineData
                if (pcmBytes.isNotEmpty() && _state.value.isSpeakerEnabled) {
                    playPcmChunk(pcmBytes)
                    _state.update {
                        it.copy(
                            isModelSpeaking = true,
                            status = LiveTranslatorStatus.TRANSLATING
                        )
                    }
                }
            }
        }

        if (contentMsg.turnComplete) {
            val finalInput = inputBuffer.toString().trim()
            val finalOutput = outputBuffer.toString().trim()
            inputBuffer.setLength(0)
            outputBuffer.setLength(0)

            _state.update { prev ->
                val updatedTurns = if (finalInput.isNotEmpty() || finalOutput.isNotEmpty()) {
                    val nextTurn = LiveTranslationTurn(
                        originalText = finalInput.ifEmpty { "…" },
                        translatedText = finalOutput.ifEmpty { "…" },
                        sourceLabel = sourceLang.displayLabel,
                        targetLabel = targetLang.displayLabel,
                        bidirectional = autoConversation
                    )
                    (prev.turns + nextTurn).takeLast(60)
                } else {
                    prev.turns
                }
                prev.copy(
                    turns = updatedTurns,
                    liveInputTranscript = "",
                    liveOutputTranscript = "",
                    isModelSpeaking = false,
                    status = if (prev.isActive) LiveTranslatorStatus.LISTENING else prev.status
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun startRecordingLoop(session: LiveSession) {
        recordJob?.cancel()
        recordJob = scope.launch(Dispatchers.IO) {
            val minBuf = AudioRecord.getMinBufferSize(
                INPUT_SAMPLE_RATE_HZ,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuf <= 0) {
                _state.update {
                    it.copy(
                        status = LiveTranslatorStatus.ERROR,
                        errorMessage = "El micrófono no admite captura PCM de 16 kHz en este dispositivo."
                    )
                }
                return@launch
            }

            val bufferSize = maxOf(minBuf * 2, INPUT_CHUNK_BYTES * 2)
            val recorder = createAudioRecord(bufferSize)
            if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
                recorder?.release()
                _state.update {
                    it.copy(
                        status = LiveTranslatorStatus.ERROR,
                        errorMessage = "No se pudo iniciar el micrófono. Revisa el permiso de audio."
                    )
                }
                return@launch
            }

            audioRecord = recorder
            val chunk = ByteArray(INPUT_CHUNK_BYTES)
            try {
                recorder.startRecording()
                var lastLevelDispatchMs = 0L
                while (isActive && !session.isClosed()) {
                    val read = recorder.read(chunk, 0, chunk.size)
                    if (read > 0) {
                        val muted = _state.value.isMicMuted
                        if (!muted) {
                            val now = System.currentTimeMillis()
                            if (now - lastLevelDispatchMs >= 75L) {
                                lastLevelDispatchMs = now
                                val level = computeNormalizedRms(chunk, read)
                                _state.update { it.copy(micLevel = level) }
                            }
                            val payload = if (read == chunk.size) chunk.copyOf() else chunk.copyOf(read)
                            session.sendAudioRealtime(
                                InlineData(payload, "audio/pcm;rate=$INPUT_SAMPLE_RATE_HZ")
                            )
                        }
                    } else if (read < 0) {
                        Log.w(TAG, "AudioRecord read error code=$read")
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error during live microphone capture", e)
                if (isActive && _state.value.isActive) {
                    _state.update {
                        it.copy(
                            status = LiveTranslatorStatus.ERROR,
                            errorMessage = formatFriendlyLiveError(e),
                            micLevel = 0f
                        )
                    }
                }
            } finally {
                try {
                    if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                        recorder.stop()
                    }
                } catch (_: Exception) {
                }
                try {
                    recorder.release()
                } catch (_: Exception) {
                }
                if (audioRecord === recorder) audioRecord = null
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun createAudioRecord(bufferSize: Int): AudioRecord? {
        return try {
            val primary = AudioRecord(
                MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                INPUT_SAMPLE_RATE_HZ,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize
            )
            if (primary.state == AudioRecord.STATE_INITIALIZED) return primary
            primary.release()
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                INPUT_SAMPLE_RATE_HZ,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize
            )
        } catch (e: Exception) {
            Log.e(TAG, "Unable to construct AudioRecord", e)
            null
        }
    }

    private fun initAudioTrack() {
        releaseAudioTrack()
        val minBuf = AudioTrack.getMinBufferSize(
            OUTPUT_SAMPLE_RATE_HZ,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(OUTPUT_SAMPLE_RATE_HZ / 2)

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

        val format = AudioFormat.Builder()
            .setSampleRate(OUTPUT_SAMPLE_RATE_HZ)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .build()

        val track = AudioTrack.Builder()
            .setAudioAttributes(attrs)
            .setAudioFormat(format)
            .setBufferSizeInBytes(minBuf * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        if (track.state == AudioTrack.STATE_INITIALIZED) {
            track.play()
            audioTrack = track
        } else {
            track.release()
        }
    }

    private fun playPcmChunk(pcmBytes: ByteArray) {
        val track = audioTrack ?: return
        try {
            if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
                track.play()
            }
            track.write(pcmBytes, 0, pcmBytes.size, AudioTrack.WRITE_BLOCKING)
        } catch (e: Exception) {
            Log.w(TAG, "AudioTrack write skipped: ${e.message}")
        }
    }

    private fun flushPlaybackBuffer() {
        val track = audioTrack ?: return
        try {
            track.pause()
            track.flush()
            track.play()
        } catch (_: Exception) {
        }
    }

    private fun releaseAudioTrack() {
        val track = audioTrack ?: return
        audioTrack = null
        try {
            track.pause()
            track.flush()
            track.stop()
        } catch (_: Exception) {
        }
        try {
            track.release()
        } catch (_: Exception) {
        }
    }

    fun stopSession() {
        connectJob?.cancel()
        connectJob = null
        scope.launch {
            teardownSessionSync()
            _state.update {
                it.copy(
                    status = LiveTranslatorStatus.IDLE,
                    micLevel = 0f,
                    isModelSpeaking = false,
                    liveInputTranscript = "",
                    liveOutputTranscript = "",
                    warningMessage = null
                )
            }
        }
    }

    private suspend fun teardownSessionSync() = withContext(Dispatchers.IO) {
        recordJob?.cancel()
        recordJob = null
        receiveJob?.cancel()
        receiveJob = null

        val recorder = audioRecord
        audioRecord = null
        if (recorder != null) {
            try {
                if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) recorder.stop()
            } catch (_: Exception) {
            }
            try {
                recorder.release()
            } catch (_: Exception) {
            }
        }

        releaseAudioTrack()

        val session = activeSession
        activeSession = null
        if (session != null) {
            try {
                session.stopReceiving()
            } catch (_: Exception) {
            }
            try {
                session.close()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        scope.launch {
            teardownSessionSync()
            scope.cancel()
        }
    }

    private fun buildTranslatorInstruction(
        source: TranslationLanguage,
        target: TranslationLanguage,
        autoConversation: Boolean
    ): String {
        if (autoConversation) {
            return "You are a real-time simultaneous TWO-WAY interpreter sharing a SINGLE microphone between two people. " +
                "Language A is ${source.nameEn} (${source.code}) and Language B is ${target.nameEn} (${target.code}). " +
                "For every spoken turn, automatically detect whether the speaker spoke Language A (${source.nameEn}) or Language B (${target.nameEn}). " +
                "If they spoke ${source.nameEn}, translate and respond EXCLUSIVELY in ${target.nameEn} (${target.code}). " +
                "If they spoke ${target.nameEn}, translate and respond EXCLUSIVELY in ${source.nameEn} (${source.code}). " +
                "Translate the speaker's exact meaning, tone, emotion, and register naturally. " +
                "Do NOT answer questions, do NOT add commentary, greetings, or language labels, and do NOT repeat the original language. " +
                "Only speak the translated words directly and concisely."
        }
        val sourceClause = if (source.isAuto) {
            "Automatically detect whatever language the speaker uses."
        } else {
            "The speaker will primarily speak ${source.nameEn} (${source.code}), though if you hear another language still translate it."
        }
        return "You are a real-time simultaneous speech-to-speech translator. " +
            "$sourceClause " +
            "RESPOND EXCLUSIVELY IN ${target.nameEn} (${target.code}). YOU MUST SPEAK UNMISTAKABLY IN ${target.nameEn}. " +
            "Translate the speaker's exact meaning, tone, emotion, and register into natural ${target.nameEn} speech. " +
            "Do NOT answer questions, do NOT add commentary, greetings, or explanations, and do NOT repeat the original language. " +
            "Only speak the translated words directly and concisely."
    }

    private fun computeNormalizedRms(bytes: ByteArray, length: Int): Float {
        var sum = 0.0
        val sampleCount = length / 2
        if (sampleCount <= 0) return 0f
        var i = 0
        while (i + 1 < length) {
            val lo = bytes[i].toInt() and 0xFF
            val hi = bytes[i + 1].toInt()
            val sample = (hi shl 8) or lo
            val normalized = sample / 32768.0
            sum += normalized * normalized
            i += 2
        }
        val rms = sqrt(sum / sampleCount).toFloat()
        return (rms * 3.8f).coerceIn(0f, 1f)
    }

    private fun formatFriendlyLiveError(error: Throwable): String {
        val msg = generateSequence(error) { it.cause }
            .take(5)
            .joinToString(" | ") { "${it::class.java.simpleName}: ${it.message.orEmpty()}" }
            .lowercase()

        return when {
            "app check" in msg || "attestation" in msg || "403" in msg || "permission_denied" in msg ->
                if (!appCheckConfigIssue.isNullOrBlank()) {
                    "Falta la verificación segura de Firebase en esta compilación para usar el Traductor en vivo."
                } else {
                    "No se pudo verificar la conexión segura con Gemini Live (403/App Check)."
                }
            "quota" in msg || "429" in msg || "resource_exhausted" in msg ->
                "El traductor en vivo está temporalmente saturado. Espera unos segundos e intenta otra vez."
            "unknownhost" in msg || "network" in msg || "connect" in msg || "timeout" in msg || "socket" in msg ->
                "Sin conexión estable para traducir en tiempo real. Revisa tu internet e intenta nuevamente."
            "not found" in msg || "unsupported" in msg || "404" in msg ->
                "El modelo en vivo ($LIVE_MODEL_NAME) no está disponible en esta región o configuración."
            else ->
                error.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "No se pudo mantener la sesión de traducción en vivo. Intenta de nuevo."
        }
    }
}
