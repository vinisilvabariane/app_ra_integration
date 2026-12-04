package com.raintegration.feature.ar.state

data class SandboxUiState(
    val support: ArSupport = ArSupport.CHECKING,
    val cameraGranted: Boolean? = null,
    val cameraRequested: Boolean = false,
    val failure: String? = null,
    val trackingHint: String? = null,
    val attempt: Int = 0,
    val surfaceFound: Boolean = false,
    val shape: ToyShape = ToyShape.CUBE,
    val tint: Int = DEFAULT_TINT,
    val muted: Boolean = false,
) {
    val stage: ArStage
        get() = when {
            failure != null -> ArStage.FAILED
            support == ArSupport.CHECKING -> ArStage.CHECKING
            support == ArSupport.UNSUPPORTED -> ArStage.UNSUPPORTED
            support == ArSupport.FAILED -> ArStage.FAILED
            support == ArSupport.NEEDS_INSTALL -> ArStage.NEEDS_INSTALL
            cameraGranted == null -> ArStage.CHECKING
            cameraGranted == false && cameraRequested -> ArStage.PERMISSION_DENIED
            cameraGranted == false -> ArStage.NEEDS_PERMISSION
            else -> ArStage.RUNNING
        }

    fun hint(placed: Boolean, hasSelection: Boolean): String = when {
        trackingHint != null -> trackingHint
        !surfaceFound && !placed -> "Mova o celular devagar, apontando para o chão ou uma mesa"
        !placed -> "Toque na superfície para montar o playground"
        hasSelection -> "Arraste para mover · dois dedos giram e mudam o tamanho"
        else -> "Toque para criar · arraste um objeto para pegar e empilhar"
    }

    private companion object {
        const val DEFAULT_TINT = 4
    }
}
