package com.retain.word

import android.app.Application
import com.retain.word.core.port.StudyRepository
import com.retain.word.core.port.WordSpeaker
import com.retain.word.data.SampleRepository
import com.retain.word.platform.TextToSpeechSpeaker

/** Hand-written composition root: the only place that chooses concrete adapters. */
class AppContainer(application: Application) {
    val studyRepository: StudyRepository = SampleRepository()
    val wordSpeaker: TextToSpeechSpeaker = TextToSpeechSpeaker(application)

    fun shutdown() {
        wordSpeaker.shutdown()
    }
}
