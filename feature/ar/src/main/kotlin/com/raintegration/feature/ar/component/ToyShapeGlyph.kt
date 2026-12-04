package com.raintegration.feature.ar.component

import com.raintegration.feature.ar.state.ToyShape
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

@Composable
internal fun ToyShapeGlyph(shape: ToyShape, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        when (shape) {
            ToyShape.CUBE -> drawRoundRect(
                color = color,
                topLeft = Offset(width * 0.14f, height * 0.14f),
                size = Size(width * 0.72f, height * 0.72f),
                cornerRadius = CornerRadius(width * 0.14f),
            )
            ToyShape.BALL -> drawCircle(color = color, radius = width * 0.4f)
            ToyShape.CYLINDER -> drawRoundRect(
                color = color,
                topLeft = Offset(width * 0.24f, height * 0.1f),
                size = Size(width * 0.52f, height * 0.8f),
                cornerRadius = CornerRadius(width * 0.26f, height * 0.16f),
            )
            ToyShape.CONE -> drawPath(
                path = Path().apply {
                    moveTo(width * 0.5f, height * 0.1f)
                    lineTo(width * 0.9f, height * 0.88f)
                    lineTo(width * 0.1f, height * 0.88f)
                    close()
                },
                color = color,
            )
        }
    }
}
