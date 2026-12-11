package com.raintegration.core.domain.usecase

import com.raintegration.core.data.contract.IProgressStore
import com.raintegration.core.data.model.LearningProgress
import com.raintegration.core.domain.contract.ICompleteLessonUseCase
import com.raintegration.core.domain.error.ProgressErrors
import com.raintegration.core.domain.policy.StreakPolicy

class CompleteLessonUseCase(private val store: IProgressStore) : ICompleteLessonUseCase {
    override fun execute(lessonId: String, stars: Int, xp: Int, today: Long): Result<LearningProgress> =
        runCatching {
            val current = store.read()
            val best = maxOf(current.stars[lessonId] ?: 0, stars.coerceIn(0, 3))
            val next = LearningProgress(
                xp = current.xp + xp.coerceAtLeast(0),
                streak = StreakPolicy.after(current.streak, current.lastDay, today),
                lastDay = today,
                stars = current.stars + (lessonId to best),
            )
            store.write(next)
            next
        }.recoverCatching { throw IllegalStateException(ProgressErrors.SAVE_FAILED, it) }
}
