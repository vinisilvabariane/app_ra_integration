package com.raintegration.feature.music.view

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.component.ChunkyButton
import com.raintegration.feature.music.component.LearnGlyph
import com.raintegration.feature.music.component.LessonFeedback
import com.raintegration.feature.music.component.LessonResult
import com.raintegration.feature.music.component.ListenCard
import com.raintegration.feature.music.component.QuizOption
import com.raintegration.feature.music.component.QuizVisualView
import com.raintegration.feature.music.helper.ListenSession
import com.raintegration.feature.music.helper.MicFeed
import com.raintegration.feature.music.helper.TonePlayer
import com.raintegration.feature.music.model.LessonRun
import com.raintegration.feature.music.model.QuizVisual
import com.raintegration.feature.music.policy.ListenPolicy
import com.raintegration.feature.music.policy.NotePolicy
import com.raintegration.feature.music.state.LearnActions
import com.raintegration.feature.music.state.LearnGlyphKind
import com.raintegration.feature.music.state.MusicLayout
import com.raintegration.feature.music.state.OptionState
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.pm.PackageManager
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
fun LessonScreen(run: LessonRun, actions: LearnActions) {
    val context = LocalContext.current
    val tone = remember { TonePlayer() }
    val mic = remember { MicFeed() }
    val listen = remember { ListenSession() }
    val haptics = LocalHapticFeedback.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    var micFailed by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    DisposableEffect(Unit) {
        onDispose {
            mic.close()
            tone.close()
        }
    }
    BackHandler(onBack = actions.onClose)
    val sound = { visual: QuizVisual.Sound -> if (visual.together) tone.chord(visual.midis) else tone.melody(visual.midis) }
    val reference = { visual: QuizVisual ->
        when (visual) {
            is QuizVisual.Play -> {
                tone.chord(visual.shape.midis)
                listen.mute(SystemClock.uptimeMillis() + ListenPolicy.MUTE_CHORD_MS)
            }
            is QuizVisual.PlayNote -> {
                tone.play(NotePolicy.hz(visual.midi))
                listen.mute(SystemClock.uptimeMillis() + ListenPolicy.MUTE_NOTE_MS)
            }
            else -> Unit
        }
    }
    LaunchedEffect(run.lesson, run.index, run.questions) {
        listen.reset()
        val visual = run.question.visual
        if (!run.done && !run.failed) {
            if (visual is QuizVisual.Sound) sound(visual)
            if (visual is QuizVisual.PlayNote && visual.sing) reference(visual)
        }
    }
    val listening = run.question.listens && !run.checked && !run.done && !run.failed && granted && !micFailed
    DisposableEffect(listening, run.index, run.questions) {
        if (listening) {
            when (val visual = run.question.visual) {
                is QuizVisual.Play -> mic.startChroma(
                    onChroma = { chroma, level, atMs -> if (listen.chord(chroma, level, atMs, visual.chord)) actions.onHeard() },
                    onFailed = { micFailed = true },
                )
                is QuizVisual.PlayNote -> mic.start(
                    onPitch = { hz, level, atMs -> if (listen.note(hz, level, atMs, visual.midi, visual.sing)) actions.onHeard() },
                    onFailed = { micFailed = true },
                )
                else -> Unit
            }
        }
        onDispose { mic.stop() }
    }
    LaunchedEffect(run.checked, run.index) {
        if (run.checked && !run.skipped) {
            if (run.correct) {
                if (run.question.listens) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                tone.melody(listOf(76, 83))
            } else {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }
    val progress by animateFloatAsState(
        targetValue = if (run.done) 1f else (run.index + if (run.checked) 1 else 0) / run.questions.size.toFloat(),
        label = "lessonProgress",
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RaColors.Stage, RaColors.StageDeep))),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = MusicLayout.NarrowMax).statusBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(RaRadius.Md))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClick = actions.onClose,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    LearnGlyph(LearnGlyphKind.CLOSE, RaColors.StageMuted, Modifier.size(22.dp))
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp).height(16.dp).clip(RoundedCornerShape(RaRadius.Pill)),
                    color = RaColors.Tune,
                    trackColor = RaColors.StageHigh,
                    strokeCap = StrokeCap.Round,
                    drawStopIndicator = {},
                )
                LearnGlyph(LearnGlyphKind.HEART, if (run.hearts > 0) RaColors.Far else RaColors.StageHigh, Modifier.size(24.dp))
                Text(
                    run.hearts.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (run.hearts > 0) RaColors.Far else RaColors.StageMuted,
                    modifier = Modifier.padding(start = 6.dp),
                )
            }
            if (run.done || run.failed) {
                LessonResult(run = run, onContinue = actions.onContinue, onRetry = actions.onRetry, modifier = Modifier.weight(1f))
            } else {
                AnimatedContent(
                    targetState = run.index,
                    transitionSpec = { (slideInHorizontally { it / 2 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 2 } + fadeOut()) },
                    label = "question",
                    modifier = Modifier.weight(1f),
                ) { index ->
                    val question = run.questions[index]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                    ) {
                        Text(
                            run.lesson.title.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = RaColors.AccentSoft,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        Text(
                            question.prompt,
                            style = MaterialTheme.typography.headlineSmall,
                            color = RaColors.StageText,
                            modifier = Modifier.padding(top = 6.dp, bottom = 18.dp),
                        )
                        if (question.listens) {
                            ListenCard(
                                visual = question.visual,
                                granted = granted && !micFailed,
                                progress = if (index == run.index && run.checked && !run.skipped) 1f else listen.progress,
                                level = listen.level,
                                heard = listen.heard,
                                onReference = { reference(question.visual) },
                                onAskMic = {
                                    if (micFailed) micFailed = false else launcher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                            )
                        } else {
                            QuizVisualView(visual = question.visual, onSound = sound)
                            if (question.visual != QuizVisual.None) Spacer(Modifier.height(18.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                question.options.forEachIndexed { option, text ->
                                    val state = when {
                                        !run.checked || index != run.index -> if (run.picked == option && index == run.index) OptionState.PICKED else OptionState.IDLE
                                        option == question.answer -> OptionState.RIGHT
                                        option == run.picked -> OptionState.WRONG
                                        else -> OptionState.FADED
                                    }
                                    QuizOption(number = option + 1, text = text, state = state, onClick = { actions.onPick(option) })
                                }
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }
                AnimatedVisibility(
                    visible = run.checked,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                ) {
                    LessonFeedback(
                        correct = run.correct,
                        answer = run.question.options[run.question.answer],
                        explain = run.question.explain,
                        onContinue = actions.onContinue,
                        skipped = run.skipped,
                        played = run.question.listens && !run.skipped,
                    )
                }
                if (!run.checked && run.question.listens) {
                    ChunkyButton(
                        text = "Não posso tocar agora",
                        onClick = actions.onSkip,
                        color = RaColors.StageHigh,
                        shade = RaColors.StageRaised,
                        content = RaColors.StageText,
                        modifier = Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp),
                    )
                } else if (!run.checked) {
                    ChunkyButton(
                        text = "Verificar",
                        onClick = actions.onCheck,
                        enabled = run.picked != null,
                        color = RaColors.Tune,
                        shade = RaColors.Tune.copy(alpha = 0.55f),
                        content = RaColors.Stage,
                        modifier = Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp),
                    )
                }
            }
        }
    }
}
