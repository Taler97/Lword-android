package com.retain.word.core.usecase

import com.retain.word.core.action.WordDetailAction
import com.retain.word.core.model.RelatedWord
import com.retain.word.core.model.RelationGroup
import com.retain.word.core.model.WordDetail
import com.retain.word.core.model.WordExample
import com.retain.word.core.model.WordForm
import com.retain.word.core.model.WordMeaning
import com.retain.word.core.model.WordRoot
import com.retain.word.core.state.EntryTab
import com.retain.word.core.state.WordDetailUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class WordDetailReducerTest {
    private val word = WordDetail(
        lemma = "consider",
        pronunciations = emptyList(),
        frequencyStars = 4,
        frequencyScale = 5,
        facts = listOf("CET-4"),
        meanings = listOf(WordMeaning("v.", "考虑", "to think about")),
        examples = listOf(WordExample("We are ", "considering", " it.", "我们正在考虑。")),
        forms = listOf(WordForm("considers", "第三人称单数")),
        root = WordRoot("sider-", "星", "origin"),
        relations = listOf(RelationGroup("近义", listOf(RelatedWord("ponder", "思考")))),
    )

    @Test
    fun `starts on examples`() {
        val state = WordDetailUiState(word = word)
        assertEquals(EntryTab.Examples, state.selectedTab)
    }

    @Test
    fun `select tab changes only the selected tab`() {
        val state = WordDetailUiState(word = word)
        for (tab in EntryTab.entries) {
            val next = WordDetailReducer.reduce(state, WordDetailAction.SelectTab(tab))
            assertEquals(tab, next.selectedTab)
            assertSame(word, next.word)
        }
    }

    @Test
    fun `missing supplements cannot be selected`() {
        val state = WordDetailUiState(word.copy(examples = emptyList(), root = null))
        assertEquals(listOf(EntryTab.Forms, EntryTab.Relations), state.availableTabs)
        assertEquals(EntryTab.Forms, state.selectedTab)
        assertSame(state, WordDetailReducer.reduce(state, WordDetailAction.SelectTab(EntryTab.Root)))
    }

    @Test
    fun `no empty tab strip or stale selection after a word change`() {
        val selected = WordDetailUiState(word).select(EntryTab.Root)
        val sparse = word.copy(
            examples = emptyList(),
            forms = emptyList(),
            root = null,
            relations = listOf(RelationGroup("近义", emptyList())),
        )
        assertEquals(emptyList<EntryTab>(), selected.copy(word = sparse).availableTabs)
        assertEquals(null, selected.copy(word = sparse).selectedTab)
        assertEquals(EntryTab.Examples, selected.copy(word = word.copy(root = null)).selectedTab)
    }

    @Test
    fun `tab labels match the reviewed copy`() {
        assertEquals(listOf("例句", "词形", "词根", "近反义词"), EntryTab.entries.map { it.label })
    }
}
