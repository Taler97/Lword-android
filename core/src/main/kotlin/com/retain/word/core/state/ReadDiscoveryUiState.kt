package com.retain.word.core.state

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
    val author: String,
    val licence: String,
    val difficulty: ReadDifficulty,
    val wordCount: Int,
    val newWordCount: Int,
    val minutes: Int,
    val newWordRateFraction: Float,
    val newWordRateLabel: String,
)

data class ReadArticleSummary(
    val order: Int,
    val title: String,
    val wordCount: Int,
    val minutes: Int,
    val difficulty: ReadDifficulty,
    val newWordRateLabel: String,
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
