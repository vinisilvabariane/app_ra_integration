package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.state.LibraryTopic
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun TopicCard(topic: LibraryTopic, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.96f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "topicScale",
    )
    val shape = RoundedCornerShape(RaRadius.Xl)
    val tint = when (topic) {
        LibraryTopic.CHORDS -> RaColors.Accent
        LibraryTopic.SCALES -> RaColors.Tune
        LibraryTopic.MODES -> RaColors.Near
        LibraryTopic.CAGED -> RaColors.Far
    }
    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .heightIn(min = 196.dp)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(RaColors.StageHigh, RaColors.StageRaised)))
            .border(1.dp, Brush.verticalGradient(listOf(tint.copy(alpha = 0.6f), RaColors.StageLine)), shape)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
            .padding(16.dp),
    ) {
        Canvas(
            Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(RaRadius.Lg))
                .background(tint.copy(alpha = 0.16f)),
        ) {
            val unit = size.minDimension / 24f
            val line = Stroke(width = 1.6f * unit)
            when (topic) {
                LibraryTopic.CHORDS -> {
                    for (index in 0..3) {
                        val y = (5f + index * 4.5f) * unit
                        drawLine(tint, Offset(6f * unit, y), Offset(18f * unit, y), if (index == 0) 2.4f * unit else unit)
                    }
                    for (index in 0..4) {
                        val x = (6f + index * 3f) * unit
                        drawLine(tint, Offset(x, 5f * unit), Offset(x, 18.5f * unit), unit)
                    }
                    drawCircle(RaColors.Near, 1.6f * unit, Offset(9f * unit, 7.25f * unit))
                    drawCircle(tint, 1.6f * unit, Offset(12f * unit, 11.75f * unit))
                    drawCircle(tint, 1.6f * unit, Offset(15f * unit, 11.75f * unit))
                }
                LibraryTopic.SCALES -> {
                    for (index in 0..6) {
                        val height = (3f + index * 2f) * unit
                        val x = (4f + index * 2.6f) * unit
                        drawRoundRect(
                            if (index == 0) RaColors.Near else tint,
                            Offset(x, 20f * unit - height),
                            Size(1.8f * unit, height),
                            CornerRadius(0.9f * unit),
                        )
                    }
                }
                LibraryTopic.MODES -> {
                    drawCircle(tint.copy(alpha = 0.35f), 8f * unit, Offset(12f * unit, 12f * unit), style = line)
                    for (index in 0 until 7) {
                        val angle = Math.toRadians(-90.0 + index * 360.0 / 7)
                        val center = Offset(
                            (12f + 8f * cos(angle).toFloat()) * unit,
                            (12f + 8f * sin(angle).toFloat()) * unit,
                        )
                        drawCircle(if (index == 0) RaColors.Near else tint, (if (index == 0) 2.4f else 1.7f) * unit, center)
                    }
                }
                LibraryTopic.CAGED -> {
                    for (index in 0 until 5) {
                        drawRoundRect(
                            tint.copy(alpha = 0.3f + index * 0.14f),
                            Offset((3f + index * 3.2f) * unit, (14f - index * 2f) * unit),
                            Size(6f * unit, 7f * unit),
                            CornerRadius(1.4f * unit),
                            style = line,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(topic.label, style = MaterialTheme.typography.titleLarge, color = RaColors.StageText)
        Text(
            topic.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = RaColors.StageMuted,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        )
    }
}
