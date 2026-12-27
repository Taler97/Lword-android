package com.retain.word.core.state

import com.retain.word.core.model.GrammarAnchor
import com.retain.word.core.model.GrammarBranch
import com.retain.word.core.model.GrammarTone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UiStateTest {
    private val today = TodayNotStartedUiState(
        dateLabel = "12 月 25 日",
        weekdayLabel = "星期五",
        planWordCount = 20,
        completedWordCount = 0,
        killListCount = 12,
        streak = Streak(days = 7, longestDays = 12, studiedToday = false, lastSevenDays = List(7) { true }),
        readingBook = ReadingBook("四级核心词汇", 126, 800, 16, "01"),
    )

    private val article = RecommendedArticle(
        title = "Socrates and his House",
        author = "James Baldwin",
        licence = "公共领域",
        difficulty = ReadDifficulty.Easy,
        wordCount = 131,
        newWordCount = 8,
        minutes = 2,
        newWordRateFraction = 0.061f,
        newWordRateLabel = "6.1%",
    )

    private val read = ReadDiscoveryUiState(
        totalArticles = 55,
        totalPages = 6,
        recommended = article,
        articles = emptyList(),
    )

    @Test
    fun `today starts at zero and guards invalid denominators`() {
        assertEquals(0f, today.progressFraction, 0f)
        assertEquals(0f, today.copy(planWordCount = 0, completedWordCount = 3).progressFraction, 0f)
        assertEquals(1f, today.copy(completedWordCount = 99).progressFraction, 0f)
    }

    @Test
    fun `read discovery initial state is recommended all page one`() {
        assertEquals(ReadSort.Recommended, read.sort)
        assertEquals(ReadDifficulty.All, read.difficulty)
        assertEquals(1, read.page)
        assertFalse(read.canGoPrevious)
        assertTrue(read.canGoNext)
    }

    @Test
    fun `read discovery pager boundaries`() {
        val last = read.copy(page = 6)
        assertTrue(last.canGoPrevious)
        assertFalse(last.canGoNext)
        assertFalse(read.copy(page = 2, totalPages = 1).canGoNext)
    }

    @Test
    fun `read difficulty labels follow the reviewed order`() {
        assertEquals(
            listOf("全部", "轻松", "适中", "有挑战", "难"),
            ReadDifficulty.entries.map { it.label },
        )
        assertEquals(listOf("推荐", "最新"), ReadSort.entries.map { it.label })
    }

    @Test
    fun `grammar sheet resolves branches through their anchor`() {
        val branch = GrammarBranch(
            id = "b1",
            anchorId = "a1",
            tone = GrammarTone.Relative1,
            tag = "定语从句 1",
            gloss = "昨天买的那一本",
            clauseLead = "that I ",
            verb = "bought",
            clauseTail = " yesterday",
        )
        val state = GrammarSheetUiState(
            eyebrow = "",
            title = "",
            pieces = emptyList(),
            legend = emptyList(),
            paneTitle = "",
            paneMeta = "",
            paneLead = "",
            anchors = listOf(GrammarAnchor("a1", "主语", "The book", "挂回这里 · 1 条", listOf("b1"))),
            branches = listOf(branch),
            translation = "",
        )
        assertEquals(listOf(branch), state.branchesOf("a1"))
        assertTrue(state.branchesOf("missing").isEmpty())
        assertEquals("that I bought yesterday", branch.clauseText)
    }
}
