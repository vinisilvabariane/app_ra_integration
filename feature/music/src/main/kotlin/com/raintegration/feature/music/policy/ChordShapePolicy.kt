package com.raintegration.feature.music.policy

import com.raintegration.feature.music.model.Chord
import com.raintegration.feature.music.model.ChordShape
import kotlin.math.abs

internal object ChordShapePolicy {
    const val SPAN = 4
    const val MAX_FRET = 12
    const val DIAGRAM_FRETS = 5
    const val MAX_SHAPES = 4
    private const val OPEN_WINDOW = 4
    private const val MAX_FINGERS = 4

    fun shapes(strings: List<Int>, chord: Chord, limit: Int = MAX_SHAPES): List<ChordShape> {
        if (strings.isEmpty()) return emptyList()
        val tones = TheoryPolicy.chordNotes(chord).toSet()
        val required = chord.type.required.map { TheoryPolicy.pc(chord.root + it) }.toSet()
        val strictBass = strings.size >= 5
        val maxMutes = when {
            strings.size >= 6 -> 2
            strings.size == 5 -> 1
            else -> if (required.size >= strings.size) 0 else 1
        }
        val found = HashMap<List<Int>, Float>()
        for (start in 1..MAX_FRET - SPAN + 1) {
            val options = strings.map { open ->
                buildList {
                    add(-1)
                    if (start <= OPEN_WINDOW && TheoryPolicy.pc(open) in tones) add(0)
                    for (fret in start until start + SPAN) if (TheoryPolicy.pc(open + fret) in tones) add(fret)
                }
            }
            walk(options, 0, IntArray(strings.size)) { frets ->
                score(strings, frets, chord.root, required, strictBass, maxMutes)?.let { value ->
                    val key = frets.toList()
                    if (value < (found[key] ?: Float.MAX_VALUE)) found[key] = value
                }
            }
        }
        val ranked = found.entries.sortedBy { it.value }.map { it.key }
        val chosen = mutableListOf<List<Int>>()
        for (frets in ranked) {
            if (chosen.size >= limit) break
            val position = position(frets)
            if (chosen.none { abs(position(it) - position) < 2 }) chosen.add(frets)
        }
        return chosen
            .sortedBy { position(it) }
            .map { frets -> ChordShape(frets, frets.mapIndexedNotNull { index, fret -> if (fret < 0) null else strings[index] + fret }) }
    }

    fun firstFret(shape: ChordShape): Int = if (shape.highest <= DIAGRAM_FRETS) 1 else shape.lowest

    fun tab(shape: ChordShape): String = shape.frets.joinToString(" ") { if (it < 0) "x" else it.toString() }

    private fun position(frets: List<Int>): Int = frets.filter { it > 0 }.minOrNull() ?: 0

    private fun walk(options: List<List<Int>>, index: Int, current: IntArray, visit: (IntArray) -> Unit) {
        if (index == options.size) {
            visit(current)
            return
        }
        for (fret in options[index]) {
            current[index] = fret
            walk(options, index + 1, current, visit)
        }
    }

    private fun score(
        strings: List<Int>,
        frets: IntArray,
        root: Int,
        required: Set<Int>,
        strictBass: Boolean,
        maxMutes: Int,
    ): Float? {
        val mutes = frets.count { it < 0 }
        if (mutes > maxMutes) return null
        val firstSounding = frets.indexOfFirst { it >= 0 }
        if (firstSounding < 0 || frets.drop(firstSounding).any { it < 0 }) return null
        val sounded = frets.indices.filter { frets[it] >= 0 }
        if (sounded.size < 2) return null
        val pcs = sounded.map { TheoryPolicy.pc(strings[it] + frets[it]) }
        if (!pcs.containsAll(required)) return null
        val pressed = frets.filter { it > 0 }
        val lowest = pressed.minOrNull() ?: 0
        val barre = pressed.count { it == lowest } > 1
        val fingers = if (barre) 1 + pressed.count { it > lowest } else pressed.size
        if (fingers > MAX_FINGERS) return null
        val bassIndex = sounded.minBy { strings[it] + frets[it] }
        val bassIsRoot = TheoryPolicy.pc(strings[bassIndex] + frets[bassIndex]) == TheoryPolicy.pc(root)
        if (strictBass && !bassIsRoot) return null
        val span = (pressed.maxOrNull() ?: 0) - lowest
        val opens = frets.count { it == 0 }
        var value = lowest * 1.2f + mutes * 2.5f + span * 0.8f + fingers * 0.4f - opens * 0.6f
        if (!bassIsRoot) value += 3f
        if (barre && lowest > 0) value += 1.5f
        return value
    }
}
