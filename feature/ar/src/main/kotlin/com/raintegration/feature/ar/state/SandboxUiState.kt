package com.raintegration.feature.ar.state

data class SandboxUiState(
    val cameraGranted: Boolean? = null,
    val cameraRequested: Boolean = false,
    val failure: String? = null,
    val attempt: Int = 0,
    val shape: ToyShape = ToyShape.CUBE,
    val tint: Int = DEFAULT_TINT,
    val muted: Boolean = false,
    val frontCamera: Boolean = true,
) {
    val stage: ArStage
        get() = when {
            failure != null -> ArStage.FAILED
            cameraGranted == null -> ArStage.CHECKING
            cameraGranted == false && cameraRequested -> ArStage.PERMISSION_DENIED
            cameraGranted == false -> ArStage.NEEDS_PERMISSION
            else -> ArStage.RUNNING
        }

    fun hint(hands: Int, hasSelection: Boolean): String = when {
        hands == 0 && frontCamera -> "Apoie o celular e mostre a mão para a câmera"
        hands == 0 -> "Coloque a mão na frente da câmera"
        hasSelection -> "Junte polegar e indicador para pegar · abra para soltar"
        else -> "Empurre com a mão · faça pinça para pegar · toque para criar"
    }

    private companion object {
        const val DEFAULT_TINT = 4
    }
}
