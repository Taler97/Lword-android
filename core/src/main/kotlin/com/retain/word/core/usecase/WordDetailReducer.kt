package com.retain.word.core.usecase

import com.retain.word.core.action.WordDetailAction
import com.retain.word.core.state.WordDetailUiState

/** Pure state transition for the four reviewed supplement tabs. */
object WordDetailReducer {
    fun reduce(state: WordDetailUiState, action: WordDetailAction): WordDetailUiState =
        when (action) {
            is WordDetailAction.SelectTab -> state.copy(selectedTab = action.tab)
        }
}
