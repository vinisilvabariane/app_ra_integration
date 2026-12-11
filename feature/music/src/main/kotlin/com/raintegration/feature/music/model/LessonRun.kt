package com.raintegration.feature.music.model

data class LessonRun(
    val lesson: Lesson,
    val questions: List<QuizQuestion>,
    val index: Int = 0,
    val picked: Int? = null,
    val checked: Boolean = false,
    val skipped: Boolean = false,
    val hearts: Int,
    val mistakes: Int = 0,
    val played: Int = 0,
    val done: Boolean = false,
    val failed: Boolean = false,
    val stars: Int = 0,
    val xp: Int = 0,
) {
    val question: QuizQuestion get() = questions[index.coerceIn(0, questions.lastIndex)]
    val correct: Boolean get() = picked == question.answer
}
