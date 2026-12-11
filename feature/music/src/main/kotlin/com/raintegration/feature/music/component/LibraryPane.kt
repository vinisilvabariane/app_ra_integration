package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.state.LibraryTopic
import com.raintegration.feature.music.state.MusicLayout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun LibraryPane(onTopic: (LibraryTopic) -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= MusicLayout.TwoColumns) 4 else 2
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Escolha um assunto para estudar com calma. Tudo aqui também aparece nas lições da trilha.",
                style = MaterialTheme.typography.bodyMedium,
                color = RaColors.StageMuted,
                modifier = Modifier.padding(bottom = 4.dp),
            )
            LibraryTopic.entries.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { topic ->
                        TopicCard(topic = topic, onClick = { onTopic(topic) }, modifier = Modifier.weight(1f))
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
