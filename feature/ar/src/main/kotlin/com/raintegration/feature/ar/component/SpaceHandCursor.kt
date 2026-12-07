package com.raintegration.feature.ar.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.ar.model.SpaceGrip
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
internal fun SpaceHandCursor(grips: List<SpaceGrip>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val ring = 16.dp.toPx()
        val line = 3.dp.toPx()
        grips.forEach { grip ->
            val center = Offset(grip.screenX, grip.screenY)
            if (grip.pinching) {
                drawCircle(RaColors.Primary, ring * 0.6f, center)
                drawCircle(RaColors.White, ring * 0.6f, center, style = Stroke(line))
            } else {
                drawCircle(RaColors.Overlay, ring, center, style = Stroke(line * 2f))
                drawCircle(RaColors.White, ring, center, style = Stroke(line))
            }
        }
    }
}
