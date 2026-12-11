package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.model.CagedShape
import com.raintegration.feature.music.policy.CagedPolicy
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun CagedCard(caged: CagedShape, strings: List<Int>, root: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(RaRadius.Lg)
    Column(
        modifier = modifier
            .clip(shape)
            .background(RaColors.StageRaised)
            .border(1.dp, RaColors.StageLine, shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Forma de ${caged.letter}", style = MaterialTheme.typography.titleMedium, color = RaColors.StageText)
        Text(
            "Tônica: ${CagedPolicy.stringLabel(caged.rootString)}, casa ${caged.rootFret}",
            style = MaterialTheme.typography.labelSmall,
            color = RaColors.StageMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        ChordDiagram(shape = caged.shape, strings = strings, root = root, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
    }
}
