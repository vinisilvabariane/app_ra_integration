package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.model.Chord
import com.raintegration.feature.music.model.Instrument
import com.raintegration.feature.music.model.ScaleKind
import com.raintegration.feature.music.policy.NotePolicy
import com.raintegration.feature.music.policy.TheoryPolicy
import com.raintegration.feature.music.state.MusicLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ScalesPane(
    instrument: Instrument,
    root: Int,
    scale: ScaleKind,
    families: List<String>,
    onInstrument: (Instrument) -> Unit,
    onRoot: (Int) -> Unit,
    onScale: (ScaleKind) -> Unit,
    onPlayScale: (List<Int>) -> Unit,
    onPlayChord: (Chord) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shown = ScaleKind.entries.filter { it.family in families }
    val active = if (scale in shown) scale else shown.first()
    val fretted = if (instrument.strings.isEmpty()) Instrument.GUITAR else instrument
    val notes = remember(root, active) { TheoryPolicy.scaleNotes(root, active) }
    val field = remember(root, active) { TheoryPolicy.harmonicField(root, active) }
    val pickers: @Composable () -> Unit = {
        Column {
            SectionTitle("Tônica")
            RootPicker(selected = root, onPick = onRoot)
            shown.groupBy { it.family }.forEach { (family, kinds) ->
                SectionTitle(family)
                FlowRow(
                    modifier = Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    kinds.forEach { kind ->
                        ChoiceChip(label = kind.label, selected = kind == active, onClick = { onScale(kind) })
                    }
                }
            }
        }
    }
    val card: @Composable () -> Unit = {
        StagePanel {
            Text(
                "${TheoryPolicy.noteName(root)} ${active.label}",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp, lineHeight = 34.sp),
                color = RaColors.StageText,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "${NotePolicy.solfege(root)} · ${active.family}",
                style = MaterialTheme.typography.titleSmall,
                color = RaColors.AccentSoft,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            )
            Text(
                active.mood,
                style = MaterialTheme.typography.bodyMedium,
                color = RaColors.StageMuted,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 14.dp),
            )
            val degree = TheoryPolicy.MODES.indexOf(active)
            if (degree >= 0) {
                Text(
                    "Nasce no grau ${TheoryPolicy.roman(degree)} da escala maior · nota característica ${TheoryPolicy.modeColor(active)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = RaColors.Near,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                )
            }
            NoteStrip(
                names = notes.map { TheoryPolicy.noteName(it) },
                degrees = active.intervals.map { TheoryPolicy.degree(it, active) },
            )
            Text(
                "Fórmula: " + TheoryPolicy.steps(active).joinToString(" – "),
                style = MaterialTheme.typography.labelMedium,
                color = RaColors.StageMuted,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
            Spacer(Modifier.height(14.dp))
            StageButton(
                text = "Tocar escala",
                onClick = {
                    val start = TheoryPolicy.ROOT_OCTAVE_MIDI + 12 + root
                    val up = active.intervals.map { start + it } + (start + 12)
                    onPlayScale(up + up.dropLast(1).reversed())
                },
                filled = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    val board: @Composable () -> Unit = {
        Column {
            SectionTitle("No braço", hint = "Arraste para o lado · amarelo = tônica")
            FlowRow(
                modifier = Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Instrument.entries.filter { it.strings.isNotEmpty() }.forEach { item ->
                    ChoiceChip(label = item.label, selected = item == fretted, onClick = { onInstrument(item) })
                }
            }
            Spacer(Modifier.height(10.dp))
            Fretboard(
                strings = fretted.strings,
                notes = notes,
                root = root,
                frets = TheoryPolicy.FRETBOARD_FRETS,
                fretted = fretted != Instrument.VIOLIN,
            )
            if (field.isNotEmpty()) {
                SectionTitle("Campo harmônico", hint = "Toque para ouvir os acordes que combinam com essa escala")
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    field.forEachIndexed { index, chord ->
                        val outline = RoundedCornerShape(RaRadius.Lg)
                        Column(
                            modifier = Modifier
                                .widthIn(min = 72.dp)
                                .clip(outline)
                                .background(RaColors.StageRaised)
                                .border(1.dp, RaColors.StageLine, outline)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Button,
                                    onClick = { onPlayChord(chord) },
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(TheoryPolicy.roman(index), style = MaterialTheme.typography.labelSmall, color = RaColors.AccentSoft)
                            Text(
                                TheoryPolicy.chordName(chord),
                                style = MaterialTheme.typography.titleSmall,
                                color = RaColors.StageText,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        if (maxWidth >= MusicLayout.TwoColumns) {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Column(modifier = Modifier.weight(1f)) { pickers() }
                    Column(modifier = Modifier.weight(1f).padding(top = 20.dp)) { card() }
                }
                board()
            }
        } else {
            Column {
                pickers()
                Spacer(Modifier.height(18.dp))
                card()
                board()
            }
        }
    }
}
