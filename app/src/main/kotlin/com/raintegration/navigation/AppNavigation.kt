package com.raintegration.navigation

import com.raintegration.feature.ar.state.SandboxActions
import com.raintegration.feature.ar.view.SandboxScreen
import com.raintegration.feature.ar.viewmodel.SandboxViewModel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun AppNavigation(sandboxViewModel: SandboxViewModel, onClose: () -> Unit) {
    val state by sandboxViewModel.state.collectAsState()
    SandboxScreen(
        state = state,
        actions = SandboxActions(
            onClose = onClose,
            onSupport = sandboxViewModel::onSupport,
            onCameraState = sandboxViewModel::onCameraState,
            onCameraRequested = sandboxViewModel::onCameraRequested,
            onSessionFailed = sandboxViewModel::onSessionFailed,
            onTrackingHint = sandboxViewModel::onTrackingHint,
            onSurface = sandboxViewModel::onSurface,
            onRetry = sandboxViewModel::onRetry,
            onShape = sandboxViewModel::onShape,
            onTint = sandboxViewModel::onTint,
            onToggleSound = sandboxViewModel::onToggleSound,
        ),
    )
}
