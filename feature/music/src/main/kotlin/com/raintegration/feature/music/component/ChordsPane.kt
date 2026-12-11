package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.model.Chord
import com.raintegration.feature.music.model.ChordType
import com.raintegration.feature.music.model.Instrument
import com.raintegration.feature.music.model.MusicStyle
import com.raintegration.feature.music.policy.ChordShapePolicy
import com.raintegration.feature.music.policy.TheoryPolicy
import com.raintegration.feature.music.state.MusicLayout
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
internal fun ChordsPane(
    instrument: Instrument,
    chord: Chord,
    voicing: Int,
    style: MusicStyle,
    onInstrument: (Instrument) -> Unit,
    onChord: (Chord) -> Unit,
    onVoicing: (Int) -> Unit,
    onStyle: (MusicStyle) -> Unit,
    onPlayChord: (List<Int>) -> Unit,
    onArpeggio: (List<Int>) -> Unit,
    onProgression: (List<List<Int>>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val fretted = if (instrument.strings.isEmpty()) Instrument.GUITAR else instrument
    val strings = fretted.strings
    val shapes = remember(strings, chord) { ChordShapePolicy.shapes(strings, chord) }
    val shape = shapes.getOrNull(voicing.coerceAtMost(shapes.lastIndex.coerceAtLeast(0)))
    val progression = remember(chord.root, style) { TheoryPolicy.progression(chord.root, style) }
    val progressionShapes = remember(strings, progression) {
        progression.map { ChordShapePolicy.shapes(strings, it, 1).firstOrNull() }
    }
    val pickers: @Composable () -> Unit = {
        Column {
            OptionStrip(
                items = Instrument.entries.filter { it.strings.isNotEmpty() },
                selected = fretted,
                title = { it.label },
                subtitle = { "${it.strings.size} cordas" },
                onPick = onInstrument,
            )
            SectionTitle("Tônica")
            RootPicker(selected = chord.root, onPick = { onChord(chord.copy(root = it)) })
            SectionTitle("Tipo de acorde")
            OptionStrip(
                items = ChordType.entries,
                selected = chord.type,
                title = { TheoryPolicy.chordName(Chord(chord.root, it)) },
                subtitle = { it.label },
                onPick = { onChord(chord.copy(type = it)) },
            )
        }
    }
    val card: @Composable () -> Unit = {
        StagePanel {
            AnimatedContent(
                targetState = TheoryPolicy.chordName(chord),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "chordName",
                modifier = Modifier.fillMaxWidth(),
            ) { name ->
                Text(
                    name,
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp, lineHeight = 46.sp),
                    color = RaColors.StageText,
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Text(
                chord.type.label,
                style = MaterialTheme.typography.titleSmall,
                color = RaColors.AccentSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            )
            NoteStrip(
                names = TheoryPolicy.chordNotes(chord).map { TheoryPolicy.noteName(it) },
                degrees = chord.type.intervals.map { TheoryPolicy.chordDegree(it) },
            )
            Spacer(Modifier.height(14.dp))
            if (shape == null) {
                Text(
                    "Esse acorde não tem uma posição confortável no ${fretted.label.lowercase()}. Tente outro tipo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RaColors.StageMuted,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            } else {
                ChordDiagram(shape = shape, strings = strings, root = chord.root)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StageButton(text = "‹", onClick = { onVoicing((voicing - 1).coerceAtLeast(0)) }, modifier = Modifier.width(52.dp))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Posição ${shapes.indexOf(shape) + 1} de ${shapes.size}",
                            style = MaterialTheme.typography.titleSmall,
                            color = RaColors.StageText,
                        )
                        Text(
                            if (shape.lowest <= 0) "Cordas soltas" else "A partir da casa ${shape.lowest}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RaColors.StageMuted,
                        )
                    }
                    StageButton(text = "›", onClick = { onVoicing((voicing + 1).coerceAtMost(shapes.lastIndex)) }, modifier = Modifier.width(52.dp))
                }
                SectionTitle("Tablatura", hint = ChordShapePolicy.tab(shape))
                TabStaff(columns = listOf(shape.frets), strings = strings)
                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StageButton(text = "Tocar acorde", onClick = { onPlayChord(shape.midis) }, filled = true, modifier = Modifier.weight(1f))
                    StageButton(text = "Arpejo", onClick = { onArpeggio(shape.midis) }, modifier = Modifier.weight(1f))
                }
            }
        }
    }
    val styles: @Composable () -> Unit = {
        Column {
            SectionTitle("Progressões por estilo", hint = "No tom de ${TheoryPolicy.noteName(chord.root)}")
            OptionStrip(
                items = MusicStyle.entries,
                selected = style,
                title = { it.label },
                subtitle = { it.formula },
                onPick = onStyle,
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                progression.forEach { step ->
                    val active = step == chord
                    val outline = RoundedCornerShape(RaRadius.Lg)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(outline)
                            .background(if (active) RaColors.StageHigh else RaColors.StageRaised)
                            .border(1.dp, if (active) RaColors.Accent else RaColors.StageLine, outline)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Button,
                                onClick = { onChord(step) },
                            )
                            .padding(vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(TheoryPolicy.chordName(step), style = MaterialTheme.typography.titleMedium, color = RaColors.StageText, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            TabStaff(columns = progressionShapes.map { it?.frets ?: List(strings.size) { -1 } }, strings = strings)
            Spacer(Modifier.height(12.dp))
            StageButton(
                text = "Tocar progressão",
                onClick = { onProgression(progressionShapes.mapIndexed { index, it -> it?.midis ?: TheoryPolicy.voiced(progression[index]) }) },
                filled = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        if (maxWidth >= MusicLayout.TwoColumns) {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    pickers()
                    styles()
                }
                Column(modifier = Modifier.weight(1f)) { card() }
            }
        } else {
            Column {
                pickers()
                Spacer(Modifier.height(18.dp))
                card()
                styles()
            }
        }
    }
}
