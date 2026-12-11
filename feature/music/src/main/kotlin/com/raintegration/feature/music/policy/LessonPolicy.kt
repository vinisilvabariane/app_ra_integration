package com.raintegration.feature.music.policy

import com.raintegration.feature.music.model.Lesson
import com.raintegration.feature.music.model.LessonRun

internal object LessonPolicy {
    const val QUESTIONS = 6
    const val PRACTICE_QUESTIONS = 4
    const val HEARTS = 3
    const val PLAY_BONUS = 3
    private const val DAY_MS = 86_400_000L

    fun size(lesson: Lesson): Int = if (lesson.practice) PRACTICE_QUESTIONS else QUESTIONS

    fun day(millis: Long, offsetMillis: Int): Long = Math.floorDiv(millis + offsetMillis, DAY_MS)

    fun stars(mistakes: Int): Int = when (mistakes) {
        0 -> 3
        1 -> 2
        else -> 1
    }

    fun xp(stars: Int, played: Int = 0): Int = 10 + stars * 2 + played * PLAY_BONUS

    fun unlocked(lesson: Lesson, stars: Map<String, Int>): Boolean {
        val previous = Lesson.entries.getOrNull(lesson.ordinal - 1) ?: return true
        return (stars[previous.name] ?: 0) > 0
    }

    fun current(stars: Map<String, Int>): Lesson? = Lesson.entries.firstOrNull { (stars[it.name] ?: 0) == 0 }

    fun pick(run: LessonRun, option: Int): LessonRun =
        if (run.checked || run.done || run.failed || run.question.listens) run else run.copy(picked = option)

    fun check(run: LessonRun): LessonRun {
        if (run.picked == null || run.checked) return run
        return if (run.correct) {
            run.copy(checked = true)
        } else {
            run.copy(checked = true, hearts = (run.hearts - 1).coerceAtLeast(0), mistakes = run.mistakes + 1)
        }
    }

    fun heard(run: LessonRun): LessonRun {
        if (!run.question.listens || run.checked || run.done || run.failed) return run
        return run.copy(picked = run.question.answer, checked = true, played = run.played + 1)
    }

    fun skip(run: LessonRun): LessonRun {
        if (!run.question.listens || run.checked || run.done || run.failed) return run
        return run.copy(picked = run.question.answer, checked = true, skipped = true)
    }

    fun advance(run: LessonRun): LessonRun = when {
        !run.checked -> run
        run.hearts == 0 -> run.copy(failed = true)
        run.index >= run.questions.lastIndex -> {
            val stars = stars(run.mistakes)
            run.copy(done = true, stars = stars, xp = xp(stars, run.played))
        }
        else -> run.copy(index = run.index + 1, picked = null, checked = false, skipped = false)
    }
}
