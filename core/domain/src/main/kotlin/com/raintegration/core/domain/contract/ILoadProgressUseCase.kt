package com.raintegration.core.domain.contract

import com.raintegration.core.data.model.LearningProgress

interface ILoadProgressUseCase {
    fun execute(today: Long): Result<LearningProgress>
}
