package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.helper.TrainerSession
import com.raintegration.feature.music.policy.TrainerPolicy
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp

@Composable
internal fun PitchTrail(session: TrainerSession, modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(RaRadius.Lg))
            .background(RaColors.StageDeep),
    ) {
        if (session.tick < 0L) return@Canvas
        val middle = size.height / 2f
        val scale = middle / TrainerPolicy.GRAPH_CENTS
        val band = TrainerPolicy.TOLERANCE_CENTS * scale
        drawRect(RaColors.TuneGlow, topLeft = Offset(0f, middle - band), size = Size(size.width, band * 2f), alpha = 0.5f)
        drawLine(
            color = RaColors.Tune,
            start = Offset(0f, middle),
            end = Offset(size.width, middle),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)),
        )
        val trail = session.trail
        val step = size.width / (TrainerPolicy.TRAIL_SIZE - 1)
        val offset = TrainerPolicy.TRAIL_SIZE - trail.size
        fun point(index: Int, cents: Float) = Offset(
            (offset + index) * step,
            middle - cents.coerceIn(-TrainerPolicy.GRAPH_CENTS, TrainerPolicy.GRAPH_CENTS) * scale,
        )
        val width = 4.dp.toPx()
        for (index in 1 until trail.size) {
            val before = trail[index - 1] ?: continue
            val now = trail[index] ?: continue
            drawLine(
                color = if (TrainerPolicy.onPitch(now)) RaColors.Tune else RaColors.Accent,
                start = point(index - 1, before),
                end = point(index, now),
                strokeWidth = width,
                cap = StrokeCap.Round,
            )
        }
        val last = trail.lastOrNull()
        if (last != null) {
            val head = point(trail.size - 1, last)
            val color = if (TrainerPolicy.onPitch(last)) RaColors.Tune else RaColors.Accent
            drawCircle(color, radius = 12.dp.toPx(), center = head, alpha = 0.3f)
            drawCircle(color, radius = 6.dp.toPx(), center = head)
        }
    }
}
