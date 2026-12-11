package com.raintegration.feature.music.helper

import com.raintegration.feature.music.model.TrainerRange
import com.raintegration.feature.music.policy.NotePolicy
import com.raintegration.feature.music.policy.TrainerPolicy
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.random.Random

internal class TrainerSession(private val random: Random = Random.Default) {
    private val values = ArrayDeque<Float?>()
    private var holdMs = 0L
    private var lastMs = Long.MIN_VALUE
    private var doneAtMs = Long.MIN_VALUE
    private var mutedUntilMs = Long.MIN_VALUE

    var target by mutableIntStateOf(57)
        private set

    var cents by mutableStateOf<Float?>(null)
        private set

    var progress by mutableFloatStateOf(0f)
        private set

    var done by mutableStateOf(false)
        private set

    var streak by mutableIntStateOf(0)
        private set

    var best by mutableIntStateOf(0)
        private set

    var hits by mutableIntStateOf(0)
        private set

    var tick by mutableLongStateOf(0L)
        private set

    val trail: List<Float?> get() = values

    fun start(range: TrainerRange) {
        target = TrainerPolicy.next(range, null, random)
        round()
    }

    fun skip(range: TrainerRange) {
        streak = 0
        target = TrainerPolicy.next(range, target, random)
        round()
    }

    fun mute(untilMs: Long) {
        mutedUntilMs = untilMs
        holdMs = 0L
    }

    fun read(hz: Float?, nowMs: Long, range: TrainerRange): Boolean {
        val step = if (lastMs == Long.MIN_VALUE) 0L else (nowMs - lastMs).coerceIn(0L, TrainerPolicy.MAX_STEP_MS)
        lastMs = nowMs
        tick = nowMs
        if (done) {
            push(null)
            if (nowMs - doneAtMs >= TrainerPolicy.NEXT_AFTER_MS) {
                target = TrainerPolicy.next(range, target, random)
                round()
            }
            return false
        }
        val heard = if (nowMs < mutedUntilMs) null else hz
        val value = heard?.let { NotePolicy.folded(it, target) }
        cents = value
        push(value)
        holdMs = if (value != null && TrainerPolicy.onPitch(value)) holdMs + step else (holdMs - step * 2).coerceAtLeast(0L)
        progress = (holdMs.toFloat() / TrainerPolicy.HOLD_MS).coerceIn(0f, 1f)
        if (holdMs < TrainerPolicy.HOLD_MS) return false
        done = true
        doneAtMs = nowMs
        hits++
        streak++
        best = maxOf(best, streak)
        return true
    }

    private fun round() {
        values.clear()
        holdMs = 0L
        progress = 0f
        cents = null
        done = false
    }

    private fun push(value: Float?) {
        values.addLast(value)
        while (values.size > TrainerPolicy.TRAIL_SIZE) values.removeFirst()
    }
}
