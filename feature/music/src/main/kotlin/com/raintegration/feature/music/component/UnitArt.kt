package com.raintegration.feature.music.component

import com.raintegration.feature.music.model.LearnUnit
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun UnitArt(unit: LearnUnit, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(56.dp)) {
        scale(size.minDimension / 48f, Offset.Zero) {
            val line = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val soft = color.copy(alpha = 0.45f)
            when (unit) {
                LearnUnit.BASICS -> {
                    listOf(Offset(12f, 36f), Offset(24f, 30f), Offset(36f, 22f)).forEachIndexed { index, head ->
                        drawOval(if (index == 2) color else soft, Offset(head.x - 5f, head.y - 3.8f), Size(10f, 7.6f))
                        drawLine(if (index == 2) color else soft, Offset(head.x + 4.5f, head.y), Offset(head.x + 4.5f, head.y - 18f), 2.6f, StrokeCap.Round)
                    }
                    drawLine(color, Offset(40.5f, 4f), Offset(46f, 9f), 2.6f, StrokeCap.Round)
                }
                LearnUnit.HANDS -> rotate(-35f, Offset(24f, 24f)) {
                    drawCircle(soft, 10f, Offset(24f, 34f))
                    drawCircle(soft, 7.5f, Offset(24f, 22.5f))
                    drawCircle(color, 3f, Offset(24f, 31f))
                    drawRoundRect(color, Offset(22f, 2f), Size(4f, 20f), CornerRadius(1.5f))
                    drawRoundRect(color, Offset(20.5f, 0f), Size(7f, 5f), CornerRadius(1.5f))
                }
                LearnUnit.EAR -> {
                    drawCircle(color, 4f, Offset(14f, 24f))
                    listOf(10f, 18f, 26f).forEachIndexed { index, radius ->
                        drawArc(
                            if (index == 0) color else soft,
                            -45f,
                            90f,
                            false,
                            Offset(14f - radius, 24f - radius),
                            Size(radius * 2, radius * 2),
                            style = line,
                        )
                    }
                }
                LearnUnit.RHYTHM -> {
                    val body = Path().apply {
                        moveTo(17f, 6f)
                        lineTo(31f, 6f)
                        lineTo(40f, 44f)
                        lineTo(8f, 44f)
                        close()
                    }
                    drawPath(body, soft)
                    drawLine(color, Offset(24f, 38f), Offset(34f, 10f), 3f, StrokeCap.Round)
                    drawCircle(color, 3.5f, Offset(31.5f, 17f))
                }
                LearnUnit.CHORDS -> {
                    for (string in 0 until 5) drawLine(soft, Offset(10f + string * 7f, 8f), Offset(10f + string * 7f, 42f), 2f)
                    for (fret in 0 until 5) drawLine(soft, Offset(10f, 8f + fret * 8.5f), Offset(38f, 8f + fret * 8.5f), if (fret == 0) 4f else 2f)
                    listOf(Offset(17f, 21f), Offset(24f, 29f), Offset(31f, 29f)).forEach { drawCircle(color, 3.6f, it) }
                }
                LearnUnit.SCALES -> {
                    for (step in 0 until 5) {
                        drawRoundRect(
                            if (step == 4) color else soft,
                            Offset(4f + step * 8.5f, 40f - step * 7.5f),
                            Size(7f, 4f + step * 7.5f),
                            CornerRadius(1.5f),
                        )
                    }
                }
                LearnUnit.MODES -> {
                    for (mode in 0 until 7) {
                        val angle = Math.toRadians(-90.0 + mode * 360.0 / 7)
                        drawCircle(
                            if (mode == 0) color else soft,
                            if (mode == 0) 5f else 4f,
                            Offset(24f + 16f * cos(angle).toFloat(), 24f + 16f * sin(angle).toFloat()),
                        )
                    }
                    drawCircle(color, 6f, Offset(24f, 24f), style = line)
                }
                LearnUnit.CAGED -> {
                    for (shape in 0 until 5) {
                        drawRoundRect(
                            if (shape == 2) color else soft,
                            Offset(3f + shape * 8f, 10f + (shape % 2) * 8f),
                            Size(10f, 22f),
                            CornerRadius(3f),
                            style = if (shape == 2) Stroke(3f) else Stroke(2f),
                        )
                    }
                }
                LearnUnit.HARMONY -> {
                    drawCircle(soft, 11f, Offset(17f, 28f))
                    drawCircle(soft, 11f, Offset(31f, 28f))
                    drawCircle(color, 11f, Offset(24f, 16f), style = line)
                }
            }
        }
    }
}
