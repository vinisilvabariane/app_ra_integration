package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.model.ChordShape
import com.raintegration.feature.music.policy.ChordShapePolicy
import com.raintegration.feature.music.policy.TheoryPolicy
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun ChordDiagram(shape: ChordShape, strings: List<Int>, root: Int, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val base = MaterialTheme.typography.labelSmall
    Canvas(modifier.widthIn(max = 280.dp).aspectRatio(0.82f)) {
        val count = strings.size
        val left = size.width * 0.16f
        val right = size.width * 0.06f
        val top = size.height * 0.13f
        val bottom = size.height * 0.11f
        val gridWidth = size.width - left - right
        val gridHeight = size.height - top - bottom
        val column = gridWidth / (count - 1).coerceAtLeast(1)
        val row = gridHeight / ChordShapePolicy.DIAGRAM_FRETS
        val first = ChordShapePolicy.firstFret(shape)
        val x = { index: Int -> left + column * index }
        val small = TextStyle(fontFamily = base.fontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        fun label(text: String, center: Offset, color: Color, style: TextStyle = small) {
            val layout = measurer.measure(text, style.copy(color = color))
            drawText(layout, topLeft = Offset(center.x - layout.size.width / 2f, center.y - layout.size.height / 2f))
        }
        for (fret in 0..ChordShapePolicy.DIAGRAM_FRETS) {
            val y = top + row * fret
            val nut = fret == 0 && first == 1
            drawLine(
                color = if (nut) RaColors.StageText else RaColors.StageLine,
                start = Offset(left, y),
                end = Offset(left + gridWidth, y),
                strokeWidth = if (nut) 6.dp.toPx() else 1.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        for (index in 0 until count) {
            drawLine(
                color = RaColors.StageMuted,
                start = Offset(x(index), top),
                end = Offset(x(index), top + gridHeight),
                strokeWidth = (1.2f + 1.2f * (count - 1 - index) / count.coerceAtLeast(1)).dp.toPx(),
            )
        }
        if (first > 1) label("${first}ª", Offset(left * 0.45f, top + row / 2f), RaColors.AccentSoft)
        val pressed = shape.frets.filter { it > 0 }
        val lowest = pressed.minOrNull()
        if (lowest != null) {
            val onLowest = shape.frets.indices.filter { shape.frets[it] == lowest }
            val from = onLowest.first()
            val to = onLowest.last()
            val covered = (from..to).all { shape.frets[it] >= lowest }
            if (onLowest.size > 1 && covered && to - from >= 2) {
                val y = top + row * (lowest - first + 0.5f)
                val height = row * 0.42f
                drawRoundRect(
                    Brush.horizontalGradient(listOf(RaColors.AccentDeep, RaColors.Accent)),
                    topLeft = Offset(x(from) - height / 2f, y - height / 2f),
                    size = Size(x(to) - x(from) + height, height),
                    cornerRadius = CornerRadius(height / 2f),
                )
            }
        }
        val radius = minOf(column, row) * 0.36f
        shape.frets.forEachIndexed { index, fret ->
            val cx = x(index)
            when {
                fret < 0 -> {
                    val r = radius * 0.5f
                    val cy = top * 0.5f
                    drawLine(RaColors.Far, Offset(cx - r, cy - r), Offset(cx + r, cy + r), 2.dp.toPx(), StrokeCap.Round)
                    drawLine(RaColors.Far, Offset(cx - r, cy + r), Offset(cx + r, cy - r), 2.dp.toPx(), StrokeCap.Round)
                }
                fret == 0 -> drawCircle(RaColors.Tune, radius = radius * 0.5f, center = Offset(cx, top * 0.5f), style = Stroke(2.dp.toPx()))
                else -> {
                    val center = Offset(cx, top + row * (fret - first + 0.5f))
                    val interval = TheoryPolicy.pc(strings[index] + fret - root)
                    val isRoot = interval == 0
                    drawCircle(RaColors.AccentGlow, radius = radius * 1.25f, center = center)
                    if (isRoot) {
                        drawCircle(RaColors.Near, radius = radius, center = center)
                    } else {
                        drawCircle(Brush.linearGradient(listOf(RaColors.AccentSoft, RaColors.Accent)), radius = radius, center = center)
                    }
                    label(TheoryPolicy.chordDegree(interval), center, RaColors.Stage)
                }
            }
        }
        strings.forEachIndexed { index, open ->
            val sounding = shape.frets.getOrElse(index) { -1 }
            val name = if (sounding < 0) TheoryPolicy.noteName(open) else TheoryPolicy.noteName(open + sounding)
            label(name, Offset(x(index), size.height - bottom * 0.45f), if (sounding < 0) RaColors.StageLine else RaColors.StageMuted)
        }
    }
}
