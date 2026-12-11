package com.raintegration.core.domain

import com.raintegration.core.data.contract.IProgressStore
import com.raintegration.core.data.mapper.StarsMapper
import com.raintegration.core.data.model.LearningProgress
import com.raintegration.core.domain.policy.StreakPolicy
import com.raintegration.core.domain.usecase.CompleteLessonUseCase
import com.raintegration.core.domain.usecase.LoadProgressUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressRulesTest {
    private class MemoryStore(var saved: LearningProgress = LearningProgress()) : IProgressStore {
        override fun read(): LearningProgress = saved

        override fun write(progress: LearningProgress) {
            saved = progress
        }
    }

    @Test
    fun streakGrowsOnConsecutiveDaysAndResetsAfterAGap() {
        assertEquals(1, StreakPolicy.after(0, -1, 100))
        assertEquals(4, StreakPolicy.after(3, 99, 100))
        assertEquals(3, StreakPolicy.after(3, 100, 100))
        assertEquals(1, StreakPolicy.after(7, 97, 100))
        assertEquals(0, StreakPolicy.shown(7, 97, 100))
        assertEquals(7, StreakPolicy.shown(7, 99, 100))
    }

    @Test
    fun completingKeepsBestStarsAndAddsXp() {
        val store = MemoryStore()
        val use = CompleteLessonUseCase(store)
        use.execute("NOTE_NAMES", 3, 16, 10).getOrThrow()
        val after = use.execute("NOTE_NAMES", 1, 12, 11).getOrThrow()
        assertEquals(3, after.stars["NOTE_NAMES"])
        assertEquals(28, after.xp)
        assertEquals(2, after.streak)
        assertEquals(after, LoadProgressUseCase(store).execute(11).getOrThrow())
    }

    @Test
    fun failuresComeBackAsResult() {
        val broken = object : IProgressStore {
            override fun read(): LearningProgress = error("disk")

            override fun write(progress: LearningProgress) = Unit
        }
        assertTrue(LoadProgressUseCase(broken).execute(1).isFailure)
        assertTrue(CompleteLessonUseCase(broken).execute("X", 1, 1, 1).isFailure)
    }

    @Test
    fun starsRoundTrip() {
        val stars = mapOf("A" to 3, "B" to 1)
        assertEquals(stars, StarsMapper.decode(StarsMapper.encode(stars)))
        assertEquals(emptyMap<String, Int>(), StarsMapper.decode(""))
    }
}
