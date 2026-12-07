package com.raintegration.feature.ar.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.ar.model.MapDot
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.hypot

@Composable
internal fun SpaceRadar(dots: List<MapDot>, modifier: Modifier = Modifier) {
    val colors = RaColors.Toys
    Canvas(
        modifier = modifier
            .size(92.dp)
            .semantics { contentDescription = "Mapa: ${dots.size} objetos ao redor" },
    ) {
        val radius = size.minDimension / 2f
        val reach = radius * 0.86f
        drawCircle(color = RaColors.Overlay, radius = radius)
        drawCircle(color = RaColors.White.copy(alpha = 0.28f), radius = reach, style = Stroke(width = 1.dp.toPx()))
        drawCircle(color = RaColors.White.copy(alpha = 0.16f), radius = reach / 2f, style = Stroke(width = 1.dp.toPx()))
        dots.forEach { dot ->
            val length = hypot(dot.right, dot.ahead)
            val fit = if (length > 1f) 1f / length else 1f
            val spot = Offset(center.x + dot.right * fit * reach, center.y - dot.ahead * fit * reach)
            val dotRadius = (if (dot.held) 5.dp else 3.5.dp).toPx()
            if (dot.held) drawCircle(color = RaColors.White, radius = dotRadius + 1.5.dp.toPx(), center = spot)
            drawCircle(color = colors[dot.tint % colors.size], radius = dotRadius, center = spot, alpha = if (length > 1f) 0.55f else 1f)
        }
        val arrow = 6.dp.toPx()
        val heading = Path().apply {
            moveTo(center.x, center.y - arrow)
            lineTo(center.x + arrow * 0.7f, center.y + arrow * 0.6f)
            lineTo(center.x - arrow * 0.7f, center.y + arrow * 0.6f)
            close()
        }
        drawPath(path = heading, color = RaColors.White)
    }
}
