package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.model.QuizVisual
import com.raintegration.feature.music.policy.NotePolicy
import com.raintegration.feature.music.policy.QuizPolicy
import com.raintegration.feature.music.policy.TheoryPolicy
import com.raintegration.feature.music.state.LearnGlyphKind
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun ListenCard(
    visual: QuizVisual,
    granted: Boolean,
    progress: Float,
    level: Float,
    heard: String?,
    onReference: () -> Unit,
    onAskMic: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val target = when (visual) {
        is QuizVisual.Play -> TheoryPolicy.chordName(visual.chord)
        is QuizVisual.PlayNote -> NotePolicy.letter(visual.midi)
        else -> ""
    }
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        when (visual) {
            is QuizVisual.Play -> StagePanel {
                Text(
                    target,
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 44.sp),
                    color = RaColors.StageText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    QuizPolicy.spoken(visual.chord),
                    style = MaterialTheme.typography.bodyMedium,
                    color = RaColors.StageMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                ChordDiagram(
                    shape = visual.shape,
                    strings = visual.strings,
                    root = visual.chord.root,
                    modifier = Modifier.fillMaxWidth(0.62f).align(Alignment.CenterHorizontally).padding(top = 8.dp),
                )
            }
            is QuizVisual.PlayNote -> {
                val string = visual.string
                if (string != null) FretSpot(strings = visual.strings, string = string, fret = 0)
            }
            else -> Unit
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(top = 14.dp)
                .clip(RoundedCornerShape(RaRadius.Pill))
                .background(RaColors.StageRaised)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                    onClick = onReference,
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            LearnGlyph(LearnGlyphKind.SOUND, RaColors.AccentSoft, Modifier.size(20.dp))
            Text(
                if (visual is QuizVisual.PlayNote && visual.sing) "Ouvir a nota de novo" else "Ouvir como soa",
                style = MaterialTheme.typography.labelLarge,
                color = RaColors.StageText,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        if (granted) {
            ListenMeter(progress = progress, level = level, heard = heard, target = target)
        } else {
            MicCard(
                title = "Deixe o app te ouvir",
                message = "Libere o microfone para o app conferir o que você toca. Nada é gravado nem enviado.",
                button = "Permitir microfone",
                onClick = onAskMic,
            )
        }
    }
}
