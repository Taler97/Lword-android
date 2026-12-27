package com.retain.word.core.state

import com.retain.word.core.model.WordDetail

enum class EntryTab(val label: String) {
    Examples("例句"),
    Forms("词形"),
    Root("词根"),
    Relations("近反义词"),
}

data class WordDetailUiState(
    val word: WordDetail,
    val selectedTab: EntryTab = EntryTab.Examples,
)
