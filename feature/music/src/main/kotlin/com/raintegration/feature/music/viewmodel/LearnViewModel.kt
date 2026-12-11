package com.raintegration.feature.music.viewmodel

import com.raintegration.core.domain.contract.ICompleteLessonUseCase
import com.raintegration.core.domain.contract.ILoadProgressUseCase
import com.raintegration.feature.music.model.Lesson
import com.raintegration.feature.music.model.LessonRun
import com.raintegration.feature.music.policy.LessonPolicy
import com.raintegration.feature.music.policy.QuizPolicy
import com.raintegration.feature.music.state.LearnActions
import com.raintegration.feature.music.state.LearnUiState
import androidx.lifecycle.ViewModel
import java.util.TimeZone
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LearnViewModel(
    private val loadProgress: ILoadProgressUseCase,
    private val completeLesson: ICompleteLessonUseCase,
) : ViewModel() {
    private val mutable = MutableStateFlow(LearnUiState())
    val state: StateFlow<LearnUiState> = mutable.asStateFlow()

    val actions = LearnActions(
        onOpen = ::onOpen,
        onPick = ::onPick,
        onCheck = ::onCheck,
        onHeard = ::onHeard,
        onSkip = ::onSkip,
        onContinue = ::onContinue,
        onRetry = ::onRetry,
        onClose = ::onClose,
    )

    init {
        loadProgress.execute(today())
            .onSuccess { progress -> mutable.update { it.copy(progress = progress, failure = null) } }
            .onFailure { error -> mutable.update { it.copy(failure = error.message) } }
    }

    fun onOpen(lesson: Lesson) = mutable.update {
        it.copy(run = LessonRun(lesson, QuizPolicy.questions(lesson, Random.Default), hearts = LessonPolicy.HEARTS))
    }

    fun onPick(option: Int) = mutable.update { state -> state.copy(run = state.run?.let { LessonPolicy.pick(it, option) }) }

    fun onCheck() = mutable.update { state -> state.copy(run = state.run?.let(LessonPolicy::check)) }

    fun onHeard() = mutable.update { state -> state.copy(run = state.run?.let(LessonPolicy::heard)) }

    fun onSkip() = mutable.update { state -> state.copy(run = state.run?.let(LessonPolicy::skip)) }

    fun onContinue() {
        val run = mutable.value.run ?: return
        if (run.done || run.failed) {
            onClose()
            return
        }
        val next = LessonPolicy.advance(run)
        mutable.update { it.copy(run = next) }
        if (next.done) {
            completeLesson.execute(next.lesson.name, next.stars, next.xp, today())
                .onSuccess { progress -> mutable.update { it.copy(progress = progress, failure = null) } }
                .onFailure { error -> mutable.update { it.copy(failure = error.message) } }
        }
    }

    fun onRetry() {
        val lesson = mutable.value.run?.lesson ?: return
        onOpen(lesson)
    }

    fun onClose() = mutable.update { it.copy(run = null) }

    private fun today(): Long {
        val now = System.currentTimeMillis()
        return LessonPolicy.day(now, TimeZone.getDefault().getOffset(now))
    }
}
