package com.raintegration.feature.music.helper

import com.raintegration.feature.music.model.HapticPulse
import com.raintegration.feature.music.policy.HapticPolicy
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

internal class HapticPlayer(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    val available: Boolean get() = vibrator?.hasVibrator() == true

    fun play(pulse: HapticPulse) {
        val target = vibrator ?: return
        val timings = HapticPolicy.timings(pulse)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                target.vibrate(VibrationEffect.createWaveform(timings, -1))
            } else {
                @Suppress("DEPRECATION")
                target.vibrate(timings, -1)
            }
        }
    }

    fun stop() {
        runCatching { vibrator?.cancel() }
    }
}
