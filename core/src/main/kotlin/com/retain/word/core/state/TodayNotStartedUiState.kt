package com.retain.word.core.state

/** Only the reviewed state of A1 Today: the day has not been started yet. */
data class TodayNotStartedUiState(
    val dateLabel: String,
    val weekdayLabel: String,
    val planWordCount: Int,
    val completedWordCount: Int,
    val killListCount: Int,
    val streak: Streak,
    val readingBook: ReadingBook,
) {
    val progressFraction: Float
        get() = if (planWordCount <= 0) 0f else (completedWordCount.toFloat() / planWordCount).coerceIn(0f, 1f)
}

data class Streak(
    val days: Int,
    val longestDays: Int,
    val studiedToday: Boolean,
    val lastSevenDays: List<Boolean>,
)

data class ReadingBook(
    val title: String,
    val learnedWords: Int,
    val totalWords: Int,
    val progressPercent: Int,
    val volumeNumber: String,
)
