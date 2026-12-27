package com.retain.word.core.state

import com.retain.word.core.model.GrammarAnchor
import com.retain.word.core.model.GrammarBranch
import com.retain.word.core.model.GrammarLegendItem
import com.retain.word.core.model.GrammarPiece
import com.retain.word.core.model.ReaderParagraph

data class GrammarSheetUiState(
    val eyebrow: String,
    val title: String,
    val pieces: List<GrammarPiece>,
    val legend: List<GrammarLegendItem>,
    val paneTitle: String,
    val paneMeta: String,
    val paneLead: String,
    val anchors: List<GrammarAnchor>,
    val branches: List<GrammarBranch>,
    val translation: String,
) {
    fun branchesOf(anchorId: String) = branches.filter { it.anchorId == anchorId }
}

data class ReaderScreenUiState(
    val title: String,
    val progressFraction: Float,
    val firstParagraph: ReaderParagraph,
    val secondParagraph: String,
    val sheet: GrammarSheetUiState,
)
