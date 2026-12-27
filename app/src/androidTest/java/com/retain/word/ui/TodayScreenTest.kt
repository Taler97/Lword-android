package com.retain.word.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.retain.word.fixtures.SampleFixtures
import com.retain.word.ui.components.MainTab
import com.retain.word.ui.today.TodayScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TodayScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun baseline390x844_keepsStructureOrderAndSelectsTodayTab() {
        var starts = 0
        var selected: MainTab? = null
        compose.setContent {
            BaselineFrame {
                TodayScreen(
                    state = SampleFixtures.today,
                    onStartStudy = { starts++ },
                    onOpenKillList = {},
                    onManageBook = {},
                    onSelectTab = { selected = it },
                )
            }
        }

        compose.onNodeWithText("12 月 25 日").assertIsDisplayed()
        compose.onNodeWithText("词 · 本轮上限").assertIsDisplayed()
        compose.onNodeWithText("开始后确定词数").assertIsDisplayed()
        compose.onNodeWithText("0 / 20").assertDoesNotExist()
        compose.onNodeWithTag("tab-today").assertIsSelected()
        compose.onNodeWithTag("tab-read").assertIsNotSelected()
        compose.onNodeWithTag("today-start").assertIsDisplayed().assertHasClickAction().performClick()
        assertEquals(1, starts)

        // After the requested removal of the window block: header → plan (kill list inside) → support → tab bar.
        val order = listOf("12 月 25 日", "今日计划", "秒杀名单", "连续学习", "正在读的词书")
        val tops = order.map { compose.onNodeWithText(it).fetchSemanticsNode().boundsInRoot.top }
        // 连续学习 / 正在读的词书 are a side-by-side row, so those two share a top.
        assertTrue("Expected top-to-bottom sections, got $tops", tops.take(4).zipWithNext().all { (a, b) -> a < b })
        assertEquals("Support cards should share one row top", tops[3], tops[4], 1f)
        compose.onNodeWithText("窗外").assertDoesNotExist()
        compose.onNodeWithText("按当前地址").assertDoesNotExist()

        compose.onNodeWithTag("today-kill-list").assertHasClickAction()
        compose.onNodeWithTag("today-manage-book").assertHasClickAction()
        compose.onNodeWithTag("tab-read").performClick()
        assertEquals(MainTab.Read, selected)
    }

    @Test fun shortNarrowScreen_canScrollToPrimaryStart() {
        compose.setContent {
            BaselineFrame(widthDp = 320, heightDp = 568) {
                TodayScreen(
                    state = SampleFixtures.today,
                    onStartStudy = {},
                    onOpenKillList = {},
                    onManageBook = {},
                    onSelectTab = {},
                )
            }
        }
        compose.onNodeWithTag("today-start").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("tab-today").assertIsDisplayed()
        compose.onNodeWithTag("today-kill-list").performScrollTo().assertIsDisplayed()
        compose.onAllNodesWithText("秒杀名单").assertCountEquals(1)
    }
}
