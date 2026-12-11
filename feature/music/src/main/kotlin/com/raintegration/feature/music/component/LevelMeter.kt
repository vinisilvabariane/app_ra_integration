package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import kotlin.math.sqrt

@Composable
internal fun LevelMeter(level: Float, modifier: Modifier = Modifier) {
    val shown by animateFloatAsState((sqrt(level) * 3.2f).coerceIn(0f, 1f), tween(90), label = "level")
    Canvas(modifier.fillMaxWidth().height(6.dp)) {
        val corner = CornerRadius(size.height / 2f)
        drawRoundRect(RaColors.StageDeep, cornerRadius = corner)
        drawRoundRect(Brush.horizontalGradient(listOf(RaColors.AccentDeep, RaColors.AccentSoft)), size = Size(size.width * shown, size.height), cornerRadius = corner)
    }
}
