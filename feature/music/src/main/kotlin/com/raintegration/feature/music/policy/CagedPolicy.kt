package com.raintegration.feature.music.policy

import com.raintegration.feature.music.model.CagedShape
import com.raintegration.feature.music.model.ChordShape
import com.raintegration.feature.music.model.Instrument

internal object CagedPolicy {
    val ORDER = listOf("C", "A", "G", "E", "D")
    private val templates = listOf(
        Triple("C", 1, listOf(null, 0, -1, -3, -2, -3)),
        Triple("A", 1, listOf(null, 0, 2, 2, 2, 0)),
        Triple("G", 0, listOf(0, -1, -3, -3, -3, 0)),
        Triple("E", 0, listOf(0, 2, 2, 1, 0, 0)),
        Triple("D", 2, listOf(null, null, 0, 2, 3, 2)),
    )

    fun shapes(root: Int): List<CagedShape> = ORDER.map { shape(root, it) }.sortedBy { position(it) }

    fun shape(root: Int, letter: String): CagedShape {
        val strings = Instrument.GUITAR.strings
        val (_, rootString, offsets) = templates.first { it.first == letter }
        val lowest = offsets.filterNotNull().min()
        var fret = TheoryPolicy.pc(root - strings[rootString])
        if (fret + lowest < 0) fret += 12
        val frets = offsets.map { if (it == null) -1 else fret + it }
        val midis = frets.mapIndexedNotNull { index, value -> if (value < 0) null else strings[index] + value }
        return CagedShape(letter, ChordShape(frets, midis), rootString, fret)
    }

    fun next(letter: String): String = ORDER[(ORDER.indexOf(letter) + 1) % ORDER.size]

    fun stringLabel(string: Int): String = "${6 - string}ª corda"

    private fun position(shape: CagedShape): Int = shape.shape.frets.filter { it >= 0 }.minOrNull() ?: 0
}
