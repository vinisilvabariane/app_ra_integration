package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.model.Chord
import com.raintegration.feature.music.model.ChordType
import com.raintegration.feature.music.model.Instrument
import com.raintegration.feature.music.policy.CagedPolicy
import com.raintegration.feature.music.policy.TheoryPolicy
import com.raintegration.feature.music.state.MusicLayout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun CagedPane(root: Int, onRoot: (Int) -> Unit, onPlay: (List<Int>) -> Unit, modifier: Modifier = Modifier) {
    val shapes = remember(root) { CagedPolicy.shapes(root) }
    val strings = Instrument.GUITAR.strings
    val name = TheoryPolicy.noteName(root)
    Column(modifier = modifier.fillMaxWidth()) {
        StagePanel {
            Text(
                "O que é o CAGED?",
                style = MaterialTheme.typography.titleLarge,
                color = RaColors.StageText,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "Todo acorde maior pode ser tocado com cinco desenhos que vêm dos acordes abertos C, A, G, E e D. " +
                    "Eles se encaixam um depois do outro e cobrem o braço inteiro. Escolha a tônica e veja as cinco formas de $name.",
                style = MaterialTheme.typography.bodyMedium,
                color = RaColors.StageMuted,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CagedPolicy.ORDER.forEachIndexed { index, letter ->
                    Text(
                        letter,
                        style = MaterialTheme.typography.titleLarge,
                        color = RaColors.Near,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    if (index < CagedPolicy.ORDER.lastIndex) {
                        Text("→", style = MaterialTheme.typography.titleMedium, color = RaColors.StageMuted)
                    }
                }
            }
        }
        SectionTitle("Tônica")
        RootPicker(selected = root, onPick = onRoot)
        SectionTitle("As cinco formas de $name", hint = "Da mais grave para a mais aguda · toque para ouvir")
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columns = when {
                maxWidth >= MusicLayout.TwoColumns -> 5
                maxWidth >= MusicLayout.RailWidth -> 3
                else -> 2
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                shapes.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { caged ->
                            CagedCard(caged = caged, strings = strings, root = root, onClick = { onPlay(caged.shape.midis) }, modifier = Modifier.weight(1f))
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
        SectionTitle("Todas as notas de $name no braço", hint = "Amarelo = tônica · arraste para o lado")
        Fretboard(
            strings = strings,
            notes = TheoryPolicy.chordNotes(Chord(root, ChordType.MAJOR)),
            root = root,
            frets = TheoryPolicy.FRETBOARD_FRETS,
            fretted = true,
        )
        Spacer(Modifier.height(8.dp))
    }
}
