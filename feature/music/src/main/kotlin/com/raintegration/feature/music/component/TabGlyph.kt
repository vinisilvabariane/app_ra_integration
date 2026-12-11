package com.raintegration.feature.music.component

import com.raintegration.feature.music.state.MusicTab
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

@Composable
internal fun TabGlyph(tab: MusicTab, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(18.dp)) {
        scale(size.minDimension / 24f, Offset.Zero) {
            val line = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            when (tab) {
                MusicTab.TUNER -> {
                    drawArc(color, 200f, 140f, false, Offset(3f, 6f), Size(18f, 18f), style = line)
                    drawLine(color, Offset(12f, 15f), Offset(14.5f, 7.5f), 2.2f, StrokeCap.Round)
                    drawCircle(color, 2f, Offset(12f, 15f))
                }
                MusicTab.TRAINER -> {
                    drawCircle(color, 3.4f, Offset(7.5f, 18f))
                    drawCircle(color, 3.4f, Offset(17.5f, 16f))
                    drawLine(color, Offset(10.6f, 18f), Offset(10.6f, 5f), 2.2f, StrokeCap.Round)
                    drawLine(color, Offset(20.6f, 16f), Offset(20.6f, 3f), 2.2f, StrokeCap.Round)
                    drawLine(color, Offset(10.6f, 5f), Offset(20.6f, 3f), 2.6f, StrokeCap.Round)
                }
                MusicTab.LIBRARY -> {
                    drawRoundRect(color, Offset(4f, 3f), Size(16f, 18f), CornerRadius(2.5f), style = line)
                    drawLine(color, Offset(4f, 9f), Offset(20f, 9f), 1.6f)
                    drawLine(color, Offset(4f, 15f), Offset(20f, 15f), 1.6f)
                    drawLine(color, Offset(9.3f, 3f), Offset(9.3f, 21f), 1.6f)
                    drawLine(color, Offset(14.7f, 3f), Offset(14.7f, 21f), 1.6f)
                    drawCircle(color, 2.4f, Offset(9.3f, 12f))
                    drawCircle(color, 2.4f, Offset(14.7f, 18f))
                }
                MusicTab.LEARN -> {
                    val road = Path().apply {
                        moveTo(6f, 21f)
                        cubicTo(20f, 19f, 4f, 12f, 17f, 8f)
                    }
                    drawPath(road, color, style = Stroke(width = 2.2f, cap = StrokeCap.Round, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(2.5f, 3f))))
                    drawCircle(color, 2.6f, Offset(6f, 21f))
                    drawLine(color, Offset(17f, 9f), Offset(17f, 2f), 2.2f, StrokeCap.Round)
                    val flag = Path().apply {
                        moveTo(17f, 2f)
                        lineTo(23f, 4.2f)
                        lineTo(17f, 6.4f)
                        close()
                    }
                    drawPath(flag, color)
                }
                MusicTab.METRONOME -> {
                    val body = Path().apply {
                        moveTo(9f, 3f)
                        lineTo(15f, 3f)
                        lineTo(20f, 21f)
                        lineTo(4f, 21f)
                        close()
                    }
                    drawPath(body, color, style = line)
                    drawLine(color, Offset(12f, 17f), Offset(17f, 6f), 2.2f, StrokeCap.Round)
                }
            }
        }
    }
}
