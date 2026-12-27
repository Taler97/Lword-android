package com.retain.word.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.retain.word.ui.theme.RetainColors
import com.retain.word.ui.theme.retainTextStyle

enum class MainTab(val label: String, val icon: ImageVector) {
    Today("今天", RetainIcons.Calendar),
    Read("阅读", RetainIcons.BookOpen),
    Notebook("生词本", RetainIcons.Bookmark),
    Me("我的", RetainIcons.Person),
}

/** Four fixed items from the reviewed Today and Read screens. */
@Composable
fun BottomTabBar(
    current: MainTab,
    onSelect: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(RetainColors.Paper)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(thickness = 1.dp, color = RetainColors.Line)
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == current
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("tab-${tab.name.lowercase()}")
                        .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(tab) }),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Box(
                            Modifier
                                .align(Alignment.TopCenter)
                                .width(18.dp)
                                .height(2.dp)
                                .background(RetainColors.Action),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = if (selected) RetainColors.Action else RetainColors.Muted,
                            modifier = Modifier.size(21.dp),
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = retainTextStyle(11f, 13.2f, weight = if (selected) 700 else 400),
                            color = if (selected) RetainColors.Action else RetainColors.Muted,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}
