package com.raintegration.feature.music.model

enum class TrainerRange(val label: String, val low: Int, val high: Int) {
    LOW_VOICE("Voz grave", 45, 57),
    HIGH_VOICE("Voz aguda", 57, 69),
    GUITAR("Violão", 40, 64),
}
