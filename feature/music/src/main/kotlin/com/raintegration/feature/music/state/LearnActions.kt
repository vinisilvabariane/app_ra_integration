package com.raintegration.feature.music.state

import com.raintegration.feature.music.model.Lesson

data class LearnActions(
    val onOpen: (Lesson) -> Unit,
    val onPick: (Int) -> Unit,
    val onCheck: () -> Unit,
    val onHeard: () -> Unit,
    val onSkip: () -> Unit,
    val onContinue: () -> Unit,
    val onRetry: () -> Unit,
    val onClose: () -> Unit,
)
