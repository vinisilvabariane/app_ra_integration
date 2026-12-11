package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.policy.TheoryPolicy
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun Fretboard(strings: List<Int>, notes: List<Int>, root: Int, frets: Int, fretted: Boolean, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val family = MaterialTheme.typography.labelSmall.fontFamily
    val lines = strings.size
    val fretWidth = 54.dp
    val markers = setOf(3, 5, 7, 9, 15)
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RaRadius.Lg))
            .background(RaColors.StageDeep)
            .horizontalScroll(rememberScrollState()),
    ) {
        Canvas(Modifier.width(fretWidth * (frets + 1) + 24.dp).height((lines * 34 + 34).dp)) {
            val cell = fretWidth.toPx()
            val top = 18.dp.toPx()
            val gap = (size.height - top - 28.dp.toPx()) / (lines - 1).coerceAtLeast(1)
            val start = 12.dp.toPx()
            val x = { fret: Int -> start + cell * fret + cell / 2f }
            val boardTop = top - 8.dp.toPx()
            val boardBottom = top + gap * (lines - 1) + 8.dp.toPx()
            val numberStyle = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = RaColors.StageMuted)
            val noteStyle = TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
            for (fret in 1..frets) {
                val middle = start + cell * fret + cell / 2f
                if (fret in markers) drawCircle(RaColors.StageHigh, 5.dp.toPx(), Offset(middle, (boardTop + boardBottom) / 2f))
                if (fret == 12) {
                    drawCircle(RaColors.StageHigh, 5.dp.toPx(), Offset(middle, boardTop + (boardBottom - boardTop) * 0.3f))
                    drawCircle(RaColors.StageHigh, 5.dp.toPx(), Offset(middle, boardTop + (boardBottom - boardTop) * 0.7f))
                }
                val number = measurer.measure(fret.toString(), numberStyle)
                drawText(number, topLeft = Offset(middle - number.size.width / 2f, size.height - number.size.height - 4.dp.toPx()))
            }
            for (fret in 0..frets) {
                val lineX = start + cell * (fret + 1)
                drawLine(
                    if (fret == 0) RaColors.StageText else RaColors.StageLine,
                    Offset(lineX, boardTop),
                    Offset(lineX, boardBottom),
                    if (fret == 0) 5.dp.toPx() else if (fretted) 2.dp.toPx() else 0.5.dp.toPx(),
                )
            }
            for (line in 0 until lines) {
                val y = top + gap * line
                drawLine(RaColors.StageMuted, Offset(start + cell, y), Offset(start + cell * (frets + 1), y), (1f + 1.4f * line / lines).dp.toPx())
            }
            val radius = 12.dp.toPx()
            for (line in 0 until lines) {
                val open = strings[lines - 1 - line]
                val y = top + gap * line
                for (fret in 0..frets) {
                    val pc = TheoryPolicy.pc(open + fret)
                    if (pc !in notes) continue
                    val center = Offset(x(fret), y)
                    val isRoot = pc == TheoryPolicy.pc(root)
                    if (isRoot) {
                        drawCircle(RaColors.AccentGlow, radius * 1.4f, center)
                        drawCircle(RaColors.Near, radius, center)
                    } else if (fret == 0) {
                        drawCircle(RaColors.StageDeep, radius, center)
                        drawCircle(RaColors.AccentSoft, radius, center, style = Stroke(2.dp.toPx()))
                    } else {
                        drawCircle(Brush.linearGradient(listOf(RaColors.AccentSoft, RaColors.Accent), Offset(center.x - radius, center.y - radius), Offset(center.x + radius, center.y + radius)), radius, center)
                    }
                    val color = if (fret == 0 && !isRoot) RaColors.AccentSoft else RaColors.Stage
                    val layout = measurer.measure(TheoryPolicy.noteName(pc), noteStyle.copy(color = color))
                    drawText(layout, topLeft = Offset(center.x - layout.size.width / 2f, center.y - layout.size.height / 2f))
                }
            }
        }
    }
}
