package com.raintegration.feature.music.state

import com.raintegration.feature.music.model.Chord
import com.raintegration.feature.music.model.Instrument
import com.raintegration.feature.music.model.MusicStyle
import com.raintegration.feature.music.model.ScaleKind
import com.raintegration.feature.music.model.TrainerRange

data class MusicActions(
    val onMicState: (Boolean) -> Unit,
    val onMicRequested: () -> Unit,
    val onMicFailed: (String) -> Unit,
    val onRetry: () -> Unit,
    val onTab: (MusicTab) -> Unit,
    val onTopic: (LibraryTopic?) -> Unit,
    val onInstrument: (Instrument) -> Unit,
    val onHaptic: (Boolean) -> Unit,
    val onRange: (TrainerRange) -> Unit,
    val onBpm: (Int) -> Unit,
    val onBeats: (Int) -> Unit,
    val onTicking: (Boolean) -> Unit,
    val onChord: (Chord) -> Unit,
    val onVoicing: (Int) -> Unit,
    val onStyle: (MusicStyle) -> Unit,
    val onScaleRoot: (Int) -> Unit,
    val onScale: (ScaleKind) -> Unit,
)
