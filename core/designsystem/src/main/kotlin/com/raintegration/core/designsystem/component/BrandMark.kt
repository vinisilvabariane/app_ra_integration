package com.raintegration.core.designsystem.component

import com.raintegration.core.designsystem.theme.RaColors
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp

@Composable
fun BrandMark(
    modifier: Modifier = Modifier.size(36.dp),
    background: Color = RaColors.Primary,
    foreground: Color = RaColors.White,
    accent: Color = RaColors.ToyYellow,
) {
    Canvas(modifier) {
        scale(size.minDimension / 40f, Offset.Zero) {
            drawRoundRect(background, Offset.Zero, Size(40f, 40f), CornerRadius(9f))
            drawArc(
                color = foreground,
                startAngle = 40f,
                sweepAngle = 280f,
                useCenter = false,
                topLeft = Offset(10.5f, 10.5f),
                size = Size(19f, 19f),
                style = Stroke(width = 4.2f, cap = StrokeCap.Round),
            )
            drawCircle(accent, radius = 3.3f, center = Offset(29.8f, 20f))
        }
    }
}
