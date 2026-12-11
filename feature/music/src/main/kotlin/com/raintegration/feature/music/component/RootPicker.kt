package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.policy.TheoryPolicy
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
internal fun RootPicker(selected: Int, onPick: (Int) -> Unit, modifier: Modifier = Modifier) {
    val active = TheoryPolicy.pc(selected)
    val naturals = listOf(0, 2, 4, 5, 7, 9, 11)
    val sharps = listOf(1 to 1, 3 to 2, 6 to 4, 8 to 5, 10 to 6)
    val frame = RoundedCornerShape(RaRadius.Lg)
    val whiteShape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = RaRadius.Md, bottomEnd = RaRadius.Md)
    val blackShape = RoundedCornerShape(bottomStart = RaRadius.Sm, bottomEnd = RaRadius.Sm)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(112.dp)
            .clip(frame)
            .background(RaColors.StageDeep)
            .border(1.dp, RaColors.StageLine, frame)
            .padding(6.dp)
            .selectableGroup(),
    ) {
        val gap = 4.dp
        val key = (maxWidth - gap * 6) / 7
        val black = key * 0.62f
        naturals.forEachIndexed { index, pc ->
            val on = pc == active
            val fill by animateColorAsState(if (on) RaColors.Accent else RaColors.StageText, label = "whiteKey")
            val ink by animateColorAsState(if (on) RaColors.White else RaColors.Stage, label = "whiteInk")
            Box(
                modifier = Modifier
                    .offset(x = (key + gap) * index)
                    .width(key)
                    .fillMaxHeight()
                    .clip(whiteShape)
                    .background(fill)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.RadioButton,
                        onClick = { onPick(pc) },
                    )
                    .padding(bottom = 10.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Text(TheoryPolicy.noteName(pc), style = MaterialTheme.typography.titleSmall, color = ink, maxLines = 1)
            }
        }
        sharps.forEach { (pc, slot) ->
            val on = pc == active
            val fill by animateColorAsState(if (on) RaColors.Accent else RaColors.StageRaised, label = "blackKey")
            Box(
                modifier = Modifier
                    .offset(x = (key + gap) * slot - gap / 2 - black / 2)
                    .width(black)
                    .height(60.dp)
                    .clip(blackShape)
                    .background(fill)
                    .border(1.dp, if (on) RaColors.AccentSoft else RaColors.StageLine, blackShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.RadioButton,
                        onClick = { onPick(pc) },
                    )
                    .padding(bottom = 6.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Text(
                    TheoryPolicy.noteName(pc),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (on) RaColors.White else RaColors.StageMuted,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}
