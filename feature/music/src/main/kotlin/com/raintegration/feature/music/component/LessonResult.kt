package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.component.BrandMark
import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.model.LessonRun
import com.raintegration.feature.music.state.LearnGlyphKind
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
internal fun LessonResult(run: LessonRun, onContinue: () -> Unit, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val pops = remember(run.done) { List(3) { Animatable(0f) } }
    LaunchedEffect(run.done) {
        pops.forEachIndexed { index, pop ->
            if (index < run.stars) {
                delay(220)
                pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
            }
        }
    }
    Column(
        modifier = modifier.fillMaxSize().navigationBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (run.done) {
            BrandMark(modifier = Modifier.size(96.dp))
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                pops.forEachIndexed { index, pop ->
                    LearnGlyph(
                        LearnGlyphKind.STAR,
                        if (index < run.stars) RaColors.Near else RaColors.StageHigh,
                        Modifier
                            .size(if (index == 1) 64.dp else 52.dp)
                            .graphicsLayer {
                                val value = if (index < run.stars) pop.value else 1f
                                scaleX = value
                                scaleY = value
                            },
                    )
                }
            }
            Text(
                "Lição completa!",
                style = MaterialTheme.typography.headlineMedium,
                color = RaColors.StageText,
                modifier = Modifier.padding(top = 18.dp),
            )
            Text(
                run.lesson.title,
                style = MaterialTheme.typography.titleSmall,
                color = RaColors.AccentSoft,
                textAlign = TextAlign.Center,
            )
            Row(modifier = Modifier.padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                LearnGlyph(LearnGlyphKind.BOLT, RaColors.Near, Modifier.size(26.dp))
                Text("+${run.xp} XP", style = MaterialTheme.typography.titleLarge, color = RaColors.Near, modifier = Modifier.padding(start = 6.dp))
            }
            Text(
                if (run.mistakes == 0) "Nenhum erro. Perfeito!" else "${run.mistakes} erro(s). Refaça para buscar 3 estrelas.",
                style = MaterialTheme.typography.bodyMedium,
                color = RaColors.StageMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp),
            )
            Spacer(Modifier.height(32.dp))
            ChunkyButton(text = "Continuar", onClick = onContinue, modifier = Modifier.fillMaxWidth())
        } else {
            LearnGlyph(LearnGlyphKind.HEART, RaColors.StageHigh, Modifier.size(96.dp))
            Text(
                "Acabaram as vidas",
                style = MaterialTheme.typography.headlineMedium,
                color = RaColors.StageText,
                modifier = Modifier.padding(top = 18.dp),
            )
            Text(
                "Errar faz parte. Tente de novo: as perguntas mudam a cada vez.",
                style = MaterialTheme.typography.bodyMedium,
                color = RaColors.StageMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp),
            )
            Spacer(Modifier.height(32.dp))
            ChunkyButton(text = "Tentar de novo", onClick = onRetry, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            ChunkyButton(
                text = "Voltar para a trilha",
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
                color = RaColors.StageHigh,
                shade = RaColors.StageRaised,
                content = RaColors.StageText,
            )
        }
    }
}
