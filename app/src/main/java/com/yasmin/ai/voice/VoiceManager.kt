package com.yasmin.ai.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.yasmin.ai.data.Prefs
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.Locale

enum class VoiceState { Idle, Listening, Thinking, Speaking }

/** Voice input (SpeechRecognizer) + female-preferred voice output (TextToSpeech). Call from main thread. */
class VoiceManager(private val context: Context, private val prefs: Prefs) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeech: String? = null
    private var recognizer: SpeechRecognizer? = null

    val state = MutableStateFlow(VoiceState.Idle)
    val level = MutableStateFlow(0f)
    val partial = MutableStateFlow("")

    var onVoiceResult: ((String) -> Unit)? = null
    var onVoiceError: ((String) -> Unit)? = null

    fun init() {
        tts = TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        state.value = VoiceState.Speaking
                    }

                    override fun onDone(utteranceId: String?) {
                        if (state.value == VoiceState.Speaking) state.value = VoiceState.Idle
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        if (state.value == VoiceState.Speaking) state.value = VoiceState.Idle
                    }
                })
                pendingSpeech?.let { speak(it) }
                pendingSpeech = null
            } else {
                onVoiceError?.invoke("Voice engine start nahi hua. Phone me Text-to-speech engine check karo.")
            }
        }
    }

    // ---------- Output ----------

    fun availableVoices(): List<Voice> = try {
        tts?.voices
            ?.filter { it.locale.language == "en" || it.locale.language == "hi" }
            ?.sortedWith(compareBy({ it.locale.language }, { it.name }))
            ?: emptyList()
    } catch (e: Exception) {
        emptyList()
    }

    fun speak(text: String) {
        val engine = tts
        if (engine == null || !ttsReady) {
            pendingSpeech = text
            return
        }
        val clean = speakable(text)
        if (clean.isBlank()) return
        val hindi = clean.any { it in '\u0900'..'\u097F' }
        val locale = if (hindi) Locale("hi", "IN") else Locale("en", "IN")
        engine.setLanguage(locale)
        applyVoice(engine, locale)
        engine.setPitch(prefs.pitch)
        engine.setSpeechRate(prefs.speechRate)
        engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "yasmin_utt")
    }

    private fun applyVoice(engine: TextToSpeech, locale: Locale) {
        try {
            val all = engine.voices ?: return
            val chosen = all.firstOrNull { it.name == prefs.voiceName && it.locale.language == locale.language }
            val auto = all
                .filter { it.locale.language == locale.language }
                .sortedWith(
                    compareBy<Voice>(
                        { if (it.name.contains("female", true)) 0 else 1 },
                        { if (it.locale.country == "IN") 0 else 1 },
                        { if (it.isNetworkConnectionRequired) 1 else 0 }
                    )
                )
                .firstOrNull()
            (chosen ?: auto)?.let { engine.setVoice(it) }
        } catch (_: Exception) {
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        if (state.value == VoiceState.Speaking) state.value = VoiceState.Idle
    }

    private fun speakable(t: String): String = t
        .replace(Regex("```[\\s\\S]*?```"), " ")
        .replace(Regex("`[^`]*`"), " ")
        .replace(Regex("https?://\\S+"), " ")
        .replace(Regex("[\\uD83C-\\uDBFF][\\uDC00-\\uDFFF]"), " ")
        .replace(Regex("[\\u2600-\\u27BF]"), " ")
        .replace(Regex("[*#_>~|]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()
        .take(3900)

    // ---------- Input ----------

    fun startListening() {
        stopSpeaking()
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onVoiceError?.invoke("Is phone me speech recognition available nahi hai (Google app / Speech Services install karo).")
            return
        }
        recognizer?.destroy()
        val r = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = r
        r.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                partial.value = ""
                state.value = VoiceState.Listening
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {
                level.value = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                level.value = 0f
            }

            override fun onError(error: Int) {
                state.value = VoiceState.Idle
                level.value = 0f
                partial.value = ""
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Mujhe kuch sunai nahi diya, dobara bolo."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission chahiye."
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Speech recognition ke liye internet check karo."
                    SpeechRecognizer.ERROR_CLIENT -> null
                    else -> "Voice input me problem aayi (code $error)."
                }
                if (msg != null) onVoiceError?.invoke(msg)
            }

            override fun onResults(results: Bundle?) {
                state.value = VoiceState.Idle
                level.value = 0f
                partial.value = ""
                val text = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                if (text.isNotBlank()) onVoiceResult?.invoke(text)
            }

            override fun onPartialResults(partialResults: Bundle?) {
                partial.value = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, prefs.language)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        r.startListening(intent)
    }

    fun stopListening() {
        try {
            recognizer?.stopListening()
        } catch (_: Exception) {
        }
        if (state.value == VoiceState.Listening) state.value = VoiceState.Idle
        level.value = 0f
    }

    fun shutdown() {
        try {
            recognizer?.destroy()
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
    }
}
