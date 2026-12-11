package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.state.LearnGlyphKind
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun LearnGlyph(kind: LearnGlyphKind, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(20.dp)) {
        scale(size.minDimension / 24f, Offset.Zero) {
            val line = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            when (kind) {
                LearnGlyphKind.FLAME -> {
                    val flame = Path().apply {
                        moveTo(12f, 2f)
                        cubicTo(14f, 7f, 19.5f, 9f, 19.5f, 15f)
                        cubicTo(19.5f, 19.4f, 16.2f, 22f, 12f, 22f)
                        cubicTo(7.8f, 22f, 4.5f, 19.4f, 4.5f, 15f)
                        cubicTo(4.5f, 11.5f, 7f, 10f, 8.5f, 6.5f)
                        cubicTo(9.5f, 9f, 10.5f, 10f, 11.5f, 10.5f)
                        cubicTo(11f, 7f, 11.2f, 4.5f, 12f, 2f)
                        close()
                    }
                    drawPath(flame, color)
                    val core = Path().apply {
                        moveTo(12f, 13f)
                        cubicTo(13.5f, 15f, 15.5f, 16f, 15.5f, 18f)
                        cubicTo(15.5f, 20f, 14f, 21f, 12f, 21f)
                        cubicTo(10f, 21f, 8.5f, 20f, 8.5f, 18f)
                        cubicTo(8.5f, 16f, 10.5f, 15f, 12f, 13f)
                        close()
                    }
                    drawPath(core, RaColors.White.copy(alpha = 0.45f))
                }
                LearnGlyphKind.STAR -> {
                    val star = Path()
                    for (point in 0 until 10) {
                        val radius = if (point % 2 == 0) 10.5f else 4.6f
                        val angle = Math.toRadians(-90.0 + point * 36.0)
                        val x = 12f + radius * cos(angle).toFloat()
                        val y = 12.8f + radius * sin(angle).toFloat()
                        if (point == 0) star.moveTo(x, y) else star.lineTo(x, y)
                    }
                    star.close()
                    drawPath(star, color)
                }
                LearnGlyphKind.HEART -> {
                    val heart = Path().apply {
                        moveTo(12f, 21f)
                        cubicTo(4f, 15.5f, 2f, 11.5f, 2f, 8.2f)
                        cubicTo(2f, 5.2f, 4.4f, 3f, 7.2f, 3f)
                        cubicTo(9.2f, 3f, 11f, 4.3f, 12f, 6.2f)
                        cubicTo(13f, 4.3f, 14.8f, 3f, 16.8f, 3f)
                        cubicTo(19.6f, 3f, 22f, 5.2f, 22f, 8.2f)
                        cubicTo(22f, 11.5f, 20f, 15.5f, 12f, 21f)
                        close()
                    }
                    drawPath(heart, color)
                }
                LearnGlyphKind.LOCK -> {
                    drawArc(color, 180f, 180f, false, Offset(7.5f, 4f), Size(9f, 11f), style = line)
                    drawLine(color, Offset(7.5f, 9.5f), Offset(7.5f, 11.5f), 2.6f)
                    drawLine(color, Offset(16.5f, 9.5f), Offset(16.5f, 11.5f), 2.6f)
                    drawRoundRect(color, Offset(4.5f, 11f), Size(15f, 10.5f), CornerRadius(2.5f))
                }
                LearnGlyphKind.CHECK -> {
                    val tick = Path().apply {
                        moveTo(4.5f, 12.5f)
                        lineTo(9.5f, 17.5f)
                        lineTo(19.5f, 6.5f)
                    }
                    drawPath(tick, color, style = Stroke(width = 3.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                LearnGlyphKind.CLOSE -> {
                    drawLine(color, Offset(5f, 5f), Offset(19f, 19f), 3f, StrokeCap.Round)
                    drawLine(color, Offset(19f, 5f), Offset(5f, 19f), 3f, StrokeCap.Round)
                }
                LearnGlyphKind.SOUND -> {
                    val speaker = Path().apply {
                        moveTo(3f, 9f)
                        lineTo(7f, 9f)
                        lineTo(12f, 4.5f)
                        lineTo(12f, 19.5f)
                        lineTo(7f, 15f)
                        lineTo(3f, 15f)
                        close()
                    }
                    drawPath(speaker, color)
                    drawArc(color, -50f, 100f, false, Offset(10f, 8f), Size(8f, 8f), style = line)
                    drawArc(color, -50f, 100f, false, Offset(9f, 4f), Size(14f, 16f), style = line)
                }
                LearnGlyphKind.BOLT -> {
                    val bolt = Path().apply {
                        moveTo(13.5f, 2f)
                        lineTo(4.5f, 13.5f)
                        lineTo(11f, 13.5f)
                        lineTo(10f, 22f)
                        lineTo(19.5f, 9.5f)
                        lineTo(13f, 9.5f)
                        close()
                    }
                    drawPath(bolt, color)
                }
                LearnGlyphKind.MIC -> {
                    drawRoundRect(color, Offset(8.5f, 2.5f), Size(7f, 12.5f), CornerRadius(3.5f))
                    drawArc(color, 0f, 180f, false, Offset(5f, 6.5f), Size(14f, 12f), style = line)
                    drawLine(color, Offset(12f, 18.5f), Offset(12f, 21.5f), 2.6f, StrokeCap.Round)
                    drawLine(color, Offset(8.5f, 21.5f), Offset(15.5f, 21.5f), 2.6f, StrokeCap.Round)
                }
                LearnGlyphKind.VIBRATE -> {
                    drawRoundRect(color, Offset(8f, 3f), Size(8f, 18f), CornerRadius(2f), style = line)
                    drawLine(color, Offset(4.5f, 8f), Offset(4.5f, 16f), 2.2f, StrokeCap.Round)
                    drawLine(color, Offset(19.5f, 8f), Offset(19.5f, 16f), 2.2f, StrokeCap.Round)
                    drawLine(color, Offset(1.5f, 10f), Offset(1.5f, 14f), 2.2f, StrokeCap.Round)
                    drawLine(color, Offset(22.5f, 10f), Offset(22.5f, 14f), 2.2f, StrokeCap.Round)
                }
                LearnGlyphKind.TROPHY -> {
                    val cup = Path().apply {
                        moveTo(6.5f, 3f)
                        lineTo(17.5f, 3f)
                        lineTo(17.5f, 9f)
                        cubicTo(17.5f, 12.5f, 15f, 15f, 12f, 15f)
                        cubicTo(9f, 15f, 6.5f, 12.5f, 6.5f, 9f)
                        close()
                    }
                    drawPath(cup, color)
                    drawArc(color, 90f, 180f, false, Offset(2.5f, 4.5f), Size(6f, 6.5f), style = line)
                    drawArc(color, -90f, 180f, false, Offset(15.5f, 4.5f), Size(6f, 6.5f), style = line)
                    drawRect(color, Offset(10.8f, 14.5f), Size(2.4f, 4f))
                    drawRoundRect(color, Offset(7f, 18.5f), Size(10f, 3f), CornerRadius(1.2f))
                }
                LearnGlyphKind.BACK -> {
                    val arrow = Path().apply {
                        moveTo(15f, 4.5f)
                        lineTo(7.5f, 12f)
                        lineTo(15f, 19.5f)
                    }
                    drawPath(arrow, color, style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
}
