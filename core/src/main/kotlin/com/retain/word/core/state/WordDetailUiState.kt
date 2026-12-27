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
    private val preferredTab: EntryTab = EntryTab.Examples,
) {
    val availableTabs = buildList {
        if (word.examples.isNotEmpty()) add(EntryTab.Examples)
        if (word.forms.isNotEmpty()) add(EntryTab.Forms)
        if (word.root != null) add(EntryTab.Root)
        if (word.relations.any { it.items.isNotEmpty() }) add(EntryTab.Relations)
    }
    val selectedTab = preferredTab.takeIf { it in availableTabs } ?: availableTabs.firstOrNull()

    fun select(tab: EntryTab): WordDetailUiState =
        if (tab in availableTabs) copy(preferredTab = tab) else this
}
