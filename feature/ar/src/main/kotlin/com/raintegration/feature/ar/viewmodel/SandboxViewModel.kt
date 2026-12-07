package com.raintegration.feature.ar.viewmodel

import com.raintegration.feature.ar.state.SandboxUiState
import com.raintegration.feature.ar.state.ToyShape
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SandboxViewModel : ViewModel() {
    private val _state = MutableStateFlow(SandboxUiState())
    val state: StateFlow<SandboxUiState> = _state.asStateFlow()

    fun onCameraState(granted: Boolean) {
        _state.update { if (it.cameraGranted == granted) it else it.copy(cameraGranted = granted) }
    }

    fun onCameraRequested() {
        _state.update { it.copy(cameraRequested = true) }
    }

    fun onSessionFailed(message: String) {
        _state.update { it.copy(failure = message) }
    }

    fun onRetry() {
        _state.update { it.copy(failure = null, cameraGranted = null, attempt = it.attempt + 1) }
    }

    fun onShape(shape: ToyShape) {
        _state.update { it.copy(shape = shape) }
    }

    fun onTint(tint: Int) {
        _state.update { it.copy(tint = tint) }
    }

    fun onToggleSound() {
        _state.update { it.copy(muted = !it.muted) }
    }

    fun onCamera(front: Boolean) {
        _state.update { if (it.frontCamera == front) it else it.copy(frontCamera = front) }
    }

    fun onSwitchCamera() {
        _state.update { it.copy(frontCamera = !it.frontCamera) }
    }
}
