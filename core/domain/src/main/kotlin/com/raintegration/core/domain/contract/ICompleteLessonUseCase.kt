package com.raintegration.core.domain.contract

import com.raintegration.core.data.model.LearningProgress

interface ICompleteLessonUseCase {
    fun execute(lessonId: String, stars: Int, xp: Int, today: Long): Result<LearningProgress>
}
