package com.raintegration.feature.music.state

import com.raintegration.core.data.model.LearningProgress
import com.raintegration.feature.music.model.LessonRun

data class LearnUiState(
    val progress: LearningProgress = LearningProgress(),
    val run: LessonRun? = null,
    val failure: String? = null,
)
