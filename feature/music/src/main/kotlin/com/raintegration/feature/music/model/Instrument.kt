package com.raintegration.feature.music.model

enum class Instrument(val label: String, val strings: List<Int>) {
    CHROMATIC("Cromático", emptyList()),
    GUITAR("Violão", listOf(40, 45, 50, 55, 59, 64)),
    UKULELE("Ukulele", listOf(67, 60, 64, 69)),
    CAVAQUINHO("Cavaquinho", listOf(62, 67, 71, 74)),
    BASS("Baixo", listOf(28, 33, 38, 43)),
    VIOLIN("Violino", listOf(55, 62, 69, 76)),
}
