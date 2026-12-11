package com.raintegration.feature.music.state

enum class MusicTab(val label: String, val subtitle: String, val listens: Boolean) {
    LEARN("Trilha", "Aprenda música uma lição por dia", false),
    LIBRARY("Estudo", "Acordes, escalas, modos gregos e CAGED", false),
    TRAINER("Treino", "Cante ou toque a nota alvo", true),
    TUNER("Afinador", "Toque uma corda e acerte a agulha", true),
    METRONOME("Metrônomo", "Tempo, compasso e pêndulo", false),
}
