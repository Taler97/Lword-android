package com.retain.word.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.retain.word.core.action.WordDetailAction
import com.retain.word.core.state.EntryTab
import com.retain.word.core.usecase.WordDetailReducer
import com.retain.word.fixtures.SampleFixtures
import com.retain.word.ui.word.WordDetailScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WordDetailScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun reviewedState_showsAllEntryFactsAndTabsSwitchOneGroupAtATime() {
        val word = SampleFixtures.wordDetail.word
        var state by mutableStateOf(SampleFixtures.wordDetail)
        var nextCalls = 0
        var speakCalls = 0
        var backCalls = 0

        compose.setContent {
            BaselineFrame {
                WordDetailScreen(
                    state = state,
                    onBack = { backCalls++ },
                    onSelectTab = { tab ->
                        state = WordDetailReducer.reduce(state, WordDetailAction.SelectTab(tab))
                    },
                    onSpeak = { speakCalls++ },
                    onNext = { nextCalls++ },
                )
            }
        }

        compose.onNodeWithTag("word-lemma").assertIsDisplayed()
        compose.onNodeWithTag("word-back").assertHasClickAction().performClick()
        assertEquals(1, backCalls)
        compose.onNodeWithTag("word-speak").assertIsDisplayed().performClick()
        assertEquals(1, speakCalls)
        compose.onNodeWithText(word.pronunciations[0].ipa, substring = true).assertExists()
        compose.onNodeWithText(word.pronunciations[1].ipa, substring = true).assertExists()
        word.facts.forEach { fact -> compose.onNodeWithText(fact).assertExists() }
        word.meanings.forEach { meaning ->
            compose.onNodeWithText(meaning.chinese).assertExists()
            compose.onNodeWithText(meaning.english).assertExists()
        }
        compose.onNodeWithText("释义").assertDoesNotExist()
        compose.onNodeWithText("个义项", substring = true).assertDoesNotExist()
        compose.onNodeWithText(word.examples[0].english).assertExists()
        compose.onNodeWithText(word.examples[1].english).assertExists()

        compose.onNodeWithTag("word-tab-examples").assertIsSelected()
        compose.onNodeWithTag("word-tab-forms").assertIsNotSelected()
        compose.onNodeWithTag("word-tab-forms").performScrollTo().assertIsDisplayed().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("word-tab-forms").assertIsSelected()
        compose.onNodeWithTag("word-tab-examples").assertIsNotSelected()
        compose.onNodeWithText(word.forms[0].word).assertExists()
        compose.onNodeWithText(word.examples[0].english).assertDoesNotExist()

        compose.onNodeWithTag("word-tab-root").performScrollTo().assertIsDisplayed().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("word-tab-root").assertIsSelected()
        compose.onNodeWithText(requireNotNull(word.root).chip).assertExists()
        compose.onNodeWithText(word.forms[0].word).assertDoesNotExist()

        compose.onNodeWithTag("word-tab-relations").performScrollTo().assertIsDisplayed().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("word-tab-relations").assertIsSelected()
        compose.onNodeWithText(word.relations[0].items[0].word).assertExists()
        compose.onNodeWithText(requireNotNull(word.root).chip).assertDoesNotExist()

        compose.onNodeWithTag("word-next").assertIsDisplayed().assertHasClickAction().performClick()
        assertEquals(1, nextCalls)
    }

    @Test fun missingData_keepsMeaningsAndShowsFirstAvailableTab() {
        val state = SampleFixtures.wordDetail
        val entry = state.word.copy(
            root = null,
            frequencyStars = null,
            examples = emptyList(),
            relations = emptyList(),
        )
        compose.setContent {
            BaselineFrame {
                WordDetailScreen(
                    state = state.copy(word = entry),
                    onBack = {},
                    onSelectTab = {},
                    onSpeak = {},
                    onNext = null,
                )
            }
        }
        compose.onNodeWithText(entry.meanings.first().chinese).assertExists()
        compose.onNodeWithTag("word-tab-root").assertDoesNotExist()
        compose.onNodeWithTag("word-tab-examples").assertDoesNotExist()
        compose.onNodeWithTag("word-tab-relations").assertDoesNotExist()
        compose.onNodeWithTag("word-tab-forms").assertIsSelected()
        compose.onNodeWithText(entry.forms.first().word).assertExists()
    }

    @Test fun standaloneReuse_hasNoContextNextDock() {
        compose.setContent {
            BaselineFrame {
                WordDetailScreen(
                    state = SampleFixtures.wordDetail,
                    onBack = {},
                    onSelectTab = {},
                    onSpeak = {},
                    onNext = null,
                )
            }
        }
        compose.onNodeWithTag("word-lemma").assertIsDisplayed()
        compose.onNodeWithTag("word-next").assertDoesNotExist()
    }

    @Test fun shortNarrowScreen_keepsBackAndNextVisible_andReachesLastTabByScroll() {
        compose.setContent {
            BaselineFrame(widthDp = 320, heightDp = 568) {
                WordDetailScreen(
                    state = SampleFixtures.wordDetail,
                    onBack = {},
                    onSelectTab = {},
                    onSpeak = {},
                    onNext = {},
                )
            }
        }
        compose.onNodeWithTag("word-back").assertIsDisplayed()
        compose.onNodeWithTag("word-next").assertIsDisplayed()
        compose.onNodeWithTag("word-tab-relations").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("word-next").assertIsDisplayed()
    }
}
