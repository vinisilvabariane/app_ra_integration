package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.model.LearnUnit
import com.raintegration.feature.music.model.Lesson
import com.raintegration.feature.music.state.LearnGlyphKind
import com.raintegration.feature.music.state.MusicLayout
import com.raintegration.feature.music.state.NodeState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
internal fun LessonNode(
    lesson: Lesson,
    state: NodeState,
    stars: Int,
    color: Color,
    shift: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val drop by animateDpAsState(
        targetValue = if (pressed && state != NodeState.LOCKED) 6.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "nodeDrop",
    )
    val pulse = rememberInfiniteTransition(label = "nodePulse")
    val ring by pulse.animateFloat(0f, 1f, infiniteRepeatable(tween(1400)), label = "nodeRing")
    val bob by pulse.animateFloat(0f, 1f, infiniteRepeatable(tween(900), repeatMode = RepeatMode.Reverse), label = "nodeBob")
    val locked = state == NodeState.LOCKED
    val face = if (locked) RaColors.StageHigh else color
    val edge = if (locked) RaColors.StageRaised else lerp(color, RaColors.StageDeep, 0.5f)
    val glyph = when {
        locked -> LearnGlyphKind.LOCK
        state == NodeState.DONE -> LearnGlyphKind.CHECK
        lesson.practice -> LearnGlyphKind.MIC
        lesson.unit == LearnUnit.EAR -> LearnGlyphKind.SOUND
        lesson.unit == LearnUnit.RHYTHM -> LearnGlyphKind.BOLT
        else -> LearnGlyphKind.STAR
    }
    Box(modifier = modifier.offset(x = shift).width(184.dp), contentAlignment = Alignment.TopCenter) {
        Box(
            modifier = Modifier.padding(top = MusicLayout.NodeCenter - 48.dp).size(96.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(96.dp)) {
                if (state == NodeState.CURRENT) {
                    drawCircle(color.copy(alpha = 0.45f * (1f - ring)), radius = size.minDimension / 2f * (0.8f + 0.2f * ring))
                    drawCircle(color.copy(alpha = 0.5f), radius = size.minDimension / 2f - 3.dp.toPx(), style = Stroke(4.dp.toPx()))
                } else if (state == NodeState.DONE) {
                    drawCircle(RaColors.Near.copy(alpha = 0.9f), radius = size.minDimension / 2f - 3.dp.toPx(), style = Stroke(3.dp.toPx()))
                }
            }
            Box(Modifier.size(76.dp).offset(y = 6.dp).clip(CircleShape).background(edge))
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .offset(y = drop)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(lerp(face, RaColors.White, 0.18f), face)))
                    .clickable(interactionSource = source, indication = null, enabled = !locked, role = Role.Button, onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(width = 30.dp, height = 10.dp)
                        .offset(x = (-12).dp, y = (-22).dp)
                        .clip(CircleShape)
                        .background(RaColors.White.copy(alpha = if (locked) 0.06f else 0.28f)),
                )
                LearnGlyph(glyph, if (locked) RaColors.StageMuted else RaColors.StageDeep, Modifier.size(34.dp))
            }
        }
        if (state == NodeState.CURRENT) {
            Box(
                modifier = Modifier
                    .offset(y = (-14f - 5f * bob).dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RaColors.StageText)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            ) {
                Text(if (lesson.practice) "PEGUE O VIOLÃO" else "COMEÇAR", style = MaterialTheme.typography.labelMedium, color = lerp(color, RaColors.StageDeep, 0.55f))
            }
        }
        Column(
            modifier = Modifier.padding(top = MusicLayout.NodeCenter + 52.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(3) { index ->
                    LearnGlyph(LearnGlyphKind.STAR, if (index < stars) RaColors.Near else RaColors.StageHigh, Modifier.size(14.dp))
                }
            }
            Text(
                lesson.title,
                style = MaterialTheme.typography.labelMedium,
                color = if (locked) RaColors.StageMuted else RaColors.StageText,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.padding(top = 2.dp),
            )
            if (lesson.practice) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(top = 3.dp)
                        .clip(RoundedCornerShape(RaRadius.Pill))
                        .background(if (locked) RaColors.StageRaised else color.copy(alpha = 0.18f))
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    LearnGlyph(LearnGlyphKind.MIC, if (locked) RaColors.StageMuted else color, Modifier.size(11.dp))
                    Text(
                        "o app escuta",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (locked) RaColors.StageMuted else color,
                        modifier = Modifier.padding(start = 3.dp),
                    )
                }
            }
        }
    }
}
