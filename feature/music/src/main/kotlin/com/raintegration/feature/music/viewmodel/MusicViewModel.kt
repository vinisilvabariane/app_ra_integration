package com.raintegration.feature.music.viewmodel

import com.raintegration.feature.music.model.Chord
import com.raintegration.feature.music.model.Instrument
import com.raintegration.feature.music.model.MusicStyle
import com.raintegration.feature.music.model.ScaleKind
import com.raintegration.feature.music.model.TrainerRange
import com.raintegration.feature.music.policy.MetronomePolicy
import com.raintegration.feature.music.state.LibraryTopic
import com.raintegration.feature.music.state.MusicActions
import com.raintegration.feature.music.state.MusicTab
import com.raintegration.feature.music.state.MusicUiState
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MusicViewModel : ViewModel() {
    private val mutable = MutableStateFlow(MusicUiState())
    val state: StateFlow<MusicUiState> = mutable.asStateFlow()

    val actions = MusicActions(
        onMicState = ::onMicState,
        onMicRequested = ::onMicRequested,
        onMicFailed = ::onMicFailed,
        onRetry = ::onRetry,
        onTab = ::onTab,
        onTopic = ::onTopic,
        onInstrument = ::onInstrument,
        onHaptic = ::onHaptic,
        onRange = ::onRange,
        onBpm = ::onBpm,
        onBeats = ::onBeats,
        onTicking = ::onTicking,
        onChord = ::onChord,
        onVoicing = ::onVoicing,
        onStyle = ::onStyle,
        onScaleRoot = ::onScaleRoot,
        onScale = ::onScale,
    )

    fun onMicState(granted: Boolean) = mutable.update { it.copy(micGranted = granted) }

    fun onMicRequested() = mutable.update { it.copy(micRequested = true) }

    fun onMicFailed(message: String) = mutable.update { it.copy(failure = message) }

    fun onRetry() = mutable.update { it.copy(failure = null, attempt = it.attempt + 1) }

    fun onTab(tab: MusicTab) = mutable.update { it.copy(tab = tab, topic = if (tab == it.tab) null else it.topic) }

    fun onTopic(topic: LibraryTopic?) = mutable.update { it.copy(topic = topic) }

    fun onInstrument(instrument: Instrument) = mutable.update { it.copy(instrument = instrument, voicing = 0) }

    fun onHaptic(on: Boolean) = mutable.update { it.copy(haptic = on) }

    fun onRange(range: TrainerRange) = mutable.update { it.copy(range = range) }

    fun onBpm(bpm: Int) = mutable.update { it.copy(bpm = MetronomePolicy.clamp(bpm)) }

    fun onBeats(beats: Int) = mutable.update { it.copy(beats = beats.coerceIn(1, MetronomePolicy.MAX_BEATS)) }

    fun onTicking(ticking: Boolean) = mutable.update { it.copy(ticking = ticking) }

    fun onChord(chord: Chord) = mutable.update { it.copy(chord = chord, voicing = 0) }

    fun onVoicing(voicing: Int) = mutable.update { it.copy(voicing = voicing.coerceAtLeast(0)) }

    fun onStyle(style: MusicStyle) = mutable.update { it.copy(style = style) }

    fun onScaleRoot(root: Int) = mutable.update { it.copy(scaleRoot = Math.floorMod(root, 12)) }

    fun onScale(scale: ScaleKind) = mutable.update { it.copy(scale = scale) }
}
