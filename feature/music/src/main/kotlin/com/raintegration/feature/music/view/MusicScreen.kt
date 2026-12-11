package com.raintegration.feature.music.view

import com.raintegration.core.designsystem.component.BrandMark
import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.component.CagedPane
import com.raintegration.feature.music.component.LearnGlyph
import com.raintegration.feature.music.component.LearnPane
import com.raintegration.feature.music.component.LibraryPane
import com.raintegration.feature.music.model.ScaleKind
import com.raintegration.feature.music.state.LearnActions
import com.raintegration.feature.music.state.LearnGlyphKind
import com.raintegration.feature.music.state.LearnUiState
import com.raintegration.feature.music.state.LibraryTopic
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import com.raintegration.feature.music.component.MetronomePane
import com.raintegration.feature.music.component.MicCard
import com.raintegration.feature.music.component.TrainerPane
import com.raintegration.feature.music.component.TunerPane
import com.raintegration.feature.music.error.MusicErrors
import com.raintegration.feature.music.helper.HapticPlayer
import com.raintegration.feature.music.helper.MetronomePlayer
import com.raintegration.feature.music.helper.MicFeed
import com.raintegration.feature.music.helper.PitchTracker
import com.raintegration.feature.music.helper.TonePlayer
import com.raintegration.feature.music.helper.TrainerSession
import com.raintegration.feature.music.policy.NotePolicy
import com.raintegration.feature.music.policy.TonePolicy
import com.raintegration.feature.music.state.MusicActions
import com.raintegration.feature.music.state.MusicTab
import com.raintegration.feature.music.state.MusicUiState
import com.raintegration.feature.music.component.ChordsPane
import com.raintegration.feature.music.component.MusicNavBar
import com.raintegration.feature.music.component.MusicNavRail
import com.raintegration.feature.music.component.ScalesPane
import com.raintegration.feature.music.policy.TheoryPolicy
import com.raintegration.feature.music.state.MusicLayout
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
fun MusicScreen(state: MusicUiState, actions: MusicActions, learn: LearnUiState, learnActions: LearnActions) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val mic = remember { MicFeed() }
    val tracker = remember { PitchTracker() }
    val trainer = remember { TrainerSession() }
    val tone = remember { TonePlayer() }
    val metronome = remember { MetronomePlayer() }
    val vibrator = remember { HapticPlayer(context) }
    val current by rememberUpdatedState(state)
    val granted = {
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { actions.onMicState(it) }

    DisposableEffect(Unit) {
        onDispose {
            mic.close()
            tone.close()
            metronome.close()
        }
    }
    LifecycleResumeEffect(Unit) {
        val ok = granted()
        actions.onMicState(ok)
        if (!ok && !current.micRequested) {
            actions.onMicRequested()
            launcher.launch(Manifest.permission.RECORD_AUDIO)
        }
        onPauseOrDispose { }
    }
    LaunchedEffect(state.range) { trainer.start(state.range) }
    BackHandler(enabled = state.tab == MusicTab.LIBRARY && state.topic != null) { actions.onTopic(null) }

    val listening = state.micGranted && state.failure == null && state.tab.listens
    LifecycleResumeEffect(listening, state.attempt) {
        if (listening) {
            mic.start(
                onPitch = { hz, level, atMs ->
                    tracker.feed(hz, level, atMs, current.instrument)
                    if (current.tab == MusicTab.TRAINER && trainer.read(tracker.reading?.hz, atMs, current.range)) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                },
                onFailed = actions.onMicFailed,
            )
        }
        onPauseOrDispose {
            mic.stop()
            tracker.clear()
        }
    }
    val ticking = state.ticking && state.tab == MusicTab.METRONOME
    LifecycleResumeEffect(ticking, state.bpm, state.beats) {
        if (ticking) metronome.start(state.bpm, state.beats)
        onPauseOrDispose { metronome.stop() }
    }

    val playChord = { midis: List<Int> -> tone.chord(midis) }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RaColors.Stage, RaColors.StageDeep)))
            .drawBehind {
                drawCircle(
                    Brush.radialGradient(
                        listOf(RaColors.AccentGlow, RaColors.AccentGlow.copy(alpha = 0f)),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width * 0.9f,
                    ),
                    radius = size.width * 0.9f,
                    center = Offset(size.width * 0.5f, 0f),
                    alpha = 0.55f,
                )
            },
    ) {
        val rail = maxWidth >= MusicLayout.RailWidth
        Row(modifier = Modifier.fillMaxSize()) {
            if (rail) MusicNavRail(tab = state.tab, onTab = actions.onTab)
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .then(if (rail) Modifier.navigationBarsPadding() else Modifier)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val limit = if (state.tab == MusicTab.LIBRARY) MusicLayout.ContentMax else MusicLayout.NarrowMax
                    Column(
                        modifier = Modifier
                            .widthIn(max = limit)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 20.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 14.dp, bottom = 18.dp)) {
                            if (!rail) BrandMark(modifier = Modifier.size(42.dp))
                            Column(modifier = Modifier.padding(start = if (rail) 0.dp else 12.dp)) {
                                AnimatedContent(
                                    targetState = state.tab,
                                    transitionSpec = { (fadeIn() + slideInVertically { it / 3 }) togetherWith fadeOut() },
                                    label = "title",
                                ) { tab ->
                                    Column {
                                        Text(tab.label, style = MaterialTheme.typography.headlineSmall, color = RaColors.StageText)
                                        Text(tab.subtitle, style = MaterialTheme.typography.bodySmall, color = RaColors.StageMuted)
                                    }
                                }
                            }
                        }
                        val blocked = state.tab.listens && (!state.micGranted || state.failure != null)
                        when {
                            blocked && state.failure != null -> MicCard(
                                title = "Microfone indisponível",
                                message = state.failure,
                                button = "Tentar de novo",
                                onClick = actions.onRetry,
                            )
                            blocked -> MicCard(
                                title = "Libere o microfone",
                                message = MusicErrors.MIC_DENIED,
                                button = "Permitir microfone",
                                onClick = {
                                    if (!current.micRequested) {
                                        actions.onMicRequested()
                                        launcher.launch(Manifest.permission.RECORD_AUDIO)
                                    } else {
                                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                                        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    }
                                },
                            )
                            state.tab == MusicTab.TUNER -> TunerPane(
                                tracker = tracker,
                                instrument = state.instrument,
                                onInstrument = actions.onInstrument,
                                onPlay = { midi -> tone.play(NotePolicy.hz(midi)) },
                                haptics = vibrator,
                                haptic = state.haptic,
                                onHaptic = actions.onHaptic,
                            )
                            state.tab == MusicTab.TRAINER -> TrainerPane(
                                session = trainer,
                                range = state.range,
                                onRange = actions.onRange,
                                onListen = {
                                    tone.play(NotePolicy.hz(trainer.target))
                                    trainer.mute(SystemClock.uptimeMillis() + (TonePolicy.SECONDS * 1000f).toLong())
                                },
                                onSkip = { trainer.skip(state.range) },
                            )
                            state.tab == MusicTab.LEARN -> LearnPane(progress = learn.progress, onOpen = learnActions.onOpen)
                            state.tab == MusicTab.LIBRARY -> {
                                val topic = state.topic
                                if (topic == null) {
                                    LibraryPane(onTopic = actions.onTopic)
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .padding(bottom = 6.dp)
                                            .clip(RoundedCornerShape(RaRadius.Pill))
                                            .background(RaColors.StageRaised)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                role = Role.Button,
                                                onClick = { actions.onTopic(null) },
                                            )
                                            .padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                                    ) {
                                        LearnGlyph(LearnGlyphKind.BACK, RaColors.AccentSoft, Modifier.size(18.dp))
                                        Text(
                                            "Estudo  ·  ${topic.label}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = RaColors.StageText,
                                            modifier = Modifier.padding(start = 6.dp),
                                        )
                                    }
                                    when (topic) {
                                        LibraryTopic.CHORDS -> ChordsPane(
                                            instrument = state.instrument,
                                            chord = state.chord,
                                            voicing = state.voicing,
                                            style = state.style,
                                            onInstrument = actions.onInstrument,
                                            onChord = actions.onChord,
                                            onVoicing = actions.onVoicing,
                                            onStyle = actions.onStyle,
                                            onPlayChord = playChord,
                                            onArpeggio = { midis -> tone.melody(midis + midis.dropLast(1).reversed()) },
                                            onProgression = { chords -> tone.progression(chords) },
                                        )
                                        LibraryTopic.CAGED -> CagedPane(
                                            root = state.chord.root,
                                            onRoot = { root -> actions.onChord(state.chord.copy(root = root)) },
                                            onPlay = playChord,
                                        )
                                        else -> ScalesPane(
                                            instrument = state.instrument,
                                            root = state.scaleRoot,
                                            scale = state.scale,
                                            families = if (topic == LibraryTopic.MODES) {
                                                listOf(ScaleKind.IONIAN.family)
                                            } else {
                                                ScaleKind.entries.map { it.family }.distinct().filter { it != ScaleKind.IONIAN.family }
                                            },
                                            onInstrument = actions.onInstrument,
                                            onRoot = actions.onScaleRoot,
                                            onScale = actions.onScale,
                                            onPlayScale = { midis -> tone.melody(midis) },
                                            onPlayChord = { chord -> tone.chord(TheoryPolicy.voiced(chord)) },
                                        )
                                    }
                                }
                            }
                            else -> MetronomePane(
                                player = metronome,
                                bpm = state.bpm,
                                beats = state.beats,
                                ticking = state.ticking,
                                onBpm = actions.onBpm,
                                onBeats = actions.onBeats,
                                onTicking = actions.onTicking,
                            )
                        }
                    }
                }
                if (!rail) MusicNavBar(tab = state.tab, onTab = actions.onTab)
            }
        }
    }
}
