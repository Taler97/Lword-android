package com.retain.word.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.retain.word.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppNavigationTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun pressBack() {
        rule.activityRule.scenario.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        rule.waitForIdle()
    }

    @Test fun launchStartsAtToday_andContextualNextDockReturnsToToday() {
        rule.onNodeWithTag("tab-today").assertIsSelected()
        rule.onNodeWithTag("today-start").assertIsDisplayed().performClick()
        rule.onNodeWithTag("word-lemma").assertTextEquals("consider")
        rule.onNodeWithTag("word-next").assertIsDisplayed().performClick()
        rule.onNodeWithTag("tab-today").assertIsSelected()
        rule.onNodeWithTag("today-start").assertIsDisplayed()
    }

    @Test fun bottomTabs_switchBetweenTodayReadAndNeutralPlaceholders() {
        rule.onNodeWithTag("tab-read").performClick()
        rule.onNodeWithTag("tab-read").assertIsSelected()
        rule.onNodeWithTag("read-start").assertIsDisplayed()

        rule.onNodeWithTag("tab-notebook").performClick()
        rule.onNodeWithTag("tab-notebook").assertIsSelected()
        rule.onNodeWithTag("placeholder-notebook").assertIsDisplayed()
        rule.onNodeWithText("待定稿").assertIsDisplayed()
        rule.onNodeWithTag("demo-entry-link").assertDoesNotExist()

        rule.onNodeWithTag("tab-me").performClick()
        rule.onNodeWithTag("tab-me").assertIsSelected()
        rule.onNodeWithTag("placeholder-me").assertIsDisplayed()
        rule.onNodeWithText("待定稿").assertIsDisplayed()
        rule.onNodeWithTag("demo-entry-link").assertIsDisplayed()

        rule.onNodeWithTag("tab-today").performClick()
        rule.onNodeWithTag("tab-today").assertIsSelected()
        rule.onNodeWithTag("tab-read").assertIsNotSelected()
        rule.onNodeWithTag("today-start").assertIsDisplayed()
    }

    @Test fun demoEntry_reachesAllFourReviewedStates_andHonorsStandaloneContext() {
        rule.onNodeWithTag("tab-me").performClick()
        rule.onNodeWithTag("placeholder-me").assertIsDisplayed()
        rule.onNodeWithText("待定稿").assertIsDisplayed()
        rule.onNodeWithTag("demo-entry-link").assertIsDisplayed().performClick()
        rule.onNodeWithTag("demo-entry-screen").assertIsDisplayed()

        // A3 for demo discovery, then system back returns to the line list.
        rule.onNodeWithTag("demo-read").performClick()
        rule.onNodeWithTag("tab-read").assertIsSelected()
        rule.onNodeWithTag("read-start").assertIsDisplayed()
        pressBack()
        rule.onNodeWithTag("demo-entry-screen").assertIsDisplayed()

        // A2 standalone: no context-supplied bottom next action.
        rule.onNodeWithTag("demo-word").performClick()
        rule.onNodeWithTag("word-lemma").assertIsDisplayed()
        rule.onNodeWithTag("word-next").assertDoesNotExist()
        rule.onNodeWithTag("word-back").performClick()
        rule.onNodeWithTag("demo-entry-screen").assertIsDisplayed()

        // A4 demo entry opens the reviewed sheet directly; closing it returns to the list.
        rule.onNodeWithTag("demo-reader").performClick()
        rule.onNodeWithTag("reader-screen").assertIsDisplayed()
        rule.onNodeWithTag("grammar-sheet").assertIsDisplayed()
        rule.onNodeWithTag("grammar-close").performClick()
        rule.onNodeWithTag("demo-entry-screen").assertIsDisplayed()

        // A1 demo entry and its start action still carry the next action.
        rule.onNodeWithTag("demo-today").performClick()
        rule.onNodeWithTag("tab-today").assertIsSelected()
        rule.onNodeWithTag("today-start").assertIsDisplayed()
        pressBack()
        rule.onNodeWithTag("demo-entry-screen").assertIsDisplayed()
        pressBack()
        rule.onNodeWithTag("placeholder-me").assertIsDisplayed()
    }
}
