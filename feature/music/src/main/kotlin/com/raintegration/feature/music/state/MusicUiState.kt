package com.raintegration.feature.music.state

import com.raintegration.feature.music.model.Chord
import com.raintegration.feature.music.model.ChordType
import com.raintegration.feature.music.model.Instrument
import com.raintegration.feature.music.model.MusicStyle
import com.raintegration.feature.music.model.ScaleKind
import com.raintegration.feature.music.model.TrainerRange
import com.raintegration.feature.music.policy.MetronomePolicy

data class MusicUiState(
    val micGranted: Boolean = false,
    val micRequested: Boolean = false,
    val failure: String? = null,
    val attempt: Int = 0,
    val tab: MusicTab = MusicTab.LEARN,
    val topic: LibraryTopic? = null,
    val instrument: Instrument = Instrument.GUITAR,
    val haptic: Boolean = false,
    val range: TrainerRange = TrainerRange.LOW_VOICE,
    val bpm: Int = MetronomePolicy.DEFAULT_BPM,
    val beats: Int = MetronomePolicy.DEFAULT_BEATS,
    val ticking: Boolean = false,
    val chord: Chord = Chord(0, ChordType.MAJOR),
    val voicing: Int = 0,
    val style: MusicStyle = MusicStyle.POP,
    val scaleRoot: Int = 2,
    val scale: ScaleKind = ScaleKind.DORIAN,
)
