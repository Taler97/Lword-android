package com.retain.word.ui.placeholder

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.retain.word.ui.components.BottomTabBar
import com.retain.word.ui.components.MainTab
import com.retain.word.ui.components.RetainIcons
import com.retain.word.ui.components.RoundIconButton
import com.retain.word.ui.theme.RetainColors
import com.retain.word.ui.theme.retainTextStyle

/**
 * Deliberately neutral shell for a tab whose page has no reviewed layout yet. It does not
 * invent content: only the page name and the explicit 「待定稿」 state are shown.
 */
@Composable
fun PlaceholderScreen(
    pageName: String,
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
    onOpenDemoEntry: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RetainColors.Canvas)
            .statusBarsPadding()
            .testTag("placeholder-${currentTab.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 24.dp),
        ) {
            Text(
                text = "Lword",
                style = retainTextStyle(10f, 15f, weight = 700, letterSpacingEm = 0.19f),
                color = RetainColors.Muted,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = pageName,
                style = retainTextStyle(32f, 32f, weight = 650, letterSpacingEm = -0.035f),
                color = RetainColors.Ink,
            )
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "待定稿",
                    style = retainTextStyle(16f, 24f, weight = 650),
                    color = RetainColors.Muted,
                )
                if (onOpenDemoEntry != null) {
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(50))
                            .border(1.dp, RetainColors.LineStrong, RoundedCornerShape(50))
                            .background(RetainColors.Paper)
                            .clickable(role = Role.Button, onClick = onOpenDemoEntry)
                            .padding(horizontal = 16.dp)
                            .testTag("demo-entry-link"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "演示入口",
                            style = retainTextStyle(13f, 18f, weight = 600),
                            color = RetainColors.Muted,
                        )
                    }
                }
            }
        }
        BottomTabBar(current = currentTab, onSelect = onSelectTab)
    }
}

@Composable
fun DemoEntryScreen(
    onBack: () -> Unit,
    onOpenToday: () -> Unit,
    onOpenReadDiscovery: () -> Unit,
    onOpenWordDetail: () -> Unit,
    onOpenReader: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RetainColors.Canvas)
            .statusBarsPadding()
            .testTag("demo-entry-screen"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundIconButton(
                icon = RetainIcons.ArrowLeft,
                contentDescription = "返回",
                onClick = onBack,
                iconSize = 24.dp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "演示入口",
                style = retainTextStyle(13f, 18.2f, weight = 650, letterSpacingEm = 0.08f),
                color = RetainColors.Muted,
            )
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(44.dp))
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(18.dp))
            Text(
                text = "四张定稿",
                style = retainTextStyle(30f, 36f, weight = 650, letterSpacingEm = -0.035f),
                color = RetainColors.Ink,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "本地演示数据 · 逐页查看已评审的布局",
                style = retainTextStyle(12f, 18f),
                color = RetainColors.Muted,
            )
            Spacer(Modifier.height(20.dp))
            DemoCard(
                testTag = "demo-today",
                title = "今天 · 尚未开始",
                caption = "今日计划样例 · 开始今日学习",
                onClick = onOpenToday,
            )
            Spacer(Modifier.height(10.dp))
            DemoCard(
                testTag = "demo-read",
                title = "阅读 · 阅读发现",
                caption = "推荐排序 · 全部难度 · 第 1 页",
                onClick = onOpenReadDiscovery,
            )
            Spacer(Modifier.height(10.dp))
            DemoCard(
                testTag = "demo-word",
                title = "词条详情 · 独立复用",
                caption = "from consider · 不带底部「下一个」",
                onClick = onOpenWordDetail,
            )
            Spacer(Modifier.height(10.dp))
            DemoCard(
                testTag = "demo-reader",
                title = "阅读器 · 句子拆解",
                caption = "The Shape of a Sentence · 打开拆句 sheet",
                onClick = onOpenReader,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DemoCard(testTag: String, title: String, caption: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, RetainColors.Line, RoundedCornerShape(16.dp))
            .background(RetainColors.Paper)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = retainTextStyle(17f, 23.8f, weight = 650),
                color = RetainColors.Ink,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = caption,
                style = retainTextStyle(11.5f, 17.25f),
                color = RetainColors.Muted,
            )
        }
        Icon(
            imageVector = RetainIcons.ChevronRight,
            contentDescription = null,
            tint = RetainColors.Muted,
            modifier = Modifier.height(16.dp),
        )
    }
}
