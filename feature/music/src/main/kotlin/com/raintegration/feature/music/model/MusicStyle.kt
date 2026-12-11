package com.raintegration.feature.music.model

enum class MusicStyle(val label: String, val formula: String, val steps: List<ChordStep>) {
    POP("Pop", "I – V – vi – IV", listOf(ChordStep(0, ChordType.MAJOR), ChordStep(7, ChordType.MAJOR), ChordStep(9, ChordType.MINOR), ChordStep(5, ChordType.MAJOR))),
    ROCK("Rock", "I – IV – V", listOf(ChordStep(0, ChordType.POWER), ChordStep(5, ChordType.POWER), ChordStep(7, ChordType.POWER))),
    BLUES("Blues", "I7 – IV7 – V7", listOf(ChordStep(0, ChordType.DOM7), ChordStep(5, ChordType.DOM7), ChordStep(7, ChordType.DOM7))),
    SERTANEJO("Sertanejo", "vi – IV – I – V", listOf(ChordStep(9, ChordType.MINOR), ChordStep(5, ChordType.MAJOR), ChordStep(0, ChordType.MAJOR), ChordStep(7, ChordType.MAJOR))),
    SAMBA("Samba", "I – VI7 – ii – V7", listOf(ChordStep(0, ChordType.MAJOR), ChordStep(9, ChordType.DOM7), ChordStep(2, ChordType.MINOR), ChordStep(7, ChordType.DOM7))),
    BOSSA("Bossa nova", "ii7 – V7 – I7M – VI7", listOf(ChordStep(2, ChordType.MIN7), ChordStep(7, ChordType.DOM7), ChordStep(0, ChordType.MAJ7), ChordStep(9, ChordType.DOM7))),
    FORRO("Forró / baião", "I – ♭VII – IV – V7", listOf(ChordStep(0, ChordType.MAJOR), ChordStep(10, ChordType.MAJOR), ChordStep(5, ChordType.MAJOR), ChordStep(7, ChordType.DOM7))),
    JAZZ("Jazz", "ii7 – V7 – I7M", listOf(ChordStep(2, ChordType.MIN7), ChordStep(7, ChordType.DOM7), ChordStep(0, ChordType.MAJ7))),
    REGGAE("Reggae", "I – IV – V – IV", listOf(ChordStep(0, ChordType.MAJOR), ChordStep(5, ChordType.MAJOR), ChordStep(7, ChordType.MAJOR), ChordStep(5, ChordType.MAJOR))),
}
