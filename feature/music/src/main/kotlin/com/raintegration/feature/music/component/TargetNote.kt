package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.policy.NotePolicy
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun TargetNote(midi: Int, progress: Float, done: Boolean, modifier: Modifier = Modifier) {
    val sweep by animateFloatAsState(progress, spring(stiffness = Spring.StiffnessMediumLow), label = "hold")
    val ring by animateColorAsState(if (done) RaColors.Tune else RaColors.Accent, label = "ring")
    val pop by animateFloatAsState(
        targetValue = if (done) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium),
        label = "pop",
    )
    Box(
        modifier = modifier
            .size(168.dp)
            .graphicsLayer {
                scaleX = pop
                scaleY = pop
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            drawCircle(RaColors.StageDeep, radius = size.minDimension / 2f - stroke / 2f, style = Stroke(stroke))
            drawArc(
                color = ring,
                startAngle = -90f,
                sweepAngle = 360f * sweep,
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round),
                topLeft = androidx.compose.ui.geometry.Offset(stroke / 2f, stroke / 2f),
                size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
            )
            if (done) drawCircle(RaColors.TuneGlow, radius = size.minDimension / 2f - stroke * 1.6f)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                NotePolicy.solfege(midi),
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 48.sp, lineHeight = 52.sp),
                color = RaColors.StageText,
            )
            Text(NotePolicy.label(midi), style = MaterialTheme.typography.titleSmall, color = RaColors.StageMuted)
        }
    }
}
