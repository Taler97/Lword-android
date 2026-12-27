package com.retain.word.core.state

/** Only the reviewed state of A1 Today: the day has not been started yet. */
data class TodayNotStartedUiState(
    val dateLabel: String,
    val weekdayLabel: String,
    /** Budget per round. Actual task counts exist only after study/enter. */
    val roundLimit: Int,
    val killListCount: Int,
    val streak: Streak,
    val readingBook: ReadingBook,
)

data class Streak(
    val days: Int,
    val longestDays: Int,
    val studiedToday: Boolean,
    /** Only when daily activity is known. The streak endpoint supplies no history. */
    val lastSevenDays: List<Boolean> = emptyList(),
)

data class ReadingBook(
    val title: String,
    val learnedWords: Int,
    val totalWords: Int,
    val progressPercent: Int,
    val volumeNumber: String,
)
