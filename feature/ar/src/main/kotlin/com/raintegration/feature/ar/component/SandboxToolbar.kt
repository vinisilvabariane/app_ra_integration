package com.raintegration.feature.ar.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.ar.policy.ToyPhysicsPolicy
import com.raintegration.feature.ar.state.ToyShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
internal fun SandboxToolbar(
    shape: ToyShape,
    tint: Int,
    count: Int,
    hasSelection: Boolean,
    muted: Boolean,
    onShape: (ToyShape) -> Unit,
    onTint: (Int) -> Unit,
    onThrow: () -> Unit,
    onDelete: () -> Unit,
    onClear: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = RaColors.Toys
    Column(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(RaRadius.Lg))
            .background(RaColors.Overlay)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToyShape.entries.forEach { option ->
                ToyShapeChip(
                    shape = option,
                    tint = colors[tint % colors.size],
                    selected = option == shape,
                    onClick = { onShape(option) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            colors.forEachIndexed { index, color ->
                ToyTintDot(color = color, label = "Cor ${index + 1}", selected = index == tint, onClick = { onTint(index) })
            }
            Text(
                text = "$count/${ToyPhysicsPolicy.MAX_BODIES}",
                style = MaterialTheme.typography.labelMedium,
                color = RaColors.White.copy(alpha = 0.7f),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SandboxActionButton(text = "Lançar bola", onClick = onThrow, primary = true, modifier = Modifier.weight(1.4f))
            SandboxActionButton(text = "Apagar", onClick = onDelete, enabled = hasSelection, modifier = Modifier.weight(1f))
            SandboxActionButton(text = "Limpar", onClick = onClear, enabled = count > 0, modifier = Modifier.weight(1f))
            SandboxActionButton(text = if (muted) "Som off" else "Som on", onClick = onToggleSound, modifier = Modifier.weight(1f))
        }
    }
}
