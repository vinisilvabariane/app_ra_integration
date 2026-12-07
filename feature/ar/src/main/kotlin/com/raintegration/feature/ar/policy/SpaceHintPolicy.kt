package com.raintegration.feature.ar.policy

internal object SpaceHintPolicy {
    fun hint(tracking: Boolean, items: Int, hands: Int, holding: Boolean): String = when {
        !tracking -> "Mova o celular devagar para o app se localizar"
        holding -> "Leve até o lugar e abra a mão para estacionar"
        items == 0 -> "Toque na tela para criar um objeto no espaço"
        hands == 0 -> "Mostre a mão na frente da câmera"
        else -> "Faça pinça num objeto para pegar · ande e ele fica onde você deixou"
    }
}
