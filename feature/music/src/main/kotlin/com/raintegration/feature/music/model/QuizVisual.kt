package com.raintegration.feature.music.model

sealed interface QuizVisual {
    data object None : QuizVisual

    data class Diagram(val shape: ChordShape, val strings: List<Int>, val root: Int) : QuizVisual

    data class Sound(val midis: List<Int>, val together: Boolean) : QuizVisual

    data class Spot(val strings: List<Int>, val string: Int, val fret: Int) : QuizVisual

    data class Play(val chord: Chord, val shape: ChordShape, val strings: List<Int>) : QuizVisual

    data class PlayNote(val midi: Int, val strings: List<Int>, val string: Int?, val sing: Boolean) : QuizVisual
}
