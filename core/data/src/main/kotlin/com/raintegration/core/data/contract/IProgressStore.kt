package com.raintegration.core.data.contract

import com.raintegration.core.data.model.LearningProgress

interface IProgressStore {
    fun read(): LearningProgress

    fun write(progress: LearningProgress)
}
