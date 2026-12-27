package com.retain.word.core.action

import com.retain.word.core.state.EntryTab

sealed interface WordDetailAction {
    data class SelectTab(val tab: EntryTab) : WordDetailAction
}
