package com.retain.word.core.model

/** A word entry is reusable outside the study flow: nothing here assumes a position in today's list. */
data class WordDetail(
    val lemma: String,
    val pronunciations: List<Pronunciation>,
    val frequencyStars: Int?,
    val frequencyScale: Int,
    val facts: List<String>,
    val meanings: List<WordMeaning>,
    val examples: List<WordExample>,
    val forms: List<WordForm>,
    val root: WordRoot?,
    val relations: List<RelationGroup>,
)

data class Pronunciation(val accent: String, val ipa: String)

data class WordMeaning(val partOfSpeech: String, val chinese: String, val english: String)

data class WordExample(
    val before: String,
    val hit: String,
    val after: String,
    val translation: String,
) {
    val english: String get() = before + hit + after
}

data class WordForm(val word: String, val label: String)

data class WordRoot(val chip: String, val meaning: String, val origin: String)

data class RelationGroup(val label: String, val items: List<RelatedWord>)

data class RelatedWord(val word: String, val gloss: String)
