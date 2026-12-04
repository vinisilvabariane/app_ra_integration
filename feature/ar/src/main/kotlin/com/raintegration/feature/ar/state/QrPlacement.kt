package com.raintegration.feature.ar.state

data class QrPlacement(val code: ScannedQr, val model: ArModel, val requestedAtMs: Long)
