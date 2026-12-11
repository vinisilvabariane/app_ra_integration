package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.state.OptionState
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
internal fun QuizOption(number: Int, text: String, state: OptionState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(RaRadius.Lg)
    val line by animateColorAsState(
        when (state) {
            OptionState.PICKED -> RaColors.Accent
            OptionState.RIGHT -> RaColors.Tune
            OptionState.WRONG -> RaColors.Far
            else -> RaColors.StageLine
        },
        label = "optionLine",
    )
    val fill by animateColorAsState(
        when (state) {
            OptionState.PICKED -> RaColors.StageHigh
            OptionState.RIGHT -> RaColors.Tune.copy(alpha = 0.16f)
            OptionState.WRONG -> RaColors.Far.copy(alpha = 0.16f)
            else -> RaColors.StageRaised
        },
        label = "optionFill",
    )
    val faded = state == OptionState.FADED
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(fill)
            .border(2.dp, line, shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(RaRadius.Md))
                .border(2.dp, line, RoundedCornerShape(RaRadius.Md)),
            contentAlignment = Alignment.Center,
        ) {
            Text(number.toString(), style = MaterialTheme.typography.labelMedium, color = if (faded) RaColors.StageLine else RaColors.StageMuted)
        }
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            color = if (faded) RaColors.StageMuted else RaColors.StageText,
            modifier = Modifier.padding(start = 14.dp),
        )
    }
}
