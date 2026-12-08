package com.example.amordiario.call

import android.content.Context
import android.util.Log
import org.webrtc.AudioSource
import org.webrtc.AudioTrack
import org.webrtc.Camera2Enumerator
import org.webrtc.CameraVideoCapturer
import org.webrtc.DataChannel
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RendererCommon
import org.webrtc.RtpReceiver
import org.webrtc.RtpTransceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.SurfaceTextureHelper
import org.webrtc.SurfaceViewRenderer
import org.webrtc.VideoSource
import org.webrtc.VideoTrack
import org.webrtc.audio.AudioDeviceModule
import org.webrtc.audio.JavaAudioDeviceModule

class WebRtcCallEngine(
    context: Context,
    private val isVideoCall: Boolean,
    private val onLocalIceCandidate: (sdpMid: String, sdpMLineIndex: Int, sdpCandidate: String) -> Unit,
    private val onMediaConnected: () -> Unit,
    private val onMediaFailure: (String) -> Unit
) {
    private val appContext = context.applicationContext
    private val eglBase: EglBase = EglBase.create()
    private val lock = Any()

    private var audioDeviceModule: AudioDeviceModule? = null
    private var factory: PeerConnectionFactory? = null
    private var peerConnection: PeerConnection? = null
    private var audioSource: AudioSource? = null
    private var localAudioTrack: AudioTrack? = null
    private var videoSource: VideoSource? = null
    private var localVideoTrack: VideoTrack? = null
    private var remoteVideoTrack: VideoTrack? = null
    private var videoCapturer: CameraVideoCapturer? = null
    private var surfaceTextureHelper: SurfaceTextureHelper? = null

    private var localRenderer: SurfaceViewRenderer? = null
    private var remoteRenderer: SurfaceViewRenderer? = null
    private val initializedRenderers = mutableSetOf<SurfaceViewRenderer>()

    private val pendingRemoteCandidates = mutableListOf<IceCandidate>()
    private var remoteDescriptionApplied = false

    @Volatile
    private var disposed = false

    companion object {
        private const val TAG = "WebRtcCallEngine"

        @Volatile
        private var webrtcInitialized = false

        private fun ensureWebRtcInitialized(appContext: Context) {
            if (webrtcInitialized) return
            synchronized(this) {
                if (webrtcInitialized) return
                PeerConnectionFactory.initialize(
                    PeerConnectionFactory.InitializationOptions.builder(appContext)
                        .setEnableInternalTracer(false)
                        .createInitializationOptions()
                )
                webrtcInitialized = true
            }
        }
    }

    init {
        initializeEngine()
    }

    private fun initializeEngine() {
        try {
            ensureWebRtcInitialized(appContext)

            val adm = JavaAudioDeviceModule.builder(appContext)
                .setUseHardwareAcousticEchoCanceler(true)
                .setUseHardwareNoiseSuppressor(true)
                .createAudioDeviceModule()
            audioDeviceModule = adm

            val encoderFactory = DefaultVideoEncoderFactory(eglBase.eglBaseContext, true, true)
            val decoderFactory = DefaultVideoDecoderFactory(eglBase.eglBaseContext)

            val pcFactory = PeerConnectionFactory.builder()
                .setAudioDeviceModule(adm)
                .setVideoEncoderFactory(encoderFactory)
                .setVideoDecoderFactory(decoderFactory)
                .createPeerConnectionFactory()
            factory = pcFactory

            val iceServers = listOf(
                PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
                PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer()
            )
            val rtcConfig = PeerConnection.RTCConfiguration(iceServers).apply {
                sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
                continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
            }

            val pc = pcFactory.createPeerConnection(rtcConfig, createObserver())
                ?: throw IllegalStateException("No se pudo crear PeerConnection")
            peerConnection = pc

            val audioConstraints = MediaConstraints().apply {
                mandatory.add(MediaConstraints.KeyValuePair("googEchoCancellation", "true"))
                mandatory.add(MediaConstraints.KeyValuePair("googNoiseSuppression", "true"))
                mandatory.add(MediaConstraints.KeyValuePair("googAutoGainControl", "true"))
            }
            val aSource = pcFactory.createAudioSource(audioConstraints)
            audioSource = aSource
            val aTrack = pcFactory.createAudioTrack("ARDAMSa0", aSource).apply { setEnabled(true) }
            localAudioTrack = aTrack
            pc.addTrack(aTrack, listOf("ARDAMS"))

            if (isVideoCall) {
                setupLocalVideo(pcFactory, pc)
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error initializing WebRtcCallEngine", e)
            onMediaFailure("No se pudo iniciar el motor multimedia: ${e.message ?: "error interno"}")
        }
    }

    private fun setupLocalVideo(pcFactory: PeerConnectionFactory, pc: PeerConnection) {
        val capturer = createCameraCapturer() ?: return
        videoCapturer = capturer
        val textureHelper = SurfaceTextureHelper.create("CoreLinkCaptureThread", eglBase.eglBaseContext)
        surfaceTextureHelper = textureHelper
        val vSource = pcFactory.createVideoSource(capturer.isScreencast)
        videoSource = vSource
        capturer.initialize(textureHelper, appContext, vSource.capturerObserver)
        runCatching {
            capturer.startCapture(720, 1280, 30)
        }.onFailure {
            runCatching { capturer.startCapture(640, 480, 24) }
        }
        val vTrack = pcFactory.createVideoTrack("ARDAMSv0", vSource).apply { setEnabled(true) }
        localVideoTrack = vTrack
        pc.addTrack(vTrack, listOf("ARDAMS"))
        synchronized(lock) {
            localRenderer?.let { renderer ->
                runCatching { vTrack.addSink(renderer) }
            }
        }
    }

    private fun createCameraCapturer(): CameraVideoCapturer? {
        val enumerator = Camera2Enumerator(appContext)
        val deviceNames = enumerator.deviceNames
        val front = deviceNames.firstOrNull { enumerator.isFrontFacing(it) }
        if (front != null) {
            enumerator.createCapturer(front, null)?.let { return it }
        }
        for (name in deviceNames) {
            if (!enumerator.isFrontFacing(name)) {
                enumerator.createCapturer(name, null)?.let { return it }
            }
        }
        return null
    }

    private fun createObserver() = object : PeerConnection.Observer {
        override fun onSignalingChange(state: PeerConnection.SignalingState?) {}

        override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {
            if (disposed) return
            when (state) {
                PeerConnection.IceConnectionState.CONNECTED,
                PeerConnection.IceConnectionState.COMPLETED -> onMediaConnected()
                PeerConnection.IceConnectionState.FAILED ->
                    onMediaFailure("La conexión de red de la llamada falló.")
                else -> Unit
            }
        }

        override fun onConnectionChange(newState: PeerConnection.PeerConnectionState?) {
            if (disposed) return
            when (newState) {
                PeerConnection.PeerConnectionState.CONNECTED -> onMediaConnected()
                PeerConnection.PeerConnectionState.FAILED ->
                    onMediaFailure("No se pudo establecer la llamada.")
                else -> Unit
            }
        }

        override fun onIceConnectionReceivingChange(receiving: Boolean) {}

        override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) {}

        override fun onIceCandidate(candidate: IceCandidate?) {
            if (disposed || candidate == null) return
            onLocalIceCandidate(
                candidate.sdpMid.orEmpty(),
                candidate.sdpMLineIndex,
                candidate.sdp
            )
        }

        override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {}

        override fun onAddStream(stream: MediaStream?) {
            if (disposed || stream == null) return
            val remoteTrack = stream.videoTracks.firstOrNull() ?: return
            attachRemoteTrack(remoteTrack)
        }

        override fun onRemoveStream(stream: MediaStream?) {}

        override fun onDataChannel(channel: DataChannel?) {}

        override fun onRenegotiationNeeded() {}

        override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {
            if (disposed) return
            val track = receiver?.track() as? VideoTrack ?: return
            attachRemoteTrack(track)
        }

        override fun onTrack(transceiver: RtpTransceiver?) {
            if (disposed) return
            val track = transceiver?.receiver?.track() as? VideoTrack ?: return
            attachRemoteTrack(track)
        }
    }

    private fun attachRemoteTrack(track: VideoTrack) {
        synchronized(lock) {
            if (disposed) return
            remoteVideoTrack = track
            track.setEnabled(true)
            remoteRenderer?.let { renderer ->
                runCatching { track.addSink(renderer) }
            }
        }
    }

    fun attachLocalRenderer(renderer: SurfaceViewRenderer, mirror: Boolean) {
        synchronized(lock) {
            if (disposed) return
            ensureRendererInitialized(renderer, mirror)
            localRenderer = renderer
            localVideoTrack?.let { track ->
                runCatching { track.addSink(renderer) }
            }
        }
    }

    fun updateLocalRendererMirror(mirror: Boolean) {
        synchronized(lock) {
            runCatching { localRenderer?.setMirror(mirror) }
        }
    }

    fun detachLocalRenderer(renderer: SurfaceViewRenderer) {
        synchronized(lock) {
            if (localRenderer === renderer) {
                localRenderer = null
            }
            runCatching { localVideoTrack?.removeSink(renderer) }
            releaseRendererSafely(renderer)
        }
    }

    fun attachRemoteRenderer(renderer: SurfaceViewRenderer) {
        synchronized(lock) {
            if (disposed) return
            ensureRendererInitialized(renderer, mirror = false)
            remoteRenderer = renderer
            remoteVideoTrack?.let { track ->
                runCatching { track.addSink(renderer) }
            }
        }
    }

    fun detachRemoteRenderer(renderer: SurfaceViewRenderer) {
        synchronized(lock) {
            if (remoteRenderer === renderer) {
                remoteRenderer = null
            }
            runCatching { remoteVideoTrack?.removeSink(renderer) }
            releaseRendererSafely(renderer)
        }
    }

    private fun ensureRendererInitialized(renderer: SurfaceViewRenderer, mirror: Boolean) {
        if (!initializedRenderers.contains(renderer)) {
            runCatching {
                renderer.init(eglBase.eglBaseContext, null)
                renderer.setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FILL)
                renderer.setEnableHardwareScaler(true)
                renderer.setMirror(mirror)
                initializedRenderers.add(renderer)
            }
        } else {
            runCatching { renderer.setMirror(mirror) }
        }
    }

    private fun releaseRendererSafely(renderer: SurfaceViewRenderer) {
        if (initializedRenderers.remove(renderer)) {
            runCatching { renderer.clearImage() }
            runCatching { renderer.release() }
        }
    }

    fun createOffer(onOfferCreated: (String) -> Unit, onError: (String) -> Unit) {
        val pc = peerConnection ?: run {
            onError("PeerConnection no disponible")
            return
        }
        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", if (isVideoCall) "true" else "false"))
        }
        pc.createOffer(object : SimpleSdpObserver() {
            override fun onCreateSuccess(desc: SessionDescription?) {
                if (disposed || desc == null) return
                pc.setLocalDescription(object : SimpleSdpObserver() {
                    override fun onSetSuccess() {
                        if (!disposed) onOfferCreated(desc.description)
                    }

                    override fun onSetFailure(error: String?) {
                        if (!disposed) onError(error ?: "Error configurando SDP local")
                    }
                }, desc)
            }

            override fun onCreateFailure(error: String?) {
                if (!disposed) onError(error ?: "Error creando oferta de llamada")
            }
        }, constraints)
    }

    fun applyRemoteOfferAndCreateAnswer(
        offerSdp: String,
        onAnswerCreated: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val pc = peerConnection ?: run {
            onError("PeerConnection no disponible")
            return
        }
        val remoteDesc = SessionDescription(SessionDescription.Type.OFFER, offerSdp)
        pc.setRemoteDescription(object : SimpleSdpObserver() {
            override fun onSetSuccess() {
                if (disposed) return
                flushPendingIceCandidatesLocked(pc)
                val constraints = MediaConstraints().apply {
                    mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
                    mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", if (isVideoCall) "true" else "false"))
                }
                pc.createAnswer(object : SimpleSdpObserver() {
                    override fun onCreateSuccess(desc: SessionDescription?) {
                        if (disposed || desc == null) return
                        pc.setLocalDescription(object : SimpleSdpObserver() {
                            override fun onSetSuccess() {
                                if (!disposed) onAnswerCreated(desc.description)
                            }

                            override fun onSetFailure(error: String?) {
                                if (!disposed) onError(error ?: "Error guardando respuesta local")
                            }
                        }, desc)
                    }

                    override fun onCreateFailure(error: String?) {
                        if (!disposed) onError(error ?: "Error creando respuesta de llamada")
                    }
                }, constraints)
            }

            override fun onSetFailure(error: String?) {
                if (!disposed) onError(error ?: "Error aplicando oferta remota")
            }
        }, remoteDesc)
    }

    fun applyRemoteAnswer(answerSdp: String, onError: (String) -> Unit) {
        val pc = peerConnection ?: return
        synchronized(lock) {
            if (disposed || remoteDescriptionApplied) return
        }
        val remoteDesc = SessionDescription(SessionDescription.Type.ANSWER, answerSdp)
        pc.setRemoteDescription(object : SimpleSdpObserver() {
            override fun onSetSuccess() {
                if (disposed) return
                flushPendingIceCandidatesLocked(pc)
            }

            override fun onSetFailure(error: String?) {
                if (!disposed) onError(error ?: "Error aplicando respuesta remota")
            }
        }, remoteDesc)
    }

    fun addRemoteIceCandidate(sdpMid: String, sdpMLineIndex: Int, sdpCandidate: String) {
        val candidate = IceCandidate(sdpMid, sdpMLineIndex, sdpCandidate)
        synchronized(lock) {
            if (disposed) return
            val pc = peerConnection
            if (remoteDescriptionApplied && pc != null) {
                runCatching { pc.addIceCandidate(candidate) }
            } else {
                pendingRemoteCandidates.add(candidate)
            }
        }
    }

    private fun flushPendingIceCandidatesLocked(pc: PeerConnection) {
        synchronized(lock) {
            remoteDescriptionApplied = true
            pendingRemoteCandidates.forEach { candidate ->
                runCatching { pc.addIceCandidate(candidate) }
            }
            pendingRemoteCandidates.clear()
        }
    }

    fun setMicEnabled(enabled: Boolean) {
        runCatching { localAudioTrack?.setEnabled(enabled) }
    }

    fun setCameraEnabled(enabled: Boolean) {
        runCatching { localVideoTrack?.setEnabled(enabled) }
    }

    fun switchCamera(onDone: (isFront: Boolean) -> Unit) {
        val capturer = videoCapturer ?: return
        runCatching {
            capturer.switchCamera(object : CameraVideoCapturer.CameraSwitchHandler {
                override fun onCameraSwitchDone(isFrontCamera: Boolean) {
                    updateLocalRendererMirror(isFrontCamera)
                    onDone(isFrontCamera)
                }

                override fun onCameraSwitchError(errorDescription: String?) {
                    Log.d(TAG, "Camera switch error: $errorDescription")
                }
            })
        }
    }

    fun dispose() {
        synchronized(lock) {
            if (disposed) return
            disposed = true

            localRenderer?.let { renderer ->
                runCatching { localVideoTrack?.removeSink(renderer) }
                releaseRendererSafely(renderer)
            }
            localRenderer = null

            remoteRenderer?.let { renderer ->
                runCatching { remoteVideoTrack?.removeSink(renderer) }
                releaseRendererSafely(renderer)
            }
            remoteRenderer = null
            initializedRenderers.toList().forEach { releaseRendererSafely(it) }

            pendingRemoteCandidates.clear()

            runCatching { videoCapturer?.stopCapture() }
            runCatching { videoCapturer?.dispose() }
            videoCapturer = null

            runCatching { localVideoTrack?.setEnabled(false) }
            runCatching { localVideoTrack?.dispose() }
            localVideoTrack = null

            runCatching { localAudioTrack?.setEnabled(false) }
            runCatching { localAudioTrack?.dispose() }
            localAudioTrack = null

            runCatching { remoteVideoTrack = null }

            runCatching { peerConnection?.close() }
            runCatching { peerConnection?.dispose() }
            peerConnection = null

            runCatching { videoSource?.dispose() }
            videoSource = null

            runCatching { audioSource?.dispose() }
            audioSource = null

            runCatching { surfaceTextureHelper?.dispose() }
            surfaceTextureHelper = null

            runCatching { audioDeviceModule?.release() }
            audioDeviceModule = null

            runCatching { factory?.dispose() }
            factory = null

            runCatching { eglBase.release() }
        }
    }

    private open class SimpleSdpObserver : SdpObserver {
        override fun onCreateSuccess(desc: SessionDescription?) {}
        override fun onSetSuccess() {}
        override fun onCreateFailure(error: String?) {}
        override fun onSetFailure(error: String?) {}
    }
}
