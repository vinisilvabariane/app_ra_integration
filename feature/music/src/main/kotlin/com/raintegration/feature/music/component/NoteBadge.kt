package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.model.PitchReading
import com.raintegration.feature.music.policy.NotePolicy
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun NoteBadge(reading: PitchReading?, chromatic: Boolean, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedContent(
            targetState = reading?.midi,
            transitionSpec = {
                (fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy), initialScale = 0.8f)) togetherWith fadeOut()
            },
            label = "note",
        ) { midi ->
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = midi?.let(NotePolicy::letter) ?: "–",
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 84.sp, lineHeight = 88.sp),
                    color = RaColors.StageText,
                )
                if (midi != null) {
                    Text(
                        text = NotePolicy.octave(midi).toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = RaColors.StageMuted,
                        modifier = Modifier.padding(bottom = 14.dp, start = 2.dp),
                    )
                }
            }
        }
        val detail = reading?.let {
            val cents = it.cents.roundToInt()
            val sign = if (cents > 0) "+" else ""
            "${NotePolicy.solfege(it.midi)} · ${String.format(Locale.US, "%.1f", it.hz)} Hz · $sign$cents¢"
        } ?: if (chromatic) "Toque ou cante uma nota" else "Toque uma corda solta"
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = RaColors.StageMuted)
        reading?.let {
            Text(
                text = NotePolicy.advice(it.cents, chromatic),
                style = MaterialTheme.typography.titleMedium,
                color = if (NotePolicy.inTune(it.cents)) RaColors.Tune else RaColors.Near,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}
