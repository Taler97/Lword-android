package com.retain.word.core.port

import com.retain.word.core.state.ReadDiscoveryUiState
import com.retain.word.core.state.ReaderScreenUiState
import com.retain.word.core.state.TodayNotStartedUiState
import com.retain.word.core.state.WordDetailUiState

/** Local source of the reviewed sample states. The app provides the fixture-backed implementation. */
interface StudyRepository {
    fun loadToday(): TodayNotStartedUiState
    fun loadWordDetail(): WordDetailUiState
    fun loadReadDiscovery(): ReadDiscoveryUiState
    fun loadReader(): ReaderScreenUiState
}
