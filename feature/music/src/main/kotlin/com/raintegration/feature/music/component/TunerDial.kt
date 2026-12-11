package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.policy.DialPolicy
import com.raintegration.feature.music.policy.NotePolicy
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun TunerDial(cents: Float?, modifier: Modifier = Modifier) {
    val heard = cents != null
    val shown = (cents ?: 0f).coerceIn(-DialPolicy.SPAN, DialPolicy.SPAN)
    val needle by animateFloatAsState(
        targetValue = shown,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessLow),
        label = "needle",
    )
    val tone = when {
        cents == null -> RaColors.StageMuted
        NotePolicy.inTune(cents) -> RaColors.Tune
        abs(cents) <= NotePolicy.CLOSE_CENTS -> RaColors.Near
        else -> RaColors.Far
    }
    val color by animateColorAsState(tone, label = "needleColor")
    val glow by animateFloatAsState(if (cents != null && NotePolicy.inTune(cents)) 1f else 0f, label = "glow")
    Canvas(modifier.fillMaxWidth().aspectRatio(1.7f)) {
        val center = Offset(size.width / 2f, size.height * 0.92f)
        val radius = minOf(size.width / 2f, size.height * 0.92f) * 0.9f
        val arcSize = Size(radius * 2f, radius * 2f)
        val topLeft = Offset(center.x - radius, center.y - radius)
        drawArc(
            color = RaColors.StageDeep,
            startAngle = DialPolicy.START,
            sweepAngle = DialPolicy.SWEEP,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = radius * 0.06f, cap = StrokeCap.Round),
        )
        val zone = NotePolicy.IN_TUNE_CENTS / DialPolicy.SPAN * DialPolicy.SWEEP / 2f
        drawArc(
            color = RaColors.Tune,
            startAngle = DialPolicy.START + DialPolicy.SWEEP / 2f - zone,
            sweepAngle = zone * 2f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = radius * 0.07f, cap = StrokeCap.Round),
        )
        var mark = -DialPolicy.SPAN
        while (mark <= DialPolicy.SPAN) {
            val major = mark.toInt() % 25 == 0
            val angle = Math.toRadians(DialPolicy.degrees(mark).toDouble())
            val outer = radius * 0.88f
            val inner = radius * (if (major) 0.74f else 0.81f)
            val reach = abs(mark - needle)
            val lit = if (heard) (1f - reach / 12f).coerceIn(0f, 1f) else 0f
            val zoneColor = when {
                abs(mark) <= NotePolicy.IN_TUNE_CENTS -> RaColors.Tune
                abs(mark) <= NotePolicy.CLOSE_CENTS -> RaColors.Near
                else -> RaColors.Far
            }
            drawLine(
                color = zoneColor.copy(alpha = (if (major) 0.55f else 0.3f) + 0.45f * lit),
                start = Offset(center.x + inner * cos(angle).toFloat(), center.y + inner * sin(angle).toFloat()),
                end = Offset(center.x + outer * cos(angle).toFloat(), center.y + outer * sin(angle).toFloat()),
                strokeWidth = if (major) radius * 0.016f else radius * 0.009f,
                cap = StrokeCap.Round,
            )
            mark += DialPolicy.TICK
        }
        if (glow > 0f) drawCircle(RaColors.TuneGlow, radius = radius * (0.18f + 0.1f * glow), center = center, alpha = glow)
        val angle = Math.toRadians(DialPolicy.degrees(needle).toDouble())
        val tip = Offset(center.x + radius * 0.84f * cos(angle).toFloat(), center.y + radius * 0.84f * sin(angle).toFloat())
        drawLine(
            color = color.copy(alpha = 0.25f),
            start = center,
            end = tip,
            strokeWidth = radius * 0.08f,
            cap = StrokeCap.Round,
            alpha = if (heard) 1f else 0f,
        )
        drawLine(
            color = color,
            start = center,
            end = tip,
            strokeWidth = radius * 0.03f,
            cap = StrokeCap.Round,
            alpha = if (heard) 1f else 0.45f,
        )
        drawCircle(color, radius = radius * 0.055f, center = center)
        drawCircle(RaColors.Stage, radius = radius * 0.025f, center = center)
    }
}

