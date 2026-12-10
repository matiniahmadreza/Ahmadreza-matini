package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class AudioCapabilityState(
    val ttsInitialized: Boolean = false,
    val armenianTtsAvailable: Boolean = false,
    val speechRecognitionAvailable: Boolean = false,
    val isSpeaking: Boolean = false,
    val isListening: Boolean = false,
    val recognizedText: String = "",
    val statusMessage: String? = null
)

class ArmenianAudioManager(context: Context) {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(
        AudioCapabilityState(
            speechRecognitionAvailable = SpeechRecognizer.isRecognitionAvailable(appContext)
        )
    )
    val state: StateFlow<AudioCapabilityState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val armenianLocale = Locale("hy", "AM")
                    val availability = tts?.isLanguageAvailable(armenianLocale)
                        ?: TextToSpeech.LANG_NOT_SUPPORTED
                    val supported = availability >= TextToSpeech.LANG_AVAILABLE
                    if (supported) {
                        tts?.language = armenianLocale
                    }
                    _state.value = _state.value.copy(
                        ttsInitialized = true,
                        armenianTtsAvailable = supported
                    )
                } else {
                    _state.value = _state.value.copy(
                        ttsInitialized = true,
                        armenianTtsAvailable = false
                    )
                }
            }
        } catch (_: Exception) {
            _state.value = _state.value.copy(
                ttsInitialized = true,
                armenianTtsAvailable = false
            )
        }
    }

    fun speakArmenian(text: String, slow: Boolean = false, baseRate: Float = 0.9f) {
        val current = _state.value
        if (!current.ttsInitialized) {
            _state.value = current.copy(statusMessage = "موتور تلفظ در حال آماده‌سازی است...")
            return
        }
        if (!current.armenianTtsAvailable) {
            _state.value = current.copy(
                statusMessage = "بسته صوتی زبان ارمنی (hy-AM) روی این دستگاه نصب نیست. لطفاً از راهنمای تلفظ فارسی روی کارت استفاده کنید یا صدای ارمنی را در تنظیمات TTS دستگاه نصب کنید."
            )
            return
        }
        val rate = if (slow) (baseRate * 0.65f).coerceIn(0.45f, 0.75f) else baseRate.coerceIn(0.6f, 1.3f)
        tts?.setSpeechRate(rate)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "armenian_${System.currentTimeMillis()}")
        _state.value = current.copy(statusMessage = null)
    }

    fun startArmenianSpeechRecognition(onResult: (String) -> Unit, onError: (String) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            onError("تشخیص گفتار (Speech Recognition) روی این دستگاه پشتیبانی نمی‌شود.")
            return
        }
        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _state.value = _state.value.copy(isListening = true, statusMessage = "در حال شنیدن صدای شما به ارمنی...")
                    }
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        _state.value = _state.value.copy(isListening = false)
                    }
                    override fun onError(error: Int) {
                        _state.value = _state.value.copy(isListening = false)
                        val msg = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH -> "صدایی تشخیص داده نشد؛ لطفاً واضح‌تر تکرار کنید."
                            SpeechRecognizer.ERROR_AUDIO -> "خطا در دسترسی به میکروفون."
                            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                                "برای تشخیص گفتار ارمنی به اتصال اینترنت نیاز است."
                            else -> "تشخیص گفتار ارمنی در این دستگاه انجام نشد (کد $error)."
                        }
                        _state.value = _state.value.copy(statusMessage = msg)
                        onError(msg)
                    }
                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val best = matches?.firstOrNull().orEmpty()
                        _state.value = _state.value.copy(
                            isListening = false,
                            recognizedText = best,
                            statusMessage = if (best.isBlank()) "متنی تشخیص داده نشد." else null
                        )
                        if (best.isNotBlank()) onResult(best)
                    }
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hy-AM")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hy-AM")
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            _state.value = _state.value.copy(isListening = false)
            onError(e.localizedMessage ?: "خطا در شروع ضبط صدا")
        }
    }

    fun clearStatusMessage() {
        _state.value = _state.value.copy(statusMessage = null)
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
    }
}
