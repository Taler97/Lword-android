package com.retain.word.core.model

/** Semantic tones of the sentence and the wiring board. Colours live in the app theme. */
enum class GrammarTone { Plain, Trunk, Predicate, Relative1, Relative2, Adverbial }

data class GrammarPiece(
    val text: String,
    val tone: GrammarTone = GrammarTone.Plain,
    val fontWeight: Int = 400,
)

data class GrammarLegendItem(val label: String, val tone: GrammarTone)

data class GrammarAnchor(
    val id: String,
    val role: String,
    val trunkText: String,
    val countLabel: String,
    val branchIds: List<String>,
)

data class GrammarBranch(
    val id: String,
    val anchorId: String,
    val tone: GrammarTone,
    val tag: String,
    val gloss: String,
    val clauseLead: String,
    val verb: String,
    val clauseTail: String,
) {
    val clauseText: String get() = clauseLead + verb + clauseTail
}

data class ReaderParagraph(
    val before: String,
    val picked: String,
    val after: String,
) {
    val text: String get() = before + picked + after
}
