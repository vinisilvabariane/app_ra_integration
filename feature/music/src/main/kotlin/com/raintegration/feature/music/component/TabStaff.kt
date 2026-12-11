package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.policy.TheoryPolicy
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun TabStaff(columns: List<List<Int>>, strings: List<Int>, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val family = MaterialTheme.typography.labelSmall.fontFamily
    val lines = strings.size
    Canvas(
        modifier
            .fillMaxWidth()
            .height((lines * 20 + 20).dp)
            .clip(RoundedCornerShape(RaRadius.Lg))
            .background(RaColors.StageDeep),
    ) {
        val top = 10.dp.toPx()
        val gap = (size.height - top * 2f) / (lines - 1).coerceAtLeast(1)
        val left = 34.dp.toPx()
        val right = size.width - 14.dp.toPx()
        val labelStyle = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = RaColors.StageMuted)
        val fretStyle = TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = RaColors.StageText)
        for (line in 0 until lines) {
            val stringIndex = lines - 1 - line
            val y = top + gap * line
            drawLine(RaColors.StageLine, Offset(left, y), Offset(right, y), 1.dp.toPx())
            val name = measurer.measure(TheoryPolicy.noteName(strings[stringIndex]), labelStyle)
            drawText(name, topLeft = Offset(left - name.size.width - 10.dp.toPx(), y - name.size.height / 2f))
        }
        drawLine(RaColors.StageMuted, Offset(left, top), Offset(left, top + gap * (lines - 1)), 2.dp.toPx())
        drawLine(RaColors.StageMuted, Offset(right, top), Offset(right, top + gap * (lines - 1)), 2.dp.toPx())
        if (columns.isEmpty()) return@Canvas
        val step = (right - left) / (columns.size + 1)
        columns.forEachIndexed { column, frets ->
            val x = left + step * (column + 1)
            frets.forEachIndexed { stringIndex, fret ->
                val y = top + gap * (lines - 1 - stringIndex)
                val text = if (fret < 0) "x" else fret.toString()
                val layout = measurer.measure(text, if (fret < 0) fretStyle.copy(color = RaColors.Far) else fretStyle)
                val pad = 3.dp.toPx()
                drawRect(
                    RaColors.StageDeep,
                    topLeft = Offset(x - layout.size.width / 2f - pad, y - layout.size.height / 2f),
                    size = Size(layout.size.width + pad * 2f, layout.size.height.toFloat()),
                )
                drawText(layout, topLeft = Offset(x - layout.size.width / 2f, y - layout.size.height / 2f))
            }
        }
    }
}
