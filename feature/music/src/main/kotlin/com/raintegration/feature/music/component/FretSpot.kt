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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun FretSpot(strings: List<Int>, string: Int, fret: Int, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val family = MaterialTheme.typography.labelSmall.fontFamily
    val frets = 8
    Canvas(
        modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(RaRadius.Lg))
            .background(RaColors.StageDeep),
    ) {
        val lines = strings.size
        val left = 34.dp.toPx()
        val right = size.width - 12.dp.toPx()
        val top = 18.dp.toPx()
        val bottom = size.height - 30.dp.toPx()
        val gap = (bottom - top) / (lines - 1)
        val cell = (right - left) / frets
        val label = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = RaColors.StageMuted)
        for (index in 0..frets) {
            val x = left + cell * index
            drawLine(if (index == 0) RaColors.StageText else RaColors.StageLine, Offset(x, top), Offset(x, bottom), if (index == 0) 5.dp.toPx() else 2.dp.toPx())
            if (index in 1..frets) {
                val number = measurer.measure(index.toString(), label)
                drawText(number, topLeft = Offset(x - cell / 2f - number.size.width / 2f, size.height - number.size.height - 6.dp.toPx()))
            }
        }
        for (line in 0 until lines) {
            val stringIndex = lines - 1 - line
            val y = top + gap * line
            val highlighted = stringIndex == string
            drawLine(
                if (highlighted) RaColors.AccentSoft else RaColors.StageMuted,
                Offset(left, y),
                Offset(right, y),
                (1f + 1.4f * line / lines).dp.toPx() + if (highlighted) 1.dp.toPx() else 0f,
            )
            val name = measurer.measure(TheoryPolicy.noteName(strings[stringIndex]), label.copy(color = if (highlighted) RaColors.AccentSoft else RaColors.StageMuted))
            drawText(name, topLeft = Offset(left - name.size.width - 12.dp.toPx(), y - name.size.height / 2f))
        }
        val y = top + gap * (lines - 1 - string)
        val x = if (fret == 0) left - 1.dp.toPx() else left + cell * (fret - 0.5f)
        drawCircle(RaColors.AccentGlow, 20.dp.toPx(), Offset(x, y))
        drawCircle(RaColors.Near, 13.dp.toPx(), Offset(x, y))
        val mark = measurer.measure("?", label.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = RaColors.Stage))
        drawText(mark, topLeft = Offset(x - mark.size.width / 2f, y - mark.size.height / 2f))
    }
}
