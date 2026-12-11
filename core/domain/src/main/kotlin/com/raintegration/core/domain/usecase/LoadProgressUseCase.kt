package com.raintegration.core.domain.usecase

import com.raintegration.core.data.contract.IProgressStore
import com.raintegration.core.data.model.LearningProgress
import com.raintegration.core.domain.contract.ILoadProgressUseCase
import com.raintegration.core.domain.error.ProgressErrors
import com.raintegration.core.domain.policy.StreakPolicy

class LoadProgressUseCase(private val store: IProgressStore) : ILoadProgressUseCase {
    override fun execute(today: Long): Result<LearningProgress> =
        runCatching { store.read() }
            .map { it.copy(streak = StreakPolicy.shown(it.streak, it.lastDay, today)) }
            .recoverCatching { throw IllegalStateException(ProgressErrors.LOAD_FAILED, it) }
}
