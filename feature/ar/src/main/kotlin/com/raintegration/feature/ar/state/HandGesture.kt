package com.raintegration.feature.ar.state

enum class HandGesture(val label: String) {
    NONE("Mostre a mão para a câmera"),
    OPEN("Mão aberta · faça pinça para pegar"),
    PINCH("Movendo o modelo"),
    FIST("Girando o modelo"),
    ZOOM("Aproximando com as duas mãos"),
}
