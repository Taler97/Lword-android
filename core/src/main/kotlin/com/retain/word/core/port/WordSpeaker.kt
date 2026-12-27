package com.retain.word.core.port

/** Platform pronunciation boundary. The app wires it to the system TextToSpeech engine. */
interface WordSpeaker {
    /** Returns whether the platform accepted the utterance; the UI has no reviewed success state. */
    fun speak(word: String): Boolean
}
