package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
internal fun <T> OptionStrip(
    items: List<T>,
    selected: T,
    title: (T) -> String,
    onPick: (T) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: (T) -> String? = { null },
) {
    val state = rememberLazyListState()
    val index = items.indexOf(selected)
    LaunchedEffect(index) {
        if (index >= 0) state.animateScrollToItem((index - 1).coerceAtLeast(0))
    }
    LazyRow(
        state = state,
        modifier = modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(items) { position, item ->
            val on = position == index
            val shape = RoundedCornerShape(RaRadius.Md)
            val ink by animateColorAsState(if (on) RaColors.White else RaColors.StageText, label = "optionInk")
            val fill = if (on) {
                Brush.linearGradient(listOf(RaColors.Accent, RaColors.AccentDeep))
            } else {
                Brush.linearGradient(listOf(RaColors.StageRaised, RaColors.StageRaised))
            }
            Column(
                modifier = Modifier
                    .widthIn(min = 72.dp)
                    .clip(shape)
                    .background(fill)
                    .border(1.dp, if (on) RaColors.AccentSoft.copy(alpha = 0.5f) else RaColors.StageLine, shape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.RadioButton,
                        onClick = { onPick(item) },
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(title(item), style = MaterialTheme.typography.titleMedium, color = ink, maxLines = 1)
                subtitle(item)?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (on) RaColors.White.copy(alpha = 0.8f) else RaColors.StageMuted,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
