package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.policy.MetronomePolicy
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos

@Composable
internal fun BeatPulse(beats: Int, beat: Long?, phase: Float, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().aspectRatio(1.45f)) {
        val current = beat?.let { (it % beats).toInt() }
        val flash = if (beat == null) 0f else (1f - phase * 3f).coerceIn(0f, 1f)
        val accent = current == 0
        val hit = if (accent) RaColors.Near else RaColors.AccentSoft
        val base = Offset(size.width / 2f, size.height * 0.80f)
        val tall = size.height * 0.66f
        val half = tall * 0.38f
        val top = half * 0.38f
        val body = Path().apply {
            moveTo(base.x - top, base.y - tall)
            lineTo(base.x + top, base.y - tall)
            lineTo(base.x + half, base.y)
            lineTo(base.x - half, base.y)
            close()
        }
        drawCircle(
            Brush.radialGradient(listOf(RaColors.AccentGlow, RaColors.AccentGlow.copy(alpha = 0f)), base.copy(y = base.y - tall / 2f), tall),
            radius = tall,
            center = base.copy(y = base.y - tall / 2f),
            alpha = 0.5f + 0.5f * flash,
        )
        drawPath(body, Brush.verticalGradient(listOf(RaColors.StageHigh, RaColors.StageRaised), base.y - tall, base.y))
        drawPath(body, RaColors.StageLine, style = Stroke(width = size.height * 0.012f))
        val scaleTop = base.y - tall * 0.9f
        repeat(6) { index ->
            val y = scaleTop + index * tall * 0.11f
            drawLine(RaColors.StageLine, Offset(base.x - top * 0.55f, y), Offset(base.x + top * 0.55f, y), size.height * 0.008f, StrokeCap.Round)
        }
        val swing = if (beat == null) 0f else (MetronomePolicy.SWING_DEGREES * cos(PI * (beat + phase))).toFloat()
        val pivot = Offset(base.x, base.y - tall * 0.12f)
        rotate(swing, pivot) {
            val tip = Offset(pivot.x, base.y - tall * 1.05f)
            drawLine(RaColors.StageText, pivot, tip, size.height * 0.018f, StrokeCap.Round)
            val weight = Size(tall * 0.13f, tall * 0.1f)
            drawRoundRect(
                Brush.verticalGradient(listOf(RaColors.AccentSoft, RaColors.Accent)),
                topLeft = Offset(pivot.x - weight.width / 2f, base.y - tall * 0.72f),
                size = weight,
                cornerRadius = CornerRadius(weight.height * 0.25f),
            )
        }
        drawCircle(RaColors.StageText, radius = size.height * 0.02f, center = pivot)
        val plinth = size.height * 0.06f
        drawRoundRect(
            RaColors.StageHigh,
            topLeft = Offset(base.x - half * 1.15f, base.y),
            size = Size(half * 2.3f, plinth),
            cornerRadius = CornerRadius(plinth / 2f),
        )
        val gap = size.width * 0.075f
        val start = base.x - gap * (beats - 1) / 2f
        val dotsY = size.height * 0.95f
        repeat(beats) { index ->
            val on = index == current
            val dot = Offset(start + index * gap, dotsY)
            val color = when {
                on && index == 0 -> RaColors.Near
                on -> RaColors.AccentSoft
                index == 0 -> RaColors.Near.copy(alpha = 0.35f)
                else -> RaColors.StageLine
            }
            val radius = size.height * (if (on) 0.028f + 0.012f * flash else 0.022f)
            if (on) drawCircle(hit, radius = radius * 2.2f, center = dot, alpha = 0.25f * flash)
            drawCircle(color, radius = radius, center = dot)
        }
    }
}
