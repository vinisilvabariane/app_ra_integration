package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.state.LearnGlyphKind
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
internal fun LessonFeedback(
    correct: Boolean,
    answer: String,
    explain: String,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    skipped: Boolean = false,
    played: Boolean = false,
) {
    val tint = when {
        skipped -> RaColors.AccentSoft
        correct -> RaColors.Tune
        else -> RaColors.Far
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = RaRadius.Xl, topEnd = RaRadius.Xl))
            .background(RaColors.StageRaised)
            .background(tint.copy(alpha = 0.14f))
            .navigationBarsPadding()
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).background(tint),
                contentAlignment = Alignment.Center,
            ) {
                LearnGlyph(
                    when {
                        skipped -> LearnGlyphKind.BACK
                        correct -> LearnGlyphKind.CHECK
                        else -> LearnGlyphKind.CLOSE
                    },
                    RaColors.Stage,
                    Modifier.size(20.dp),
                )
            }
            Text(
                when {
                    skipped -> "Fica para a próxima"
                    played -> "Ouvi você tocar $answer!"
                    correct -> "Mandou bem!"
                    else -> "Quase!"
                },
                style = MaterialTheme.typography.titleLarge,
                color = tint,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
        if (!correct) {
            Text(
                "Resposta: $answer",
                style = MaterialTheme.typography.titleSmall,
                color = RaColors.StageText,
                modifier = Modifier.padding(top = 10.dp),
            )
        }
        Text(if (skipped) "Sem problema. Quando estiver com o instrumento, volte e toque de verdade: vale XP extra." else explain, style = MaterialTheme.typography.bodyMedium, color = RaColors.StageMuted, modifier = Modifier.padding(top = 6.dp))
        Spacer(Modifier.height(14.dp))
        ChunkyButton(
            text = "Continuar",
            onClick = onContinue,
            color = tint,
            shade = tint.copy(alpha = 0.55f),
            content = RaColors.Stage,
        )
    }
}
