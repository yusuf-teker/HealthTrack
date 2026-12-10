package com.yusufteker.healthtrack.core.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import io.github.aakira.napier.Napier
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import platform.AVFAudio.AVAudioEngine
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryOptionAllowBluetooth
import platform.AVFAudio.AVAudioSessionCategoryOptionDefaultToSpeaker
import platform.AVFAudio.AVAudioSessionCategoryOptionDuckOthers
import platform.AVFAudio.AVAudioSessionCategoryPlayAndRecord
import platform.AVFAudio.AVAudioSessionCategoryRecord
import platform.AVFAudio.AVAudioSessionModeDefault
import platform.AVFAudio.AVAudioSessionModeMeasurement
import platform.AVFAudio.AVAudioSessionRecordPermissionDenied
import platform.AVFAudio.AVAudioSessionRecordPermissionGranted
import platform.AVFAudio.AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation
import platform.AVFAudio.setActive
import platform.Foundation.NSError
import platform.Foundation.NSLocale
import platform.Foundation.NSTimer
import platform.Foundation.NSURL
import platform.Foundation.currentLocale
import platform.Foundation.localeIdentifier
import platform.Speech.SFSpeechAudioBufferRecognitionRequest
import platform.Speech.SFSpeechRecognitionTask
import platform.Speech.SFSpeechRecognitionTaskHintDictation
import platform.Speech.SFSpeechRecognizer
import platform.Speech.SFSpeechRecognizerAuthorizationStatus
import platform.UIKit.UIAlertAction
import platform.UIKit.UIAlertActionStyleCancel
import platform.UIKit.UIAlertActionStyleDefault
import platform.UIKit.UIAlertController
import platform.UIKit.UIAlertControllerStyleAlert
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private class IosSpeechToTextLauncher : SpeechToTextLauncher {
    private var audioEngine: AVAudioEngine? = null
    private var recognitionRequest: SFSpeechAudioBufferRecognitionRequest? = null
    private var recognitionTask: SFSpeechRecognitionTask? = null
    private var silenceTimer: NSTimer? = null
    private var activeSessionId: Long = 0L
    private var isStarting = false
    private var latestTranscript = ""
    private var pendingCallback: ((String) -> Unit)? = null

    private var _isListening by mutableStateOf(false)
    override val isListening: Boolean
        get() = _isListening

    private var _partialTranscript by mutableStateOf("")
    override val partialTranscript: String
        get() = _partialTranscript

    override val isAvailable: Boolean
        get() = resolveRecognizer() != null

    private fun createRecognizerForLocale(locale: NSLocale): SFSpeechRecognizer? {
        return try {
            SFSpeechRecognizer(locale = locale)
        } catch (_: Throwable) {
            null
        }
    }

    private fun resolveRecognizer(): SFSpeechRecognizer? {
        val appLocaleTag = LocalizationManager.currentLanguage.bcp47Tag
        val appRecognizer = createRecognizerForLocale(NSLocale(localeIdentifier = appLocaleTag))
        if (appRecognizer != null && appRecognizer.isAvailable()) {
            return appRecognizer
        }
        val systemRecognizer = createRecognizerForLocale(NSLocale.currentLocale)
        if (systemRecognizer != null && systemRecognizer.isAvailable()) {
            return systemRecognizer
        }
        val defaultRecognizer = try {
            SFSpeechRecognizer()
        } catch (_: Throwable) {
            null
        }
        if (defaultRecognizer != null && defaultRecognizer.isAvailable()) {
            return defaultRecognizer
        }
        return appRecognizer ?: systemRecognizer ?: defaultRecognizer
    }

    override fun launch(prompt: String, onResult: (String) -> Unit) {
        if (_isListening) {
            stopAndDeliver()
            return
        }
        if (isStarting) return

        val currentRecognizer = resolveRecognizer()
        if (currentRecognizer == null) {
            showInfoAlert(
                title = trEn("Konuşma Tanıma Kullanılamıyor", "Speech Recognition Unavailable"),
                message = trEn(
                    "Bu cihazda konuşma tanıma desteği bulunamadı.",
                    "Speech recognition is not supported on this device."
                )
            )
            return
        }

        isStarting = true
        when (SFSpeechRecognizer.authorizationStatus()) {
            SFSpeechRecognizerAuthorizationStatus.SFSpeechRecognizerAuthorizationStatusAuthorized -> {
                requestMicrophonePermissionAndStart(currentRecognizer, onResult)
            }
            SFSpeechRecognizerAuthorizationStatus.SFSpeechRecognizerAuthorizationStatusNotDetermined -> {
                SFSpeechRecognizer.requestAuthorization { authStatus ->
                    dispatch_async(dispatch_get_main_queue()) {
                        if (authStatus == SFSpeechRecognizerAuthorizationStatus.SFSpeechRecognizerAuthorizationStatusAuthorized) {
                            requestMicrophonePermissionAndStart(currentRecognizer, onResult)
                        } else {
                            isStarting = false
                            showPermissionDeniedAlert(
                                title = trEn("Konuşma Tanıma İzni Gerekli", "Speech Recognition Permission Required"),
                                message = trEn(
                                    "Sesli kayıt özelliğini kullanmak için Ayarlar'dan Konuşma Tanıma iznini etkinleştirin.",
                                    "Please enable Speech Recognition access in Settings to use voice input."
                                )
                            )
                        }
                    }
                }
            }
            else -> {
                isStarting = false
                showPermissionDeniedAlert(
                    title = trEn("Konuşma Tanıma İzni Gerekli", "Speech Recognition Permission Required"),
                    message = trEn(
                        "Sesli kayıt özelliğini kullanmak için Ayarlar'dan Konuşma Tanıma iznini etkinleştirin.",
                        "Please enable Speech Recognition access in Settings to use voice input."
                    )
                )
            }
        }
    }

    override fun stop() {
        if (_isListening) {
            stopAndDeliver()
        } else {
            cleanupSession()
        }
    }

    private fun requestMicrophonePermissionAndStart(
        speechRecognizer: SFSpeechRecognizer,
        onResult: (String) -> Unit
    ) {
        val session = AVAudioSession.sharedInstance()
        when (session.recordPermission) {
            AVAudioSessionRecordPermissionGranted -> {
                startRecording(speechRecognizer, onResult)
            }
            AVAudioSessionRecordPermissionDenied -> {
                isStarting = false
                showPermissionDeniedAlert(
                    title = trEn("Mikrofon İzni Gerekli", "Microphone Permission Required"),
                    message = trEn(
                        "Sesli olarak yemek veya antrenman eklemek için Ayarlar'dan mikrofon iznini etkinleştirin.",
                        "Please enable Microphone access in Settings to log meals or workouts by voice."
                    )
                )
            }
            else -> {
                session.requestRecordPermission { granted ->
                    dispatch_async(dispatch_get_main_queue()) {
                        if (granted) {
                            startRecording(speechRecognizer, onResult)
                        } else {
                            isStarting = false
                            showPermissionDeniedAlert(
                                title = trEn("Mikrofon İzni Gerekli", "Microphone Permission Required"),
                                message = trEn(
                                    "Sesli olarak yemek veya antrenman eklemek için Ayarlar'dan mikrofon iznini etkinleştirin.",
                                    "Please enable Microphone access in Settings to log meals or workouts by voice."
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    private fun startRecording(
        speechRecognizer: SFSpeechRecognizer,
        onResult: (String) -> Unit
    ) {
        cleanupSession()
        isStarting = false

        if (!speechRecognizer.isAvailable()) {
            Napier.w("SpeechToText iOS: SFSpeechRecognizer is not currently available (locale=${speechRecognizer.locale.localeIdentifier})")
            showInfoAlert(
                title = trEn("Konuşma Tanıma Hazır Değil", "Speech Recognition Unavailable"),
                message = trEn(
                    "Konuşma tanıma şu anda kullanılamıyor. İnternet bağlantınızı ve iOS Ayarlar > Genel > Klavye > Dikteyi Etkinleştir ayarını kontrol edin.",
                    "Speech recognition is currently unavailable. Please check your internet connection and iOS Settings > General > Keyboard > Enable Dictation."
                )
            )
            return
        }

        val sessionId = activeSessionId
        latestTranscript = ""
        _partialTranscript = ""
        pendingCallback = onResult

        val session = AVAudioSession.sharedInstance()
        val categoryConfigured = memScoped {
            val errPtr = alloc<ObjCObjectVar<NSError?>>()
            // AVAudioSessionCategoryOptionDuckOthers is only valid with PlayAndRecord / Playback / MultiRoute
            // (never with AVAudioSessionCategoryRecord, where it fails with paramErr -50).
            val okPlayAndRecord = session.setCategory(
                category = AVAudioSessionCategoryPlayAndRecord,
                mode = AVAudioSessionModeMeasurement,
                options = AVAudioSessionCategoryOptionDuckOthers or
                    AVAudioSessionCategoryOptionDefaultToSpeaker or
                    AVAudioSessionCategoryOptionAllowBluetooth,
                error = errPtr.ptr
            )
            if (okPlayAndRecord) {
                true
            } else {
                Napier.w("SpeechToText iOS: PlayAndRecord setCategory failed: ${errPtr.value?.localizedDescription}")
                errPtr.value = null
                val okRecord = session.setCategory(
                    category = AVAudioSessionCategoryRecord,
                    mode = AVAudioSessionModeDefault,
                    options = 0uL,
                    error = errPtr.ptr
                )
                if (!okRecord) {
                    Napier.e("SpeechToText iOS: Record setCategory failed: ${errPtr.value?.localizedDescription}")
                }
                okRecord
            }
        }
        if (!categoryConfigured) {
            cleanupSession()
            showInfoAlert(
                title = trEn("Mikrofon Başlatılamadı", "Microphone Error"),
                message = trEn(
                    "Ses oturumu başlatılamadı. Lütfen tekrar deneyin.",
                    "Could not configure the audio session. Please try again."
                )
            )
            return
        }

        val activated = memScoped {
            val errPtr = alloc<ObjCObjectVar<NSError?>>()
            val ok = session.setActive(true, error = errPtr.ptr)
            if (!ok) {
                Napier.e("SpeechToText iOS: AVAudioSession setActive(true) failed: ${errPtr.value?.localizedDescription}")
            }
            ok
        }
        if (!activated) {
            cleanupSession()
            showInfoAlert(
                title = trEn("Mikrofon Başlatılamadı", "Microphone Error"),
                message = trEn(
                    "Mikrofon şu anda başka bir uygulama tarafından kullanılıyor olabilir.",
                    "The microphone could not be activated. Another app may be using it."
                )
            )
            return
        }

        val request = SFSpeechAudioBufferRecognitionRequest().apply {
            shouldReportPartialResults = true
            taskHint = SFSpeechRecognitionTaskHintDictation
        }

        val engine = AVAudioEngine()
        val inputNode = engine.inputNode
        inputNode.removeTapOnBus(0u)
        val recordingFormat = inputNode.outputFormatForBus(0u)
        if (recordingFormat.sampleRate <= 0.0 || recordingFormat.channelCount == 0u) {
            Napier.e(
                "SpeechToText iOS: Invalid audio input format (sampleRate=${recordingFormat.sampleRate}, channels=${recordingFormat.channelCount})"
            )
            cleanupSession()
            showInfoAlert(
                title = trEn("Mikrofon Kullanılamıyor", "Microphone Unavailable"),
                message = trEn(
                    "Geçerli bir mikrofon girişi bulunamadı. Lütfen cihazınızın mikrofonunu kontrol edip tekrar deneyin.",
                    "No valid microphone input was found. Please check your device microphone and try again."
                )
            )
            return
        }

        audioEngine = engine
        recognitionRequest = request
        _isListening = true

        recognitionTask = speechRecognizer.recognitionTaskWithRequest(request) { result, error ->
            dispatch_async(dispatch_get_main_queue()) {
                if (sessionId != activeSessionId || !_isListening) {
                    return@dispatch_async
                }
                if (result != null) {
                    val text = result.bestTranscription.formattedString.trim()
                    if (text.isNotEmpty()) {
                        latestTranscript = text
                        _partialTranscript = text
                        resetSilenceTimer(sessionId = sessionId, timeoutSeconds = 2.2)
                    }
                    if (result.isFinal()) {
                        stopAndDeliver()
                        return@dispatch_async
                    }
                }
                if (error != null) {
                    Napier.w("SpeechToText iOS: recognitionTask error (${error.code}): ${error.localizedDescription}")
                    if (latestTranscript.isNotBlank()) {
                        stopAndDeliver()
                    } else {
                        cleanupSession()
                    }
                }
            }
        }

        inputNode.installTapOnBus(
            bus = 0u,
            bufferSize = 1024u,
            format = recordingFormat
        ) { buffer, _ ->
            if (buffer != null) {
                request.appendAudioPCMBuffer(buffer)
            }
        }

        engine.prepare()
        val started = memScoped {
            val errPtr = alloc<ObjCObjectVar<NSError?>>()
            val ok = try {
                engine.startAndReturnError(errPtr.ptr)
            } catch (t: Throwable) {
                Napier.e("SpeechToText iOS: AVAudioEngine start threw", t)
                false
            }
            if (!ok) {
                Napier.e("SpeechToText iOS: AVAudioEngine start failed: ${errPtr.value?.localizedDescription}")
            }
            ok
        }
        if (!started) {
            cleanupSession()
            showInfoAlert(
                title = trEn("Mikrofon Başlatılamadı", "Microphone Error"),
                message = trEn(
                    "Ses kaydı başlatılamadı. Lütfen tekrar deneyin.",
                    "Could not start audio recording. Please try again."
                )
            )
            return
        }

        Napier.d("SpeechToText iOS: Listening started (locale=${speechRecognizer.locale.localeIdentifier}, sampleRate=${recordingFormat.sampleRate})")
        // Auto-stop after 10 seconds if no speech starts, or 2.2s after last partial speech update
        resetSilenceTimer(sessionId = sessionId, timeoutSeconds = 10.0)
    }

    private fun resetSilenceTimer(sessionId: Long, timeoutSeconds: Double) {
        silenceTimer?.invalidate()
        silenceTimer = NSTimer.scheduledTimerWithTimeInterval(
            interval = timeoutSeconds,
            repeats = false
        ) { _ ->
            if (sessionId == activeSessionId && _isListening) {
                stopAndDeliver()
            }
        }
    }

    private fun stopAndDeliver() {
        val text = latestTranscript.trim()
        val callback = pendingCallback
        cleanupSession()
        if (text.isNotEmpty()) {
            callback?.invoke(text)
        }
    }

    fun cleanupSession() {
        activeSessionId++
        isStarting = false
        _isListening = false
        _partialTranscript = ""
        latestTranscript = ""
        silenceTimer?.invalidate()
        silenceTimer = null
        audioEngine?.let { engine ->
            if (engine.isRunning()) {
                engine.stop()
            }
            engine.inputNode.removeTapOnBus(0u)
        }
        recognitionRequest?.endAudio()
        recognitionTask?.cancel()
        audioEngine = null
        recognitionRequest = null
        recognitionTask = null
        pendingCallback = null
        try {
            AVAudioSession.sharedInstance().setActive(
                active = false,
                withOptions = AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation,
                error = null
            )
        } catch (_: Throwable) {
        }
    }

    private fun getTopmostViewController(): UIViewController? {
        val keyWindow = UIApplication.sharedApplication.windows.firstOrNull { (it as? UIWindow)?.isKeyWindow() == true } as? UIWindow
            ?: UIApplication.sharedApplication.keyWindow
        var topVc = keyWindow?.rootViewController
        while (topVc?.presentedViewController != null && !topVc.presentedViewController!!.isBeingDismissed()) {
            topVc = topVc.presentedViewController
        }
        return topVc
    }

    private fun showPermissionDeniedAlert(title: String, message: String) {
        val topVc = getTopmostViewController() ?: return
        val alert = UIAlertController.alertControllerWithTitle(
            title = title,
            message = message,
            preferredStyle = UIAlertControllerStyleAlert
        )
        alert.addAction(
            UIAlertAction.actionWithTitle(
                title = trEn("Vazgeç", "Cancel"),
                style = UIAlertActionStyleCancel,
                handler = null
            )
        )
        alert.addAction(
            UIAlertAction.actionWithTitle(
                title = trEn("Ayarlar'ı Aç", "Open Settings"),
                style = UIAlertActionStyleDefault,
                handler = {
                    val settingsUrl = NSURL.URLWithString(UIApplicationOpenSettingsURLString)
                    if (settingsUrl != null && UIApplication.sharedApplication.canOpenURL(settingsUrl)) {
                        UIApplication.sharedApplication.openURL(settingsUrl, emptyMap<Any?, Any>(), null)
                    }
                }
            )
        )
        topVc.presentViewController(alert, animated = true, completion = null)
    }

    private fun showInfoAlert(title: String, message: String) {
        val topVc = getTopmostViewController() ?: return
        val alert = UIAlertController.alertControllerWithTitle(
            title = title,
            message = message,
            preferredStyle = UIAlertControllerStyleAlert
        )
        alert.addAction(
            UIAlertAction.actionWithTitle(
                title = trEn("Tamam", "OK"),
                style = UIAlertActionStyleDefault,
                handler = null
            )
        )
        topVc.presentViewController(alert, animated = true, completion = null)
    }
}

@Composable
actual fun rememberSpeechToTextLauncher(): SpeechToTextLauncher {
    val launcher = remember { IosSpeechToTextLauncher() }
    DisposableEffect(launcher) {
        onDispose {
            launcher.cleanupSession()
        }
    }
    return launcher
}
