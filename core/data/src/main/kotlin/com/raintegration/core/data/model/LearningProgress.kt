package com.raintegration.core.data.model

data class LearningProgress(
    val xp: Int = 0,
    val streak: Int = 0,
    val lastDay: Long = -1,
    val stars: Map<String, Int> = emptyMap(),
)
