package com.raintegration.feature.music.model

enum class ChordType(val symbol: String, val label: String, val intervals: List<Int>, val required: List<Int>) {
    MAJOR("", "Maior", listOf(0, 4, 7), listOf(0, 4)),
    MINOR("m", "Menor", listOf(0, 3, 7), listOf(0, 3)),
    DOM7("7", "Sétima", listOf(0, 4, 7, 10), listOf(0, 4, 10)),
    MAJ7("7M", "Sétima maior", listOf(0, 4, 7, 11), listOf(0, 4, 11)),
    MIN7("m7", "Menor com sétima", listOf(0, 3, 7, 10), listOf(0, 3, 10)),
    SIX("6", "Sexta", listOf(0, 4, 7, 9), listOf(0, 4, 9)),
    MIN6("m6", "Menor com sexta", listOf(0, 3, 7, 9), listOf(0, 3, 9)),
    SUS2("sus2", "Suspenso 2", listOf(0, 2, 7), listOf(0, 2, 7)),
    SUS4("sus4", "Suspenso 4", listOf(0, 5, 7), listOf(0, 5, 7)),
    ADD9("add9", "Com nona", listOf(0, 4, 7, 2), listOf(0, 4, 2)),
    NINE("9", "Nona", listOf(0, 4, 7, 10, 2), listOf(0, 4, 10, 2)),
    MIN7B5("m7(♭5)", "Meio diminuto", listOf(0, 3, 6, 10), listOf(0, 3, 6, 10)),
    DIM("°", "Diminuto", listOf(0, 3, 6), listOf(0, 3, 6)),
    DIM7("°7", "Diminuto com sétima", listOf(0, 3, 6, 9), listOf(0, 3, 6, 9)),
    AUG("+", "Aumentado", listOf(0, 4, 8), listOf(0, 4, 8)),
    POWER("5", "Power chord", listOf(0, 7), listOf(0, 7)),
}
