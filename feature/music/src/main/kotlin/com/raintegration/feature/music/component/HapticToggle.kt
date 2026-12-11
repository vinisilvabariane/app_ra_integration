package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.policy.HapticPolicy
import com.raintegration.feature.music.policy.NotePolicy
import com.raintegration.feature.music.state.LearnGlyphKind
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun HapticToggle(on: Boolean, cents: Float?, available: Boolean, onToggle: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val knob by animateDpAsState(if (on) 22.dp else 0.dp, spring(), label = "hapticKnob")
    val track by animateColorAsState(if (on) RaColors.Tune else RaColors.StageHigh, label = "hapticTrack")
    val shape = RoundedCornerShape(RaRadius.Xl)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(RaColors.StageRaised)
            .border(1.dp, if (on) RaColors.Tune else RaColors.StageLine, shape)
            .toggleable(value = on, enabled = available, role = Role.Switch, onValueChange = onToggle)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LearnGlyph(LearnGlyphKind.VIBRATE, if (on) RaColors.Tune else RaColors.AccentSoft, Modifier.size(28.dp))
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text("Afinar pela vibração", style = MaterialTheme.typography.titleMedium, color = RaColors.StageText)
                Text(
                    if (available) "Para quem não escuta bem: o celular vibra e diz se a corda está grave, aguda ou afinada." else "Este aparelho não vibra.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RaColors.StageMuted,
                )
            }
            Box(
                modifier = Modifier.size(width = 50.dp, height = 28.dp).clip(RoundedCornerShape(RaRadius.Pill)).background(track).padding(3.dp),
            ) {
                Box(Modifier.offset(x = knob).size(22.dp).clip(CircleShape).background(RaColors.White))
            }
        }
        AnimatedVisibility(visible = on) {
            val tint = when {
                cents == null -> RaColors.StageMuted
                NotePolicy.inTune(cents) -> RaColors.Tune
                else -> RaColors.Near
            }
            Column(modifier = Modifier.fillMaxWidth().padding(top = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    when {
                        cents == null -> "…"
                        NotePolicy.inTune(cents) -> "AFINADO"
                        cents < 0f -> "GRAVE ↑"
                        else -> "AGUDO ↓"
                    },
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp),
                    color = tint,
                    textAlign = TextAlign.Center,
                )
                Text(
                    HapticPolicy.meaning(cents),
                    style = MaterialTheme.typography.bodyMedium,
                    color = RaColors.StageText,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
