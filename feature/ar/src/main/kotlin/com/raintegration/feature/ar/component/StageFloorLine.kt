package com.raintegration.feature.ar.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.ar.policy.StagePolicy
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
internal fun StageFloorLine(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val floor = StagePolicy.floorPx(size.height.toInt())
        val glow = 28.dp.toPx()
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(RaColors.White.copy(alpha = 0.22f), Color.Transparent),
                startY = floor,
                endY = floor + glow,
            ),
            topLeft = Offset(0f, floor),
            size = Size(size.width, glow),
        )
        drawLine(RaColors.White.copy(alpha = 0.7f), Offset(0f, floor), Offset(size.width, floor), strokeWidth = 2.dp.toPx())
    }
}
