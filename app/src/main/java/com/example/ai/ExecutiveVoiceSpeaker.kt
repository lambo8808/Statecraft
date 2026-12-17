package com.example.ai

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

/**
 * On-device Executive Intercom speaker powered by Android TextToSpeech (zero permissions).
 * Speaks Gemini's in-character Chief of Staff briefings aloud and exposes live speaking state
 * for the 3D brass desk intercom VU meter animation.
 */
class ExecutiveVoiceSpeaker(context: Context) {
    private val appContext = context.applicationContext

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _voiceEnabled = MutableStateFlow(true)
    val voiceEnabled: StateFlow<Boolean> = _voiceEnabled.asStateFlow()

    private var tts: TextToSpeech? = null
    private var isInitializing = false
    private var isReady = false
    private var pendingSpeech: String? = null

    private fun ensureInitialized() {
        if (isReady || isInitializing) return
        isInitializing = true
        try {
            tts = TextToSpeech(appContext) { status ->
                isInitializing = false
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = Locale.US
                    tts?.setSpeechRate(1.03f)
                    tts?.setPitch(0.95f)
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
                        }
                    })
                    isReady = true
                    val queued = pendingSpeech
                    pendingSpeech = null
                    if (!queued.isNullOrBlank() && _voiceEnabled.value) {
                        speakNow(queued)
                    }
                } else {
                    Log.w(TAG, "TextToSpeech init failed with status $status")
                }
            }
        } catch (e: Exception) {
            isInitializing = false
            Log.w(TAG, "TextToSpeech construction failed", e)
        }
    }

    fun setVoiceEnabled(enabled: Boolean) {
        _voiceEnabled.value = enabled
        if (!enabled) {
            stop()
        }
    }

    fun speak(text: String) {
        if (!_voiceEnabled.value) return
        val cleaned = text
            .replace("*", "")
            .replace("#", "")
            .replace("_", " ")
            .trim()
        if (cleaned.isEmpty()) return

        if (isReady) {
            speakNow(cleaned)
        } else {
            pendingSpeech = cleaned
            ensureInitialized()
        }
    }

    private fun speakNow(text: String) {
        try {
            val id = "brief_${UUID.randomUUID()}"
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to speak intercom briefing", e)
            _isSpeaking.value = false
        }
    }

    fun stop() {
        pendingSpeech = null
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _isSpeaking.value = false
    }

    fun shutdown() {
        stop()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        isInitializing = false
        isReady = false
    }

    private companion object {
        const val TAG = "ExecutiveVoice"
    }
}
