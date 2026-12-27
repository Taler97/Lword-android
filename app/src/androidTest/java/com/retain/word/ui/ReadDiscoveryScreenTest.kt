package com.retain.word.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.retain.word.core.state.NewWordRate
import com.retain.word.fixtures.SampleFixtures
import com.retain.word.ui.components.MainTab
import com.retain.word.ui.read.ReadDiscoveryScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReadDiscoveryScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun nullRateAndMissingSource_doNotInventValues() {
        val sample = SampleFixtures.readDiscovery
        val article = sample.recommended.copy(
            author = null,
            licence = null,
            newWordRate = NewWordRate(null),
            hasCanvas = true,
        )
        compose.setContent {
            BaselineFrame {
                ReadDiscoveryScreen(
                    state = sample.copy(recommended = article),
                    onStartReading = {},
                    onNextPage = {},
                    onSelectTab = {},
                )
            }
        }
        compose.onNodeWithText("—").assertIsDisplayed()
        compose.onNodeWithText("已有阅读画布").assertIsDisplayed()
        compose.onNodeWithText("0.0%").assertDoesNotExist()
        compose.onNodeWithText("还没有页边批注").assertDoesNotExist()
    }

    @Test fun reviewedDiscoveryInitialState_showsRecommendationFiltersTenRowsAndPager() {
        var startCalls = 0
        var nextPageCalls = 0
        var selected: MainTab? = null
        compose.setContent {
            BaselineFrame {
                ReadDiscoveryScreen(
                    state = SampleFixtures.readDiscovery,
                    onStartReading = { startCalls++ },
                    onNextPage = { nextPageCalls++ },
                    onSelectTab = { selected = it },
                )
            }
        }

        compose.onNodeWithTag("tab-read").assertIsSelected()
        compose.onNodeWithTag("tab-today").assertIsNotSelected()
        compose.onNodeWithTag("read-start").assertIsDisplayed().performClick()
        assertEquals(1, startCalls)
        compose.onAllNodesWithText("Socrates and his House").assertCountEquals(2)
        compose.onNodeWithText("挑一篇读").assertExists()
        compose.onNodeWithTag("sort-recommended").assertIsSelected()
        compose.onNodeWithTag("sort-latest").assertIsNotSelected()
        compose.onNodeWithTag("difficulty-all").assertIsSelected()
        listOf("easy", "medium", "challenging", "hard").forEach {
            compose.onNodeWithTag("difficulty-$it").assertIsNotSelected()
        }

        val rows = (1..10).map { n ->
            val tag = "article-" + n.toString().padStart(2, '0')
            compose.onNodeWithTag(tag).assertExists()
            // positionInRoot is unclipped: off-screen rows still have meaningful reading order.
            compose.onNodeWithTag(tag).fetchSemanticsNode().positionInRoot.y
        }
        assertTrue("Expected 10 rows in ascending order, got $rows", rows.zipWithNext().all { (a, b) -> a < b })
        SampleFixtures.readDiscovery.articles.forEach { article ->
            assertTrue(
                "Missing list title ${article.title}",
                compose.onAllNodesWithText(article.title).fetchSemanticsNodes().isNotEmpty(),
            )
        }
        compose.onAllNodesWithText("有画布").assertCountEquals(2)

        compose.onNodeWithTag("read-prev-page").assertIsNotEnabled()
        compose.onNodeWithTag("read-next-page").assertIsEnabled()
        compose.onNodeWithText(" / 6 页").assertExists()
        val lastRowTop = compose.onNodeWithTag("article-10").fetchSemanticsNode().positionInRoot.y
        val pagerTop = compose.onNodeWithTag("read-next-page").fetchSemanticsNode().positionInRoot.y
        assertTrue("Pager should follow the list", pagerTop > lastRowTop)

        compose.onNodeWithTag("read-next-page").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(1, nextPageCalls)
        compose.onNodeWithTag("tab-notebook").performClick()
        assertEquals(MainTab.Notebook, selected)
    }

    @Test fun shortNarrowScreen_scrollsToPrimaryAndReachesAllRows() {
        compose.setContent {
            BaselineFrame(widthDp = 320, heightDp = 568) {
                ReadDiscoveryScreen(
                    state = SampleFixtures.readDiscovery,
                    onStartReading = {},
                    onNextPage = {},
                    onSelectTab = {},
                )
            }
        }
        compose.onNodeWithTag("read-start").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("article-10").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("read-next-page").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("tab-read").assertIsDisplayed()
    }
}
