package com.raintegration.feature.ar.viewmodel

import com.raintegration.feature.ar.state.ArExperienceUiState
import com.raintegration.feature.ar.state.ArMode
import com.raintegration.feature.ar.state.ArModel
import com.raintegration.feature.ar.state.ArModels
import com.raintegration.feature.ar.state.ArSupport
import com.raintegration.feature.ar.state.HandGesture
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ArExperienceViewModel : ViewModel() {
    private val _state = MutableStateFlow(ArExperienceUiState())
    val state: StateFlow<ArExperienceUiState> = _state.asStateFlow()

    fun start(mode: ArMode, model: ArModel, available: List<ArModel> = ArModels.all) {
        _state.value = ArExperienceUiState(
            mode = mode,
            model = if (mode == ArMode.QR) null else model,
            available = available,
        )
    }

    fun onSupport(support: ArSupport) {
        _state.update { if (it.support == support) it else it.copy(support = support) }
    }

    fun onCameraState(granted: Boolean) {
        _state.update { if (it.cameraGranted == granted) it else it.copy(cameraGranted = granted) }
    }

    fun onCameraRequested() {
        _state.update { it.copy(cameraRequested = true) }
    }

    fun onFound(found: Boolean) {
        _state.update { if (it.found == found) it else it.copy(found = found) }
    }

    fun onQr(raw: String) {
        val resolved = _state.value.resolveQr(raw)
        _state.update {
            when {
                resolved == null -> it.copy(unknownCode = raw)
                it.qrModels.any { placed -> placed.id == resolved.id } -> it.copy(model = resolved, unknownCode = null)
                else -> it.copy(model = resolved, qrModels = it.qrModels + resolved, unknownCode = null)
            }
        }
    }

    fun onRescan() {
        _state.update { it.copy(model = null, qrModels = emptyList(), unknownCode = null) }
    }

    fun onSessionFailed(message: String?) {
        _state.update { it.copy(failure = message ?: "Falha desconhecida ao iniciar a câmera de AR.") }
    }

    fun onTrackingHint(hint: String?) {
        _state.update { if (it.trackingHint == hint) it else it.copy(trackingHint = hint) }
    }

    fun onHandGesture(gesture: HandGesture) {
        _state.update { if (it.handGesture == gesture) it else it.copy(handGesture = gesture) }
    }

    fun onRetry() {
        _state.update { it.copy(failure = null, support = ArSupport.CHECKING, cameraGranted = null, attempt = it.attempt + 1) }
    }

    fun onViewer() {
        _state.update {
            it.copy(
                mode = ArMode.VIEWER,
                model = it.model ?: it.available.firstOrNull() ?: ArModels.default,
                failure = null,
                trackingHint = null,
                found = false,
            )
        }
    }
}
