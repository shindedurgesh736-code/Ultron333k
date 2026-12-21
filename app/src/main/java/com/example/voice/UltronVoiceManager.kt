package com.example.voice

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.ai.LanguageDetector
import com.example.security.UltronKeyStoreManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class UltronVoiceManager(
    private val context: Context,
    private val keyStoreManager: UltronKeyStoreManager
) : TextToSpeech.OnInitListener {

    companion object {
        private const val TAG = "UltronVoiceManager"
        private const val UTTERANCE_ID_PREFIX = "ultron_speech_"
    }

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            configureUltronVoiceTone()
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                    Log.w(TAG, "TTS Utterance error code: $errorCode")
                }
            })
            Log.d(TAG, "Ultron TTS Engine initialized successfully.")
        } else {
            Log.e(TAG, "TTS Initialization failed with code: $status")
        }
    }

    /**
     * Configures the iconic deep male Ultron tone
     */
    fun configureUltronVoiceTone() {
        val ttsInstance = tts ?: return
        val pitch = keyStoreManager.getTtsPitch() // default 0.78f (deep male voice)
        val speed = keyStoreManager.getTtsSpeed() // default 0.95f

        ttsInstance.setPitch(pitch)
        ttsInstance.setSpeechRate(speed)

        // Try setting a deep English or Indian locale depending on availability
        val availableLanguages = ttsInstance.availableLanguages ?: emptySet()
        val defaultLocale = if (availableLanguages.contains(Locale("en", "IN"))) {
            Locale("en", "IN")
        } else {
            Locale.US
        }
        ttsInstance.language = defaultLocale
    }

    /**
     * Speaks the provided text aloud using Ultron's deep voice.
     * Automatically filters out large code blocks so it doesn't read hundreds of syntax lines.
     */
    fun speak(text: String, overrideMute: Boolean = false) {
        if (!isInitialized || tts == null) return
        if (_isMuted.value && !overrideMute) return
        if (!keyStoreManager.isSpeechAutoPlayEnabled() && !overrideMute) return

        // Clean code blocks or markdown symbols before vocalizing
        val speakableText = cleanForSpeech(text)
        if (speakableText.isBlank()) return

        // Detect language to select appropriate locale if available
        val lang = LanguageDetector.detect(speakableText)
        if (lang == LanguageDetector.DetectedLanguage.HINDI) {
            tts?.language = Locale("hi", "IN")
        } else {
            configureUltronVoiceTone()
        }

        val params = Bundle()
        val utteranceId = "$UTTERANCE_ID_PREFIX${System.currentTimeMillis()}"
        tts?.speak(speakableText, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }

    fun stopSpeaking() {
        if (isInitialized && tts != null) {
            tts?.stop()
            _isSpeaking.value = false
        }
    }

    fun toggleMute() {
        val newMuted = !_isMuted.value
        _isMuted.value = newMuted
        if (newMuted) {
            stopSpeaking()
        }
    }

    fun setMute(muted: Boolean) {
        _isMuted.value = muted
        if (muted) stopSpeaking()
    }

    private fun cleanForSpeech(raw: String): String {
        var clean = raw
        // Remove code blocks ```code```
        clean = clean.replace(Regex("```[\\s\\S]*?```"), "Code generated and displayed on screen.")
        // Remove bold/italic markdown
        clean = clean.replace(Regex("[*#_`]"), "")
        // Remove markdown links [text](url)
        clean = clean.replace(Regex("\\[(.*?)\\]\\(.*?\\)"), "$1")
        // Truncate if excessively long for speech (e.g., > 600 chars)
        if (clean.length > 500) {
            val cut = clean.substring(0, 500)
            val lastPeriod = cut.lastIndexOf('.')
            clean = if (lastPeriod > 200) {
                cut.substring(0, lastPeriod + 1) + " Further details are displayed on screen."
            } else {
                cut + "... response continues on screen."
            }
        }
        return clean.trim()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }
}
