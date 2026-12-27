package com.retain.word.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.retain.word.fixtures.SampleFixtures
import com.retain.word.ui.reader.ReaderScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs

@RunWith(AndroidJUnit4::class)
class ReaderScreenTest {
    @get:Rule val compose = createComposeRule()

    private val state = SampleFixtures.reader
    private val sheet get() = state.sheet

    @Test fun reviewedGrammarSheet_keepsFiveColorStructureAndAllAnchorsAndBranches() {
        var closeCalls = 0
        compose.setContent {
            BaselineFrame {
                ReaderScreen(state = state, onCloseSheet = { closeCalls++ })
            }
        }

        compose.onNodeWithTag("reader-screen").assertIsDisplayed()
        compose.onNodeWithTag("grammar-sheet").assertIsDisplayed()
        compose.onNodeWithTag("grammar-close").assertIsDisplayed()

        val rootNode = compose.onNodeWithTag("reader-screen").fetchSemanticsNode()
        val sheetNode = compose.onNodeWithTag("grammar-sheet").fetchSemanticsNode()
        // node.size is the laid-out size in pixels (boundsInRoot is clipped by the test window).
        val density = rootNode.layoutInfo.density.density
        assertEquals(390f, rootNode.size.width / density, 1f)
        assertEquals(844f, rootNode.size.height / density, 1f)
        assertEquals(0.84f, sheetNode.size.height.toFloat() / rootNode.size.height, 0.01f)
        val rootBottom = rootNode.positionInRoot.y + rootNode.size.height
        val sheetBottom = sheetNode.positionInRoot.y + sheetNode.size.height
        assertTrue("Sheet should be docked at the bottom", abs(sheetBottom - rootBottom) < 1f)
        assertTrue("Sheet should be lower than the reading context", sheetNode.positionInRoot.y > rootNode.positionInRoot.y)

        // Background reading text is intentionally inert for semantics.
        compose.onAllNodesWithText(state.title).assertCountEquals(0)
        compose.onAllNodesWithText(state.firstParagraph.text).assertCountEquals(0)
        compose.onAllNodesWithText(state.secondParagraph).assertCountEquals(0)

        compose.onNodeWithText(sheet.eyebrow).assertExists()
        compose.onNodeWithText(sheet.title).assertExists()
        compose.onNodeWithTag("grammar-sentence")
            .assertTextEquals(sheet.pieces.joinToString("") { it.text })
        compose.onNodeWithTag("grammar-legend").assertExists()
        sheet.legend.forEach { item ->
            assertTrue(
                "Missing legend label ${item.label}",
                compose.onAllNodesWithText(item.label).fetchSemanticsNodes().isNotEmpty(),
            )
        }
        compose.onNodeWithText(sheet.paneTitle).assertExists()
        compose.onNodeWithText(sheet.paneMeta).assertExists()
        compose.onNodeWithText(sheet.paneLead).assertExists()
        sheet.anchors.forEach { anchor ->
            compose.onNodeWithText(anchor.role).assertExists()
            compose.onNodeWithText(anchor.trunkText).assertExists()
            compose.onNodeWithText(anchor.countLabel).assertExists()
            assertTrue(anchor.branchIds.isNotEmpty())
        }
        sheet.branches.forEach { branch ->
            compose.onNodeWithText(branch.clauseText).assertExists()
            compose.onNodeWithText(branch.gloss).assertExists()
            // The tag intentionally appears both in the legend and on its branch.
            assertTrue(
                "Missing branch tag ${branch.tag}",
                compose.onAllNodesWithText(branch.tag).fetchSemanticsNodes().isNotEmpty(),
            )
        }

        val sentenceTop = compose.onNodeWithTag("grammar-sentence").fetchSemanticsNode().positionInRoot.y
        val legendTop = compose.onNodeWithTag("grammar-legend").fetchSemanticsNode().positionInRoot.y
        val paneTop = compose.onNodeWithText(sheet.paneTitle).fetchSemanticsNode().positionInRoot.y
        val translationTop = compose.onNodeWithTag("grammar-translation").fetchSemanticsNode().positionInRoot.y
        assertTrue("Sentence → legend → trunk view → translation", sentenceTop < legendTop && legendTop < paneTop && paneTop < translationTop)

        compose.onNodeWithTag("grammar-translation")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("「" + sheet.translation + "」")

        compose.onNodeWithTag("grammar-close").performScrollTo().performClick()
        assertEquals(1, closeCalls)
    }

    @Test fun shortNarrowScreen_canScrollEntireGrammarSheetToTranslation() {
        compose.setContent {
            BaselineFrame(widthDp = 320, heightDp = 568) {
                ReaderScreen(state = state, onCloseSheet = {})
            }
        }
        compose.onNodeWithTag("grammar-close").assertIsDisplayed()
        compose.onNodeWithTag("grammar-sentence").assertExists()
        compose.onNodeWithTag("grammar-translation").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("grammar-translation")
            .assertTextEquals("「" + sheet.translation + "」")
    }
}
