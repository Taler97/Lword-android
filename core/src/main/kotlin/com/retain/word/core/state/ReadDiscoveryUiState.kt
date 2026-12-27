package com.retain.word.core.state

import java.util.Locale

/** Both the label and bar use the same server ratio. A missing rate is distinct from zero. */
data class NewWordRate(val fraction: Float?) {
    init {
        require(fraction == null || fraction in 0f..1f)
    }

    val label = fraction?.let { String.format(Locale.ROOT, "%.1f%%", it * 100f) } ?: "—"
}

enum class ReadSort(val label: String) { Recommended("推荐"), Latest("最新") }

enum class ReadDifficulty(val label: String) {
    All("全部"),
    Easy("轻松"),
    Medium("适中"),
    Challenging("有挑战"),
    Hard("难"),
}

data class RecommendedArticle(
    val title: String,
    val author: String?,
    val licence: String?,
    val difficulty: ReadDifficulty?,
    val wordCount: Int,
    val newWordCount: Int,
    val minutes: Int,
    val newWordRate: NewWordRate,
    val hasCanvas: Boolean,
) {
    val byline = listOfNotNull(author, licence).filter { it.isNotBlank() }.joinToString(" · ")
}

data class ReadArticleSummary(
    val order: Int,
    val title: String,
    val wordCount: Int,
    val minutes: Int,
    val difficulty: ReadDifficulty?,
    val newWordRate: NewWordRate,
    val hasCanvas: Boolean,
)

data class ReadDiscoveryUiState(
    val totalArticles: Int,
    val page: Int = 1,
    val totalPages: Int,
    val sort: ReadSort = ReadSort.Recommended,
    val difficulty: ReadDifficulty = ReadDifficulty.All,
    val recommended: RecommendedArticle,
    val articles: List<ReadArticleSummary>,
) {
    val canGoPrevious: Boolean get() = page > 1
    val canGoNext: Boolean get() = page < totalPages
}
