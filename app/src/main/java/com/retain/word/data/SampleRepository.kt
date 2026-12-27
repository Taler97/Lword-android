package com.retain.word.data

import com.retain.word.core.port.StudyRepository
import com.retain.word.core.state.ReadDiscoveryUiState
import com.retain.word.core.state.ReaderScreenUiState
import com.retain.word.core.state.TodayNotStartedUiState
import com.retain.word.core.state.WordDetailUiState
import com.retain.word.fixtures.SampleFixtures

/** In-memory fixture repository. No network, database, preferences, or saved state. */
class SampleRepository : StudyRepository {
    override fun loadToday(): TodayNotStartedUiState = SampleFixtures.today
    override fun loadWordDetail(): WordDetailUiState = SampleFixtures.wordDetail
    override fun loadReadDiscovery(): ReadDiscoveryUiState = SampleFixtures.readDiscovery
    override fun loadReader(): ReaderScreenUiState = SampleFixtures.reader
}
