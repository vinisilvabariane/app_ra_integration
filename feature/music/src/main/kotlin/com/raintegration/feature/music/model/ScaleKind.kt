package com.raintegration.feature.music.model

enum class ScaleKind(val label: String, val family: String, val intervals: List<Int>, val mood: String) {
    IONIAN("Jônio", "Modos gregos", listOf(0, 2, 4, 5, 7, 9, 11), "A escala maior. Som alegre e resolvido: pop, sertanejo, hinos."),
    DORIAN("Dórico", "Modos gregos", listOf(0, 2, 3, 5, 7, 9, 10), "Menor com 6ª maior. Som de funk, soul, jazz e Santana."),
    PHRYGIAN("Frígio", "Modos gregos", listOf(0, 1, 3, 5, 7, 8, 10), "Menor com 2ª menor. Clima flamenco, árabe e metal."),
    LYDIAN("Lídio", "Modos gregos", listOf(0, 2, 4, 6, 7, 9, 11), "Maior com 4ª aumentada. Som de sonho, trilha de cinema."),
    MIXOLYDIAN("Mixolídio", "Modos gregos", listOf(0, 2, 4, 5, 7, 9, 10), "Maior com 7ª menor. Baião, forró, blues-rock."),
    AEOLIAN("Eólio", "Modos gregos", listOf(0, 2, 3, 5, 7, 8, 10), "A escala menor natural. Som triste e épico: rock, baladas."),
    LOCRIAN("Lócrio", "Modos gregos", listOf(0, 1, 3, 5, 6, 8, 10), "Menor com 5ª diminuta. Instável e tenso, usado em metal."),
    HARMONIC_MINOR("Menor harmônica", "Menores", listOf(0, 2, 3, 5, 7, 8, 11), "Menor com 7ª maior. Som clássico, cigano e neoclássico."),
    MELODIC_MINOR("Menor melódica", "Menores", listOf(0, 2, 3, 5, 7, 9, 11), "Menor com 6ª e 7ª maiores. Muito usada no jazz."),
    MAJOR_PENTATONIC("Pentatônica maior", "Pentatônicas", listOf(0, 2, 4, 7, 9), "Cinco notas sem tensão. Country, pop e solos melódicos."),
    MINOR_PENTATONIC("Pentatônica menor", "Pentatônicas", listOf(0, 3, 5, 7, 10), "A escala dos solos de rock e blues. A primeira a aprender."),
    BLUES("Blues", "Pentatônicas", listOf(0, 3, 5, 6, 7, 10), "Pentatônica menor com a blue note (♭5)."),
}
