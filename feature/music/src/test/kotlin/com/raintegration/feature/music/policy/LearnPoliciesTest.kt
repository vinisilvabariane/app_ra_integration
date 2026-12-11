package com.raintegration.feature.music.policy

import com.raintegration.feature.music.model.Lesson
import com.raintegration.feature.music.model.LessonRun
import com.raintegration.feature.music.model.QuizVisual
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearnPoliciesTest {
    @Test
    fun cagedShapesMatchTheOpenChords() {
        assertEquals(listOf(-1, 3, 2, 0, 1, 0), CagedPolicy.shape(0, "C").shape.frets)
        assertEquals(listOf(-1, 0, 2, 2, 2, 0), CagedPolicy.shape(9, "A").shape.frets)
        assertEquals(listOf(3, 2, 0, 0, 0, 3), CagedPolicy.shape(7, "G").shape.frets)
        assertEquals(listOf(0, 2, 2, 1, 0, 0), CagedPolicy.shape(4, "E").shape.frets)
        assertEquals(listOf(-1, -1, 0, 2, 3, 2), CagedPolicy.shape(2, "D").shape.frets)
        assertEquals(listOf(5, 7, 7, 6, 5, 5), CagedPolicy.shape(9, "E").shape.frets)
    }

    @Test
    fun cagedShapesAlwaysSpellTheMajorChord() {
        for (root in 0 until 12) {
            val shapes = CagedPolicy.shapes(root)
            assertEquals(5, shapes.size)
            shapes.forEach { caged ->
                val pcs = caged.shape.midis.map { TheoryPolicy.pc(it) }.toSet()
                assertEquals("root $root ${caged.letter}", setOf(TheoryPolicy.pc(root), TheoryPolicy.pc(root + 4), TheoryPolicy.pc(root + 7)), pcs)
                assertTrue(caged.shape.frets.all { it in -1..15 })
            }
        }
        assertEquals("A", CagedPolicy.next("C"))
        assertEquals("C", CagedPolicy.next("D"))
    }

    @Test
    fun everyLessonMakesValidQuestions() {
        val random = Random(7)
        Lesson.entries.forEach { lesson ->
            repeat(20) {
                val questions = QuizPolicy.questions(lesson, random)
                assertEquals(lesson.name, LessonPolicy.size(lesson), questions.size)
                questions.forEach { question ->
                    assertTrue("${lesson.name}: ${question.prompt}", question.options.size >= if (question.listens) 1 else 2)
                    assertEquals("${lesson.name}: ${question.options}", question.options.size, question.options.toSet().size)
                    assertTrue(question.answer in question.options.indices)
                    val visual = question.visual
                    if (visual is QuizVisual.Spot) assertTrue(visual.fret >= 0)
                }
            }
        }
    }

    @Test
    fun lessonRunScoresStarsAndEndsOnLastHeart() {
        val questions = QuizPolicy.questions(Lesson.NOTE_NAMES, Random(1), 2)
        var run = LessonRun(Lesson.NOTE_NAMES, questions, hearts = LessonPolicy.HEARTS)
        run = LessonPolicy.check(LessonPolicy.pick(run, run.question.answer))
        assertTrue(run.correct)
        run = LessonPolicy.advance(run)
        assertEquals(1, run.index)
        run = LessonPolicy.check(LessonPolicy.pick(run, (run.question.answer + 1) % run.question.options.size))
        assertEquals(LessonPolicy.HEARTS - 1, run.hearts)
        run = LessonPolicy.advance(run)
        assertTrue(run.done)
        assertEquals(2, run.stars)
        assertEquals(LessonPolicy.xp(2), run.xp)

        var dying = LessonRun(Lesson.NOTE_NAMES, questions, hearts = 1)
        dying = LessonPolicy.advance(LessonPolicy.check(LessonPolicy.pick(dying, (dying.question.answer + 1) % dying.question.options.size)))
        assertTrue(dying.failed)
    }

    @Test
    fun lessonsUnlockInOrder() {
        assertTrue(LessonPolicy.unlocked(Lesson.NOTE_NAMES, emptyMap()))
        assertFalse(LessonPolicy.unlocked(Lesson.SHARPS, emptyMap()))
        assertTrue(LessonPolicy.unlocked(Lesson.SHARPS, mapOf("NOTE_NAMES" to 1)))
        assertEquals(Lesson.SHARPS, LessonPolicy.current(mapOf("NOTE_NAMES" to 3)))
        assertEquals(0L, LessonPolicy.day(3_600_000L, 0))
        assertEquals(1L, LessonPolicy.day(86_400_000L + 10, 0))
    }
}
