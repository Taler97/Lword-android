package com.retain.word.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.retain.word.ui.theme.RetainColors
import com.retain.word.ui.theme.RetainTheme

/** A fixed 390×844dp viewport for layout-baseline screen tests. */
@Composable
internal fun BaselineFrame(
    widthDp: Int = 390,
    heightDp: Int = 844,
    content: @Composable () -> Unit,
) {
    RetainTheme {
        Box(
            // Simulate the 390×844 HTML viewport with no OS bars: the harness has real
            // status-bar insets, so consume them before the screen applies its own padding.
            modifier = Modifier
                .requiredSize(widthDp.dp, heightDp.dp)
                .consumeWindowInsets(WindowInsets.systemBars)
                .background(RetainColors.Paper),
            contentAlignment = Alignment.TopStart,
        ) { content() }
    }
}
