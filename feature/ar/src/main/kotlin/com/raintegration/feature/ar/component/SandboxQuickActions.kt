package com.raintegration.feature.ar.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
internal fun SandboxQuickActions(
    muted: Boolean,
    frontCamera: Boolean,
    onToggleSound: () -> Unit,
    onSwitchCamera: (() -> Unit)?,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(RaRadius.Pill))
            .background(RaColors.Overlay)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        SandboxActionButton(text = "Menu", onClick = onMenu)
        if (onSwitchCamera != null) {
            SandboxActionButton(text = if (frontCamera) "Usar traseira" else "Usar frontal", onClick = onSwitchCamera)
        }
        SandboxActionButton(text = if (muted) "Som off" else "Som on", onClick = onToggleSound)
    }
}
