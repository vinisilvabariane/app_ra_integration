package com.raintegration.feature.music.model

data class QuizQuestion(
    val prompt: String,
    val options: List<String>,
    val answer: Int,
    val explain: String,
    val visual: QuizVisual = QuizVisual.None,
) {
    val listens: Boolean get() = visual is QuizVisual.Play || visual is QuizVisual.PlayNote
}
