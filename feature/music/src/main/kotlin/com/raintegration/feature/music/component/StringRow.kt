package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.policy.NotePolicy
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
internal fun StringRow(strings: List<Int>, active: Int?, inTune: Boolean, onPlay: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            strings.forEach { midi ->
                val on = midi == active
                val ring = when {
                    on && inTune -> RaColors.Tune
                    on -> RaColors.Near
                    else -> RaColors.StageLine
                }
                val border by animateColorAsState(ring, label = "stringRing")
                val scale by animateFloatAsState(
                    targetValue = if (on) 1.12f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "stringScale",
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(CircleShape)
                        .background(RaColors.StageRaised)
                        .border(2.dp, border, CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClick = { onPlay(midi) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(NotePolicy.label(midi), style = MaterialTheme.typography.labelMedium, color = RaColors.StageText)
                }
            }
        }
        Text(
            "Toque num círculo para ouvir a nota de referência",
            style = MaterialTheme.typography.bodySmall,
            color = RaColors.StageMuted,
            modifier = Modifier.padding(top = 10.dp),
        )
    }
}
