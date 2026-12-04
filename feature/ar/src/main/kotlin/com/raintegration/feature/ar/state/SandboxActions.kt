package com.raintegration.feature.ar.state

data class SandboxActions(
    val onClose: () -> Unit,
    val onSupport: (ArSupport) -> Unit,
    val onCameraState: (Boolean) -> Unit,
    val onCameraRequested: () -> Unit,
    val onSessionFailed: (String?) -> Unit,
    val onTrackingHint: (String?) -> Unit,
    val onSurface: (Boolean) -> Unit,
    val onRetry: () -> Unit,
    val onShape: (ToyShape) -> Unit,
    val onTint: (Int) -> Unit,
    val onToggleSound: () -> Unit,
)
