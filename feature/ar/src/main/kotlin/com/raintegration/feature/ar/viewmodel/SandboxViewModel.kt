package com.raintegration.feature.ar.viewmodel

import com.raintegration.feature.ar.state.ArSupport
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

    fun onSupport(support: ArSupport) {
        _state.update { if (it.support == support) it else it.copy(support = support) }
    }

    fun onCameraState(granted: Boolean) {
        _state.update { if (it.cameraGranted == granted) it else it.copy(cameraGranted = granted) }
    }

    fun onCameraRequested() {
        _state.update { it.copy(cameraRequested = true) }
    }

    fun onSessionFailed(message: String?) {
        _state.update { it.copy(failure = message ?: "Falha desconhecida ao iniciar a câmera de AR.") }
    }

    fun onTrackingHint(hint: String?) {
        _state.update { if (it.trackingHint == hint) it else it.copy(trackingHint = hint) }
    }

    fun onSurface(found: Boolean) {
        _state.update { if (it.surfaceFound == found) it else it.copy(surfaceFound = found) }
    }

    fun onRetry() {
        _state.update { it.copy(failure = null, support = ArSupport.CHECKING, cameraGranted = null, attempt = it.attempt + 1) }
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
}
