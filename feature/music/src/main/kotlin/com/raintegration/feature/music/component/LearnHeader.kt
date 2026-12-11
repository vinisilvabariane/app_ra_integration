package com.raintegration.feature.music.component

import com.raintegration.core.data.model.LearningProgress
import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.model.LearnUnit
import com.raintegration.feature.music.model.Lesson
import com.raintegration.feature.music.policy.LessonPolicy
import com.raintegration.feature.music.state.LearnGlyphKind
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.dp

@Composable
internal fun LearnHeader(progress: LearningProgress, onOpen: (Lesson) -> Unit, modifier: Modifier = Modifier) {
    val earned = progress.stars.values.sum()
    val total = Lesson.entries.size * 3
    val done = Lesson.entries.count { (progress.stars[it.name] ?: 0) > 0 }
    val next = LessonPolicy.current(progress.stars)
    val unit = next?.unit ?: LearnUnit.HARMONY
    val color = RaColors.Trail[unit.ordinal % RaColors.Trail.size]
    val ink = RaColors.StageDeep
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                Triple(LearnGlyphKind.FLAME, "${progress.streak}", if (progress.streak == 1) "dia seguido" else "dias seguidos"),
                Triple(LearnGlyphKind.BOLT, "${progress.xp}", "XP total"),
                Triple(LearnGlyphKind.STAR, "$earned/$total", "estrelas"),
            ).forEachIndexed { index, (kind, value, label) ->
                val tint = when (index) {
                    0 -> if (progress.streak > 0) RaColors.Near else RaColors.StageMuted
                    1 -> RaColors.AccentSoft
                    else -> RaColors.Near
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(RaRadius.Lg))
                        .background(RaColors.StageRaised)
                        .border(1.dp, RaColors.StageLine, RoundedCornerShape(RaRadius.Lg))
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LearnGlyph(kind, tint, Modifier.size(22.dp))
                    Column(modifier = Modifier.padding(start = 8.dp)) {
                        Text(value, style = MaterialTheme.typography.titleMedium, color = RaColors.StageText, maxLines = 1)
                        Text(label, style = MaterialTheme.typography.labelSmall, color = RaColors.StageMuted, maxLines = 1)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(RaRadius.Xl))
                .background(Brush.linearGradient(listOf(color, lerp(color, RaColors.StageDeep, 0.35f))))
                .padding(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (next == null) "TRILHA COMPLETA" else "CONTINUE DE ONDE PAROU",
                        style = MaterialTheme.typography.labelSmall,
                        color = ink.copy(alpha = 0.7f),
                    )
                    Text(
                        next?.title ?: "Você fechou todas as lições!",
                        style = MaterialTheme.typography.titleLarge,
                        color = ink,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    Text(
                        next?.let { if (it.practice) "${it.unit.title} · pegue o instrumento, o app vai te ouvir" else "${it.unit.title} · ${it.hint}" }
                            ?: "Refaça qualquer lição para buscar 3 estrelas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ink.copy(alpha = 0.8f),
                    )
                }
                Box(
                    modifier = Modifier.padding(start = 12.dp).size(60.dp).clip(CircleShape).background(RaColors.White.copy(alpha = 0.28f)),
                    contentAlignment = Alignment.Center,
                ) {
                    UnitArt(unit = unit, color = ink, modifier = Modifier.size(42.dp))
                }
            }
            LinearProgressIndicator(
                progress = { done / Lesson.entries.size.toFloat() },
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).height(8.dp).clip(RoundedCornerShape(RaRadius.Pill)),
                color = ink,
                trackColor = RaColors.White.copy(alpha = 0.3f),
                strokeCap = StrokeCap.Round,
                drawStopIndicator = {},
            )
            ChunkyButton(
                text = if (next == null) "Revisar do início" else "Começar lição",
                onClick = { onOpen(next ?: Lesson.entries.first()) },
                color = ink,
                shade = lerp(color, RaColors.StageDeep, 0.75f),
                content = color,
            )
        }
    }
}
