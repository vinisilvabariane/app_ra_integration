package com.raintegration.di

import com.raintegration.core.data.contract.IProgressStore
import com.raintegration.core.data.store.PrefsProgressStore
import com.raintegration.core.domain.contract.ICompleteLessonUseCase
import com.raintegration.core.domain.contract.ILoadProgressUseCase
import com.raintegration.core.domain.usecase.CompleteLessonUseCase
import com.raintegration.core.domain.usecase.LoadProgressUseCase
import android.content.Context

class AppContainer(context: Context) {
    private val progressStore: IProgressStore = PrefsProgressStore(context)
    val loadProgress: ILoadProgressUseCase = LoadProgressUseCase(progressStore)
    val completeLesson: ICompleteLessonUseCase = CompleteLessonUseCase(progressStore)
}
