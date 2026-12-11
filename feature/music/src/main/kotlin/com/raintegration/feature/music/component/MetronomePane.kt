package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.helper.MetronomePlayer
import com.raintegration.feature.music.policy.MetronomePolicy
import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
internal fun MetronomePane(
    player: MetronomePlayer,
    bpm: Int,
    beats: Int,
    ticking: Boolean,
    onBpm: (Int) -> Unit,
    onBeats: (Int) -> Unit,
    onTicking: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var frames by remember { mutableLongStateOf(-1L) }
    val taps = remember { mutableListOf<Long>() }
    LaunchedEffect(ticking, bpm, beats) {
        frames = -1L
        while (ticking) {
            withFrameMillis { }
            frames = player.playedFrames()
        }
    }
    val perBeat = player.framesPerBeat
    val beat = if (ticking && frames >= 0L && perBeat > 0L) MetronomePolicy.beatAt(frames, perBeat) else null
    val phase = if (beat != null) MetronomePolicy.phase(frames, perBeat) else 0f
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        StagePanel {
            BeatPulse(beats = beats, beat = beat, phase = phase)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    bpm.toString(),
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 64.sp, lineHeight = 68.sp),
                    color = RaColors.StageText,
                )
                Text(
                    "BPM",
                    style = MaterialTheme.typography.titleSmall,
                    color = RaColors.AccentSoft,
                    modifier = Modifier.padding(start = 6.dp, bottom = 12.dp),
                )
            }
            Text(MetronomePolicy.tempoName(bpm), style = MaterialTheme.typography.titleSmall, color = RaColors.StageMuted)
            Slider(
                value = bpm.toFloat(),
                onValueChange = { onBpm(it.roundToInt()) },
                valueRange = MetronomePolicy.MIN_BPM.toFloat()..MetronomePolicy.MAX_BPM.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = RaColors.AccentSoft,
                    activeTrackColor = RaColors.Accent,
                    inactiveTrackColor = RaColors.StageLine,
                ),
                modifier = Modifier.padding(top = 4.dp),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(-5, -1, 1, 5).forEach { step ->
                    StageButton(
                        text = if (step > 0) "+$step" else "−${-step}",
                        onClick = { onBpm(bpm + step) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "COMPASSO",
            style = MaterialTheme.typography.labelSmall,
            color = RaColors.StageMuted,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp, start = 4.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MetronomePolicy.METERS.forEach { (count, label) ->
                ChoiceChip(
                    label = label,
                    selected = count == beats,
                    onClick = { onBeats(count) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StageButton(
                text = if (ticking) "Parar" else "Começar",
                onClick = { onTicking(!ticking) },
                filled = true,
                modifier = Modifier.weight(1f),
            )
            StageButton(
                text = "Bater o tempo",
                onClick = {
                    val now = SystemClock.uptimeMillis()
                    if (taps.isNotEmpty() && now - taps.last() > MetronomePolicy.TAP_RESET_MS) taps.clear()
                    taps.add(now)
                    MetronomePolicy.tapTempo(taps)?.let(onBpm)
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}
