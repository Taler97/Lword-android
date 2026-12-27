package com.retain.word.platform

import android.content.Context
import android.speech.tts.TextToSpeech
import com.retain.word.core.port.WordSpeaker
import java.util.Locale

/**
 * Android adapter for the core pronunciation port. The UI does not report an outcome: the
 * reviewed layouts do not define a success or failure presentation.
 */
class TextToSpeechSpeaker(context: Context) : WordSpeaker {
    private var engine: TextToSpeech? = null
    private var ready = false

    init {
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val localeResult = engine?.setLanguage(Locale.US)
                ready = localeResult != TextToSpeech.LANG_MISSING_DATA &&
                    localeResult != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
    }

    override fun speak(word: String): Boolean {
        if (!ready) return false
        return engine?.speak(word, TextToSpeech.QUEUE_FLUSH, null, "retain-word") == TextToSpeech.SUCCESS
    }

    fun shutdown() {
        ready = false
        engine?.shutdown()
        engine = null
    }
}
