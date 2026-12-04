package com.raintegration.feature.ar.state

data class TrackedHand(val points: List<HandPoint>, val gesture: HandGesture, val anchor: HandPoint)
