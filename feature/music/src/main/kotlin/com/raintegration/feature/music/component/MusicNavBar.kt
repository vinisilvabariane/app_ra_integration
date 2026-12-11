package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.state.MusicTab
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun MusicNavBar(tab: MusicTab, onTab: (MusicTab) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().background(RaColors.StageDeep)) {
        HorizontalDivider(color = RaColors.StageLine, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 8.dp)
                .selectableGroup(),
        ) {
            MusicTab.entries.forEach { item ->
                val selected = item == tab
                val tint by animateColorAsState(if (selected) RaColors.White else RaColors.StageMuted, label = "navTint")
                val pill by animateDpAsState(
                    targetValue = if (selected) 56.dp else 32.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "navPill",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onTab(item) },
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .width(pill)
                            .height(32.dp)
                            .clip(RoundedCornerShape(RaRadius.Pill))
                            .background(
                                if (selected) {
                                    Brush.horizontalGradient(listOf(RaColors.Accent, RaColors.AccentDeep))
                                } else {
                                    Brush.horizontalGradient(listOf(RaColors.StageDeep, RaColors.StageDeep))
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        TabGlyph(tab = item, color = tint, modifier = Modifier.size(20.dp))
                    }
                    Text(
                        item.label,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                        color = if (selected) RaColors.StageText else RaColors.StageMuted,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}
