package com.retain.word.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.retain.word.core.state.ReadingBook
import com.retain.word.core.state.Streak
import com.retain.word.core.state.TodayNotStartedUiState
import com.retain.word.ui.components.BottomTabBar
import com.retain.word.ui.components.MainTab
import com.retain.word.ui.components.RetainIcons
import com.retain.word.ui.components.RetainPrimaryButton
import com.retain.word.ui.theme.RetainColors
import com.retain.word.ui.theme.retainTextStyle

/** A1 — the reviewed Today screen, only in its not-started fixture state. */
@Composable
fun TodayScreen(
    state: TodayNotStartedUiState,
    onStartStudy: () -> Unit,
    onOpenKillList: () -> Unit,
    onManageBook: () -> Unit,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RetainColors.Paper)
            .statusBarsPadding(),
    ) {
        TodayAppBar(state)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 12.dp),
        ) {
            PlanCard(state, onStartStudy, onOpenKillList)
            Spacer(Modifier.height(12.dp))
            SupportRow(state, onManageBook)
        }
        BottomTabBar(current = MainTab.Today, onSelect = onSelectTab)
    }
}

@Composable
private fun TodayAppBar(state: TodayNotStartedUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 18.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                text = "Lword",
                style = retainTextStyle(10f, 15f, weight = 700, letterSpacingEm = 0.19f),
                color = RetainColors.Muted,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "今天",
                style = retainTextStyle(32f, 32f, weight = 650, letterSpacingEm = -0.035f),
                color = RetainColors.Ink,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = state.dateLabel,
                style = retainTextStyle(14f, 19.6f, weight = 600),
                color = RetainColors.Ink,
            )
            Text(
                text = state.weekdayLabel,
                style = retainTextStyle(12f, 16.8f),
                color = RetainColors.Muted,
            )
        }
    }
}

@Composable
private fun PlanCard(
    state: TodayNotStartedUiState,
    onStartStudy: () -> Unit,
    onOpenKillList: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, RetainColors.Ink, shape)
            .background(RetainColors.Paper, shape)
            .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "今日计划",
                style = retainTextStyle(11f, 15.4f, weight = 650, letterSpacingEm = 0.08f),
                color = RetainColors.Muted,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(RetainColors.Ink))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "待开始",
                    style = retainTextStyle(12f, 14.4f),
                    color = RetainColors.Muted,
                )
            }
        }
        Spacer(Modifier.height(19.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = state.planWordCount.toString(),
                style = retainTextStyle(82f, 62.32f, weight = 700, letterSpacingEm = -0.07f),
                color = RetainColors.Ink,
            )
            Column(Modifier.padding(bottom = 1.dp)) {
                Text(
                    text = "个词，等你开始",
                    style = retainTextStyle(22f, 27.5f, weight = 650, letterSpacingEm = -0.025f),
                    color = RetainColors.Ink,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "开始后安排今天的词表，当天固定。",
                    style = retainTextStyle(12f, 18.6f),
                    color = RetainColors.Muted,
                )
            }
        }
        Spacer(Modifier.height(19.dp))
        TodayProgress(state)
        Spacer(Modifier.height(16.dp))
        RetainPrimaryButton(
            text = "开始今日学习",
            onClick = onStartStudy,
            modifier = Modifier.testTag("today-start"),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "点选「秒了」「不认识」「认识」后先看词条详情，再进入下一个。",
            modifier = Modifier.padding(horizontal = 2.dp),
            style = retainTextStyle(12f, 19.2f),
            color = RetainColors.Muted,
        )
        Spacer(Modifier.height(17.dp))
        HorizontalDivider(thickness = 1.dp, color = RetainColors.Line)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .testTag("today-kill-list")
                .clickable(role = Role.Button, onClick = onOpenKillList)
                .padding(top = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(33.dp)
                    .clip(CircleShape)
                    .border(1.dp, RetainColors.LineStrong, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = RetainIcons.Check,
                    contentDescription = null,
                    tint = RetainColors.Ink,
                    modifier = Modifier.size(17.dp),
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = "秒杀名单",
                    style = retainTextStyle(14f, 19.6f, weight = 650),
                    color = RetainColors.Ink,
                )
                Text(
                    text = "已秒了的词会留在这里",
                    style = retainTextStyle(11f, 15.95f),
                    color = RetainColors.Muted,
                )
            }
            Text(
                text = "${state.killListCount} 个",
                style = retainTextStyle(12f, 18f),
                color = RetainColors.Muted,
            )
            Icon(
                imageVector = RetainIcons.ChevronRight,
                contentDescription = null,
                tint = RetainColors.Muted,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun TodayProgress(state: TodayNotStartedUiState) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "今日进度",
                style = retainTextStyle(11f, 14.3f),
                color = RetainColors.Muted,
            )
            Text(
                text = "${state.completedWordCount} / ${state.planWordCount}",
                style = retainTextStyle(11f, 14.3f),
                color = RetainColors.Muted,
            )
        }
        Spacer(Modifier.height(7.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(RetainColors.Line)
                .semantics {
                    contentDescription = "今日学习进度"
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = state.completedWordCount.toFloat(),
                        range = 0f..state.planWordCount.coerceAtLeast(1).toFloat(),
                    )
                },
        ) {
            if (state.progressFraction > 0f) {
                Box(
                    Modifier
                        .fillMaxWidth(state.progressFraction)
                        .fillMaxHeight()
                        .background(RetainColors.Ink),
                )
            }
        }
    }
}

@Composable
private fun SupportRow(state: TodayNotStartedUiState, onManageBook: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StreakRecord(
            streak = state.streak,
            modifier = Modifier.weight(0.8f).fillMaxHeight(),
        )
        BookRecord(
            book = state.readingBook,
            onManageBook = onManageBook,
            modifier = Modifier.weight(1.2f).fillMaxHeight(),
        )
    }
}

@Composable
private fun StreakRecord(streak: Streak, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .border(1.dp, RetainColors.Line, shape)
            .background(RetainColors.Paper, shape)
            .padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 14.dp),
    ) {
        Text(
            text = "连续学习",
            style = retainTextStyle(11f, 15.4f, weight = 650, letterSpacingEm = 0.05f),
            color = RetainColors.Muted,
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = streak.days.toString(),
                modifier = Modifier.alignByBaseline(),
                style = retainTextStyle(44f, 39.6f, weight = 650, letterSpacingEm = -0.045f),
                color = RetainColors.Ink,
            )
            Text(
                text = "天连续",
                modifier = Modifier.alignByBaseline(),
                style = retainTextStyle(11f, 16.5f),
                color = RetainColors.Muted,
            )
        }
        Spacer(Modifier.height(15.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            streak.lastSevenDays.take(7).forEach { studied ->
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(if (studied) RetainColors.Ink else RetainColors.Line),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Spacer(Modifier.weight(1f))
        Text(
            text = "最长 ${streak.longestDays} 天 · 今天还没学习",
            style = retainTextStyle(11f, 15.95f),
            color = RetainColors.Muted,
        )
    }
}

@Composable
private fun BookRecord(book: ReadingBook, onManageBook: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .border(1.dp, RetainColors.Line, shape)
            .background(RetainColors.Paper, shape)
            .padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 14.dp),
    ) {
        Text(
            text = "正在读的词书",
            style = retainTextStyle(11f, 15.4f, weight = 650, letterSpacingEm = 0.05f),
            color = RetainColors.Muted,
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BookCover(book.volumeNumber)
            Column(Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = retainTextStyle(15f, 19.5f, weight = 650, letterSpacingEm = -0.01f),
                    color = RetainColors.Ink,
                )
                Spacer(Modifier.height(3.dp))
                Row {
                    Text(
                        text = book.learnedWords.toString(),
                        modifier = Modifier.alignByBaseline(),
                        style = retainTextStyle(11f, 15.4f, weight = 650),
                        color = RetainColors.Ink,
                    )
                    Text(
                        text = " / ${book.totalWords} 词 · ${book.progressPercent}%",
                        modifier = Modifier.alignByBaseline(),
                        style = retainTextStyle(11f, 15.4f),
                        color = RetainColors.Muted,
                    )
                }
            }
        }
        Spacer(Modifier.height(11.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(RetainColors.Line)
                .semantics {
                    contentDescription = "词书阅读进度"
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = book.learnedWords.toFloat(),
                        range = 0f..book.totalWords.coerceAtLeast(1).toFloat(),
                    )
                },
        ) {
            Box(
                Modifier
                    .fillMaxWidth((book.progressPercent / 100f).coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(RetainColors.Ink),
            )
        }
        Spacer(Modifier.height(1.dp))
        Row(
            modifier = Modifier
                .heightIn(min = 44.dp)
                .testTag("today-manage-book")
                .clickable(role = Role.Button, onClick = onManageBook),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = "管理词书",
                style = retainTextStyle(12f, 18f, weight = 600),
                color = RetainColors.Ink,
            )
            Icon(
                imageVector = RetainIcons.ChevronRight,
                contentDescription = null,
                tint = RetainColors.Ink,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun BookCover(volumeNumber: String) {
    val shape = RoundedCornerShape(topStart = 2.dp, topEnd = 7.dp, bottomEnd = 7.dp, bottomStart = 2.dp)
    Column(
        modifier = Modifier
            .size(width = 46.dp, height = 62.dp)
            .border(1.dp, RetainColors.Ink, shape)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "BOOK",
            style = retainTextStyle(6f, 6f, weight = 700, letterSpacingEm = 0.1f),
            color = RetainColors.Ink,
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(RetainColors.Ink))
            Box(Modifier.fillMaxWidth(0.68f).height(1.dp).background(RetainColors.Ink))
            Box(Modifier.fillMaxWidth().height(1.dp).background(RetainColors.Ink))
        }
        Text(
            text = volumeNumber,
            style = retainTextStyle(6f, 6f, weight = 700),
            color = RetainColors.Ink,
        )
    }
}
