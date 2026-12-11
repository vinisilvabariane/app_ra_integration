package com.raintegration.feature.music.model

data class ChordShape(val frets: List<Int>, val midis: List<Int>) {
    val fretted: List<Int> get() = frets.filter { it > 0 }
    val lowest: Int get() = fretted.minOrNull() ?: 0
    val highest: Int get() = fretted.maxOrNull() ?: 0
}
