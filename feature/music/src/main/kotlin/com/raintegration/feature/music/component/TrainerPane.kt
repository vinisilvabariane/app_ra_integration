package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.helper.TrainerSession
import com.raintegration.feature.music.model.TrainerRange
import com.raintegration.feature.music.policy.TrainerPolicy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun TrainerPane(
    session: TrainerSession,
    range: TrainerRange,
    onRange: (TrainerRange) -> Unit,
    onListen: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TrainerRange.entries.forEach { item ->
                ChoiceChip(label = item.label, selected = item == range, onClick = { onRange(item) }, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(20.dp))
        StagePanel {
            TargetNote(midi = session.target, progress = session.progress, done = session.done)
            Text(
                text = TrainerPolicy.advice(session.cents, session.done),
                style = MaterialTheme.typography.titleMedium,
                color = if (session.done || session.cents?.let(TrainerPolicy::onPitch) == true) RaColors.Tune else RaColors.StageText,
                modifier = Modifier.padding(top = 16.dp, bottom = 14.dp),
            )
            PitchTrail(session = session)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("mais grave ↓", style = MaterialTheme.typography.labelSmall, color = RaColors.StageMuted)
                Text("↑ mais agudo", style = MaterialTheme.typography.labelSmall, color = RaColors.StageMuted)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatPill(label = "ACERTOS", value = session.hits, modifier = Modifier.weight(1f))
            StatPill(label = "SEQUÊNCIA", value = session.streak, modifier = Modifier.weight(1f))
            StatPill(label = "RECORDE", value = session.best, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StageButton(text = "Ouvir a nota", onClick = onListen, filled = true, modifier = Modifier.weight(1f))
            StageButton(text = "Pular", onClick = onSkip, modifier = Modifier.weight(1f))
        }
    }
}
