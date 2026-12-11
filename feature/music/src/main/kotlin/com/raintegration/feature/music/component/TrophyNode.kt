package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.state.LearnGlyphKind
import com.raintegration.feature.music.state.MusicLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
internal fun TrophyNode(complete: Boolean, shift: Dp, modifier: Modifier = Modifier) {
    val face = if (complete) RaColors.Near else RaColors.StageHigh
    Box(
        modifier = modifier.offset(x = shift).padding(top = MusicLayout.NodeCenter - 34.dp).size(68.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(64.dp).offset(y = 5.dp).clip(CircleShape).background(lerp(face, RaColors.StageDeep, 0.5f)))
        Box(
            Modifier.size(64.dp).clip(CircleShape).background(Brush.verticalGradient(listOf(lerp(face, RaColors.White, 0.2f), face))),
            contentAlignment = Alignment.Center,
        ) {
            LearnGlyph(LearnGlyphKind.TROPHY, if (complete) RaColors.StageDeep else RaColors.StageMuted, Modifier.size(32.dp))
        }
    }
}
