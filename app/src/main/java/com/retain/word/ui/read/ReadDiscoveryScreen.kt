@file:OptIn(ExperimentalLayoutApi::class)

package com.retain.word.ui.read

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.retain.word.core.state.ReadArticleSummary
import com.retain.word.core.state.ReadDifficulty
import com.retain.word.core.state.ReadDiscoveryUiState
import com.retain.word.core.state.ReadSort
import com.retain.word.ui.components.BottomTabBar
import com.retain.word.ui.components.MainTab
import com.retain.word.ui.components.RetainIcons
import com.retain.word.ui.components.RetainPrimaryButton
import com.retain.word.ui.components.RoundIconButton
import com.retain.word.ui.theme.RetainColors
import com.retain.word.ui.theme.RetainSerif
import com.retain.word.ui.theme.retainTextStyle

/** A3 — discovery in its reviewed initial state only (推荐 · 全部 · 第 1 页). */
@Composable
fun ReadDiscoveryScreen(
    state: ReadDiscoveryUiState,
    onStartReading: () -> Unit,
    onNextPage: () -> Unit,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RetainColors.Canvas)
            .statusBarsPadding(),
    ) {
        ReadAppBar(state.totalArticles)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
        ) {
            ReadFeature(state.recommended, onStartReading)
            Spacer(Modifier.height(24.dp))
            Shelf(state, onNextPage)
        }
        BottomTabBar(current = MainTab.Read, onSelect = onSelectTab)
    }
}

@Composable
private fun ReadAppBar(totalArticles: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 16.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                text = "Lword",
                style = retainTextStyle(10f, 15f, weight = 700, letterSpacingEm = 0.19f),
                color = RetainColors.Action,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "阅读",
                style = retainTextStyle(32f, 32f, weight = 650, letterSpacingEm = -0.035f),
                color = RetainColors.Ink,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = totalArticles.toString(),
                modifier = Modifier.alignByBaseline(),
                style = retainTextStyle(24f, 24f, weight = 650, letterSpacingEm = -0.04f),
                color = RetainColors.Action,
            )
            Text(
                text = "篇可选",
                modifier = Modifier.alignByBaseline(),
                style = retainTextStyle(11f, 13.2f),
                color = RetainColors.Muted,
            )
        }
    }
}

@Composable
private fun ReadFeature(recommended: com.retain.word.core.state.RecommendedArticle, onStartReading: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, RetainColors.LineStrong, shape)
            .background(RetainColors.Paper, shape)
            .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "阅读推荐",
                style = retainTextStyle(11f, 15.4f, weight = 650, letterSpacingEm = 0.08f),
                color = RetainColors.Action,
            )
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 25.dp)
                    .background(RetainColors.Tint, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = recommended.difficulty?.label ?: "—",
                    style = retainTextStyle(11f, 15.4f, weight = 600),
                    color = RetainColors.Action,
                )
            }
        }
        Spacer(Modifier.height(15.dp))
        Text(
            text = recommended.title,
            style = retainTextStyle(28f, 34f, weight = 700, letterSpacingEm = -0.02f, fontFamily = RetainSerif)
                .copy(lineBreak = LineBreak.Heading),
            color = RetainColors.Ink,
        )
        if (recommended.byline.isNotEmpty()) {
            Spacer(Modifier.height(9.dp))
            Text(
                text = recommended.byline,
                style = retainTextStyle(12f, 17.4f),
                color = RetainColors.Muted,
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = buildAnnotatedString {
                fun bold(value: String) {
                    withStyle(SpanStyle(fontWeight = androidx.compose.ui.text.font.FontWeight(650), color = RetainColors.Ink)) {
                        append(value)
                    }
                }
                fun dot() { withStyle(SpanStyle(color = RetainColors.Faint)) { append(" · ") } }
                bold(recommended.wordCount.toString()); append(" 词"); dot()
                bold(recommended.newWordCount.toString()); append(" 个新词"); dot()
                append("约 "); bold(recommended.minutes.toString()); append(" 分钟")
            },
            style = retainTextStyle(12f, 17.4f),
            color = RetainColors.Muted,
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "新词率",
                style = retainTextStyle(11f, 14.85f),
                color = RetainColors.Muted,
            )
            Text(
                text = recommended.newWordRate.label,
                style = retainTextStyle(11f, 14.85f, weight = 650),
                color = RetainColors.Action,
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(RetainColors.Line)
                .semantics { contentDescription = "新词率 ${recommended.newWordRate.label}" },
        ) {
            recommended.newWordRate.fraction?.let { rate ->
                Box(
                    Modifier
                        .fillMaxWidth(rate)
                        .fillMaxHeight()
                        .background(RetainColors.Action),
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        RetainPrimaryButton(
            text = "开始阅读",
            onClick = onStartReading,
            modifier = Modifier.testTag("read-start"),
            horizontalPadding = 16.dp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (recommended.hasCanvas) "已有阅读画布" else "尚未创建阅读画布",
            modifier = Modifier.padding(horizontal = 2.dp),
            style = retainTextStyle(11f, 15.95f),
            color = RetainColors.Muted,
        )
    }
}

@Composable
private fun Shelf(state: ReadDiscoveryUiState, onNextPage: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "挑一篇读",
                style = retainTextStyle(22f, 27.5f, weight = 650, letterSpacingEm = -0.025f),
                color = RetainColors.Ink,
            )
            SortPill(state.sort)
        }
        Spacer(Modifier.height(10.dp))
        LevelChips(state.difficulty)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "共 ${state.totalArticles} 篇 · 新词率越高，读起来越费力",
            modifier = Modifier.padding(horizontal = 1.dp),
            style = retainTextStyle(11f, 16.5f),
            color = RetainColors.Muted,
        )
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.dp, color = RetainColors.LineStrong)
        state.articles.forEach { article ->
            ArticleRow(article)
            HorizontalDivider(thickness = 1.dp, color = RetainColors.Line)
        }
        Spacer(Modifier.height(18.dp))
        Pager(state, onNextPage)
    }
}

@Composable
private fun SortPill(selected: ReadSort) {
    val pill = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(pill)
            .border(1.dp, RetainColors.Line, pill)
            .background(RetainColors.Wash)
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        ReadSort.entries.forEach { sort ->
            val isSelected = sort == selected
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                    .clip(pill)
                    .background(if (isSelected) RetainColors.Action else Color.Transparent)
                    .testTag("sort-${sort.name.lowercase()}")
                    .semantics {
                        role = Role.Button
                        this.selected = isSelected
                    }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = sort.label,
                    style = retainTextStyle(12f, 12f, weight = if (isSelected) 650 else 400),
                    color = if (isSelected) RetainColors.OnAction else RetainColors.Muted,
                )
            }
        }
    }
}

@Composable
private fun LevelChips(selected: ReadDifficulty) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ReadDifficulty.entries.forEach { level ->
            val isSelected = level == selected
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .border(1.dp, if (isSelected) RetainColors.Action else RetainColors.Line, RoundedCornerShape(50))
                    .background(if (isSelected) RetainColors.Action else RetainColors.Paper)
                    .testTag("difficulty-${level.name.lowercase()}")
                    .semantics {
                        role = Role.Button
                        this.selected = isSelected
                    }
                    .padding(horizontal = 11.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = level.label,
                    style = retainTextStyle(12f, 12f, weight = 600),
                    color = if (isSelected) RetainColors.OnAction else RetainColors.Muted,
                )
            }
        }
    }
}

@Composable
private fun ArticleRow(article: ReadArticleSummary) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("article-${article.order.toString().padStart(2, '0')}")
            .padding(top = 14.dp, bottom = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = article.order.toString().padStart(2, '0'),
            modifier = Modifier.width(24.dp).padding(top = 4.dp),
            style = retainTextStyle(11f, 14.3f, weight = 650, letterSpacingEm = 0.02f),
            color = RetainColors.Muted,
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = article.title,
                style = retainTextStyle(18f, 22.86f, weight = 700, letterSpacingEm = -0.01f, fontFamily = RetainSerif),
                color = RetainColors.Ink,
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("${article.wordCount} 词 ")
                        withStyle(SpanStyle(color = RetainColors.Faint, fontSize = 10.sp)) { append("·") }
                        append(" 约 ${article.minutes} 分钟 ")
                        withStyle(SpanStyle(color = RetainColors.Faint, fontSize = 10.sp)) { append("·") }
                        append(" ${article.difficulty?.label ?: "—"}")
                    },
                    style = retainTextStyle(11f, 15.95f),
                    color = RetainColors.Muted,
                )
                if (article.hasCanvas) CanvasTag()
            }
        }
        Column(
            modifier = Modifier.widthIn(min = 44.dp).padding(top = 1.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = article.newWordRate.label,
                style = retainTextStyle(17f, 20.4f, weight = 650, letterSpacingEm = -0.02f),
                color = RetainColors.Action,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = "新词率",
                style = retainTextStyle(10f, 14f),
                color = RetainColors.Muted,
            )
        }
        Box(Modifier.size(16.dp).align(Alignment.CenterVertically)) {
            Icon(
                imageVector = RetainIcons.ArrowUpRight,
                contentDescription = null,
                tint = RetainColors.Faint,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun CanvasTag() {
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 20.dp)
            .background(RetainColors.Tint, RoundedCornerShape(50))
            .padding(horizontal = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "有画布",
            style = retainTextStyle(10f, 10f),
            color = RetainColors.Action,
        )
    }
}

@Composable
private fun Pager(state: ReadDiscoveryUiState, onNextPage: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIconButton(
            icon = RetainIcons.ChevronLeft,
            contentDescription = "上一页",
            onClick = {},
            modifier = Modifier.testTag("read-prev-page"),
            size = 44.dp,
            iconSize = 18.dp,
            tint = RetainColors.Action,
            background = RetainColors.Paper,
            borderColor = RetainColors.Line,
            enabled = state.canGoPrevious,
        )
        Row {
            Text(
                text = "第 ",
                modifier = Modifier.alignByBaseline(),
                style = retainTextStyle(12f, 16.8f),
                color = RetainColors.Muted,
            )
            Text(
                text = state.page.toString(),
                modifier = Modifier.alignByBaseline(),
                style = retainTextStyle(12f, 16.8f, weight = 650),
                color = RetainColors.Ink,
            )
            Text(
                text = " / ${state.totalPages} 页",
                modifier = Modifier.alignByBaseline(),
                style = retainTextStyle(12f, 16.8f),
                color = RetainColors.Muted,
            )
        }
        RoundIconButton(
            icon = RetainIcons.ChevronRight,
            contentDescription = "下一页",
            onClick = onNextPage,
            modifier = Modifier.testTag("read-next-page"),
            size = 44.dp,
            iconSize = 18.dp,
            tint = RetainColors.Action,
            background = RetainColors.Paper,
            borderColor = RetainColors.Line,
            enabled = state.canGoNext,
        )
    }
}
