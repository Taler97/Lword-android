package com.retain.word.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.retain.word.core.action.WordDetailAction
import com.retain.word.core.port.StudyRepository
import com.retain.word.core.port.WordSpeaker
import com.retain.word.core.state.ReadDiscoveryUiState
import com.retain.word.core.state.ReaderScreenUiState
import com.retain.word.core.state.TodayNotStartedUiState
import com.retain.word.core.state.WordDetailUiState
import com.retain.word.core.state.EntryTab
import com.retain.word.core.usecase.WordDetailReducer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TodayViewModel(repository: StudyRepository) : ViewModel() {
    private val _state = MutableStateFlow(repository.loadToday())
    val state: StateFlow<TodayNotStartedUiState> = _state.asStateFlow()
}

class ReadDiscoveryViewModel(repository: StudyRepository) : ViewModel() {
    private val _state = MutableStateFlow(repository.loadReadDiscovery())
    val state: StateFlow<ReadDiscoveryUiState> = _state.asStateFlow()
}

class WordDetailViewModel(repository: StudyRepository, private val wordSpeaker: WordSpeaker) : ViewModel() {
    private val _state = MutableStateFlow(repository.loadWordDetail())
    val state: StateFlow<WordDetailUiState> = _state.asStateFlow()

    fun selectTab(tab: EntryTab) {
        _state.update { WordDetailReducer.reduce(it, WordDetailAction.SelectTab(tab)) }
    }

    fun speak() {
        wordSpeaker.speak(_state.value.word.lemma)
    }
}

class ReaderViewModel(repository: StudyRepository) : ViewModel() {
    private val _state = MutableStateFlow(repository.loadReader())
    val state: StateFlow<ReaderScreenUiState> = _state.asStateFlow()
}

class RetainViewModelFactory(private val repository: StudyRepository, private val wordSpeaker: WordSpeaker) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(TodayViewModel::class.java) -> TodayViewModel(repository) as T
        modelClass.isAssignableFrom(ReadDiscoveryViewModel::class.java) -> ReadDiscoveryViewModel(repository) as T
        modelClass.isAssignableFrom(WordDetailViewModel::class.java) -> WordDetailViewModel(repository, wordSpeaker) as T
        modelClass.isAssignableFrom(ReaderViewModel::class.java) -> ReaderViewModel(repository) as T
        else -> error("Unknown ViewModel: ${modelClass.name}")
    }
}
