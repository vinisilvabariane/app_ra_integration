package com.raintegration.core.designsystem.component

import com.raintegration.core.designsystem.theme.RaColors
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp

@Composable
fun BrandMark(
    modifier: Modifier = Modifier.size(36.dp),
    background: Color? = RaColors.StageDeep,
    light: Color = RaColors.AccentSoft,
    dark: Color = RaColors.AccentDeep,
) {
    Canvas(modifier) {
        scale(size.minDimension / 40f, Offset.Zero) {
            if (background != null) drawRoundRect(background, Offset.Zero, Size(40f, 40f), CornerRadius(10f))
            val inset = if (background != null) 6f else 0f
            translate(inset, inset) {
                scale((40f - inset * 2f) / 40f, Offset.Zero) {
                    val paint = Brush.linearGradient(listOf(light, RaColors.Accent, dark), Offset(0f, 0f), Offset(40f, 40f))
                    val body = Path().apply {
                        moveTo(11.6f, 31.5f)
                        lineTo(11.6f, 7.6f)
                        quadraticTo(11.6f, 6.6f, 12.6f, 6.3f)
                        lineTo(30.6f, 1.2f)
                        quadraticTo(32.15f, 0.9f, 32.15f, 2.6f)
                        lineTo(32.15f, 22.5f)
                        lineTo(30.1f, 22.5f)
                        lineTo(30.1f, 8.7f)
                        lineTo(14.17f, 13.45f)
                        lineTo(14.17f, 31.5f)
                        close()
                    }
                    drawPath(body, paint)
                    rotate(-28f, Offset(7.1f, 31.5f)) {
                        drawOval(paint, Offset(0.1f, 25.7f), Size(14f, 11.6f))
                    }
                    rotate(-28f, Offset(25.1f, 33.3f)) {
                        drawOval(paint, Offset(19f, 28.1f), Size(12.2f, 10.4f))
                    }
                    listOf(14.1f, 17.6f, 21.1f, 24.6f).forEach { y ->
                        drawRoundRect(paint, Offset(25.1f, y - 0.5f), Size(3.5f, 1f), CornerRadius(0.4f))
                    }
                    drawLine(paint, Offset(29.6f, 29.4f), Offset(39.2f, 12.8f), strokeWidth = 1.3f, cap = StrokeCap.Round)
                    rotate(-60f, Offset(34.8f, 20.6f)) {
                        drawRoundRect(paint, Offset(32.9f, 18.4f), Size(3.8f, 4.4f), CornerRadius(0.8f))
                    }
                }
            }
        }
    }
}
