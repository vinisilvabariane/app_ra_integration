package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.state.LearnGlyphKind
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
internal fun ListenMeter(progress: Float, level: Float, heard: String?, target: String, modifier: Modifier = Modifier) {
    val fill by animateFloatAsState(progress, label = "listenFill")
    val loud by animateFloatAsState((level * 14f).coerceIn(0f, 1f), label = "listenLevel")
    val wave = rememberInfiniteTransition(label = "listenWave")
    val ripple by wave.animateFloat(0f, 1f, infiniteRepeatable(tween(1600)), label = "listenRipple")
    val hit = heard != null && heard == target
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(168.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f
                drawCircle(RaColors.AccentGlow.copy(alpha = 0.45f * (1f - ripple)), radius = radius * (0.55f + 0.45f * ripple))
                drawCircle(
                    Brush.radialGradient(listOf(RaColors.Tune.copy(alpha = 0.35f * loud), RaColors.Tune.copy(alpha = 0f))),
                    radius = radius * (0.6f + 0.35f * loud),
                )
                val stroke = 10.dp.toPx()
                val inset = stroke / 2f + 6.dp.toPx()
                drawArc(
                    RaColors.StageHigh,
                    -90f,
                    360f,
                    false,
                    Offset(inset, inset),
                    Size(size.width - inset * 2, size.height - inset * 2),
                    style = Stroke(stroke),
                )
                drawArc(
                    Brush.sweepGradient(listOf(RaColors.Tune, RaColors.Near, RaColors.Tune)),
                    -90f,
                    360f * fill,
                    false,
                    Offset(inset, inset),
                    Size(size.width - inset * 2, size.height - inset * 2),
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
                drawCircle(RaColors.StageRaised, radius = radius * 0.5f)
            }
            LearnGlyph(LearnGlyphKind.MIC, if (loud > 0.1f) RaColors.Tune else RaColors.AccentSoft, Modifier.size(52.dp))
        }
        Text(
            when {
                fill >= 0.99f -> "Ouvi!"
                heard == null -> "Estou ouvindo… pode tocar"
                hit -> "Isso, segura mais um pouco"
                else -> "Ouvi $heard"
            },
            style = MaterialTheme.typography.titleMedium,
            color = if (hit || fill >= 0.99f) RaColors.Tune else RaColors.StageText,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
