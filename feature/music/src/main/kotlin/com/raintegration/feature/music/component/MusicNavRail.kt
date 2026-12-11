package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.component.BrandMark
import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.state.MusicTab
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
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

@Composable
internal fun MusicNavRail(tab: MusicTab, onTab: (MusicTab) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(96.dp)
            .background(RaColors.StageDeep)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 16.dp)
            .selectableGroup(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        BrandMark(modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        MusicTab.entries.forEach { item ->
            val selected = item == tab
            val tint by animateColorAsState(if (selected) RaColors.White else RaColors.StageMuted, label = "railTint")
            Column(
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Tab,
                    onClick = { onTab(item) },
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 56.dp, height = 36.dp)
                        .clip(RoundedCornerShape(RaRadius.Pill))
                        .background(
                            if (selected) {
                                Brush.verticalGradient(listOf(RaColors.Accent, RaColors.AccentDeep))
                            } else {
                                Brush.verticalGradient(listOf(RaColors.StageDeep, RaColors.StageDeep))
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    TabGlyph(tab = item, color = tint, modifier = Modifier.size(22.dp))
                }
                Text(
                    item.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) RaColors.StageText else RaColors.StageMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}
