package com.raintegration.feature.music.component

import com.raintegration.feature.music.helper.HapticPlayer
import com.raintegration.feature.music.helper.PitchTracker
import com.raintegration.feature.music.model.Instrument
import com.raintegration.feature.music.policy.HapticPolicy
import com.raintegration.feature.music.policy.NotePolicy
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun TunerPane(
    tracker: PitchTracker,
    instrument: Instrument,
    onInstrument: (Instrument) -> Unit,
    onPlay: (Int) -> Unit,
    haptics: HapticPlayer,
    haptic: Boolean,
    onHaptic: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reading = tracker.reading
    val chromatic = instrument.strings.isEmpty()
    if (haptic) {
        LaunchedEffect(Unit) {
            while (isActive) {
                val pulse = HapticPolicy.pulse(tracker.reading?.cents)
                if (pulse == null) {
                    delay(HapticPolicy.IDLE_MS)
                } else {
                    haptics.play(pulse)
                    delay(HapticPolicy.period(pulse))
                }
            }
        }
        DisposableEffect(Unit) { onDispose { haptics.stop() } }
    }
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Instrument.entries.forEach { item ->
                ChoiceChip(label = item.label, selected = item == instrument, onClick = { onInstrument(item) })
            }
        }
        Spacer(Modifier.height(20.dp))
        StagePanel {
            TunerDial(cents = reading?.cents)
            NoteBadge(reading = reading, chromatic = chromatic, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(18.dp))
            LevelMeter(level = tracker.level, modifier = Modifier.padding(horizontal = 32.dp))
        }
        Spacer(Modifier.height(22.dp))
        HapticToggle(on = haptic, cents = reading?.cents, available = haptics.available, onToggle = onHaptic)
        Spacer(Modifier.height(18.dp))
        if (!chromatic) {
            StringRow(
                strings = instrument.strings,
                active = reading?.midi,
                inTune = reading != null && NotePolicy.inTune(reading.cents),
                onPlay = onPlay,
            )
        }
    }
}
