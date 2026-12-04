package com.raintegration.feature.ar.model

import com.raintegration.feature.ar.state.ToyShape

class ToyBody(val id: Int, val shape: ToyShape, val tint: Int, var scale: Float, val bornAtMs: Long) {
    var x = 0f
    var y = 0f
    var z = 0f
    var qx = 0f
    var qy = 0f
    var qz = 0f
    var qw = 1f
    var impactAtMs = Long.MIN_VALUE
    var impactSpeed = 0f
}
