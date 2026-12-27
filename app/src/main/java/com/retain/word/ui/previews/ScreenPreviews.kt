package com.retain.word.ui.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.retain.word.fixtures.SampleFixtures
import com.retain.word.ui.read.ReadDiscoveryScreen
import com.retain.word.ui.reader.ReaderScreen
import com.retain.word.ui.theme.RetainTheme
import com.retain.word.ui.today.TodayScreen
import com.retain.word.ui.word.WordDetailScreen

/** The four reviewed layouts, all driven by the local demo fixtures. */
@Preview(name = "A1 Today · 390×844", widthDp = 390, heightDp = 844, showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun TodayPreview() {
    RetainTheme {
        TodayScreen(
            state = SampleFixtures.today,
            onStartStudy = {},
            onOpenKillList = {},
            onManageBook = {},
            onSelectTab = {},
        )
    }
}

@Preview(name = "A2 WordDetail · 390×844", widthDp = 390, heightDp = 844, showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun WordDetailPreview() {
    RetainTheme {
        WordDetailScreen(
            state = SampleFixtures.wordDetail,
            onBack = {},
            onSelectTab = {},
            onSpeak = {},
            onNext = {},
        )
    }
}

/** Standalone reuse: the context-only bottom action must not exist. */
@Preview(name = "A2 WordDetail reusable · no next", widthDp = 390, heightDp = 844, showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun WordDetailStandalonePreview() {
    RetainTheme {
        WordDetailScreen(
            state = SampleFixtures.wordDetail,
            onBack = {},
            onSelectTab = {},
            onSpeak = {},
            onNext = null,
        )
    }
}

@Preview(name = "A3 ReadDiscovery · 390×844", widthDp = 390, heightDp = 844, showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun ReadDiscoveryPreview() {
    RetainTheme {
        ReadDiscoveryScreen(
            state = SampleFixtures.readDiscovery,
            onStartReading = {},
            onNextPage = {},
            onSelectTab = {},
        )
    }
}

@Preview(name = "A4 Reader · GrammarSheet · 390×844", widthDp = 390, heightDp = 844, showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun ReaderPreview() {
    RetainTheme {
        ReaderScreen(
            state = SampleFixtures.reader,
            onCloseSheet = {},
        )
    }
}
