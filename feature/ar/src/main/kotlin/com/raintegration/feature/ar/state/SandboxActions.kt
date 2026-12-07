package com.raintegration.feature.ar.state

data class SandboxActions(
    val onClose: () -> Unit,
    val onCameraState: (Boolean) -> Unit,
    val onCameraRequested: () -> Unit,
    val onSessionFailed: (String) -> Unit,
    val onRetry: () -> Unit,
    val onShape: (ToyShape) -> Unit,
    val onTint: (Int) -> Unit,
    val onToggleSound: () -> Unit,
    val onSwitchCamera: () -> Unit,
)
