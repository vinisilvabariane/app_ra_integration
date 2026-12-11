package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.model.QuizVisual
import com.raintegration.feature.music.state.LearnGlyphKind
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
internal fun QuizVisualView(visual: QuizVisual, onSound: (QuizVisual.Sound) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        when (visual) {
            QuizVisual.None, is QuizVisual.Play, is QuizVisual.PlayNote -> Unit
            is QuizVisual.Diagram -> StagePanel {
                ChordDiagram(shape = visual.shape, strings = visual.strings, root = visual.root, modifier = Modifier.fillMaxWidth(0.7f))
            }
            is QuizVisual.Spot -> FretSpot(strings = visual.strings, string = visual.string, fret = visual.fret)
            is QuizVisual.Sound -> {
                val source = remember { MutableInteractionSource() }
                val pressed by source.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    if (pressed) 0.92f else 1f,
                    spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "soundScale",
                )
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(RaColors.Accent, RaColors.AccentDeep)))
                        .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = { onSound(visual) }),
                    contentAlignment = Alignment.Center,
                ) {
                    LearnGlyph(LearnGlyphKind.SOUND, RaColors.White, Modifier.size(54.dp))
                }
                Text(
                    "Toque para ouvir de novo",
                    style = MaterialTheme.typography.bodySmall,
                    color = RaColors.StageMuted,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
        }
    }
}
