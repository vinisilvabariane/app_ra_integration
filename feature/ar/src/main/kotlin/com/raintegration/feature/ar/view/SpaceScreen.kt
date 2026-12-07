package com.raintegration.feature.ar.view

import com.raintegration.core.designsystem.component.LoadingScreen
import com.raintegration.feature.ar.component.ArMessageCard
import com.raintegration.feature.ar.component.SandboxHint
import com.raintegration.feature.ar.component.SandboxQuickActions
import com.raintegration.feature.ar.component.SandboxToolbar
import com.raintegration.feature.ar.component.SpaceRadar
import com.raintegration.feature.ar.component.SpaceSessionView
import com.raintegration.feature.ar.error.SandboxErrors
import com.raintegration.feature.ar.helper.SpaceLens
import com.raintegration.feature.ar.helper.SpacePlayground
import com.raintegration.feature.ar.helper.ToySoundPlayer
import com.raintegration.feature.ar.model.MapDot
import com.raintegration.feature.ar.policy.SpaceGridPolicy
import com.raintegration.feature.ar.policy.SpaceHintPolicy
import com.raintegration.feature.ar.state.ArStage
import com.raintegration.feature.ar.state.SandboxActions
import com.raintegration.feature.ar.state.SandboxUiState
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun SpaceScreen(state: SandboxUiState, actions: SandboxActions) {
    val context = LocalContext.current
    val view = LocalView.current
    val activity = LocalActivity.current as? ComponentActivity
    val currentState by rememberUpdatedState(state)
    val sounds = remember { ToySoundPlayer(context) }
    val lens = remember { SpaceLens() }
    val playground = remember {
        SpacePlayground(
            play = { sound, volume, rate -> if (!currentState.muted) sounds.play(sound, volume, rate) },
            pulse = { strong ->
                view.performHapticFeedback(
                    if (strong) HapticFeedbackConstants.VIRTUAL_KEY else HapticFeedbackConstants.CLOCK_TICK,
                )
            },
        )
    }
    var tracking by remember { mutableStateOf(false) }
    var dots by remember { mutableStateOf(emptyList<MapDot>()) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        actions.onCameraState(granted)
    }

    DisposableEffect(Unit) {
        onDispose { sounds.close() }
    }

    LaunchedEffect(activity, state.attempt) {
        activity?.lifecycle?.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
            actions.onCameraState(granted)
        }
    }

    LaunchedEffect(state.stage) {
        if (state.stage == ArStage.NEEDS_PERMISSION) {
            actions.onCameraRequested()
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        when (state.stage) {
            ArStage.CHECKING -> LoadingScreen()
            ArStage.NEEDS_PERMISSION, ArStage.PERMISSION_DENIED -> ArMessageCard(
                title = "Precisamos da câmera",
                text = "O modo Espaço usa a câmera para saber onde o celular está no ambiente.",
                onBack = actions.onClose,
                primaryLabel = "Permitir câmera",
                onPrimary = { launcher.launch(Manifest.permission.CAMERA) },
                secondaryLabel = "Abrir configurações",
                onSecondary = {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
                    )
                },
            )
            ArStage.FAILED -> ArMessageCard(
                title = "Modo Espaço indisponível",
                text = state.failure ?: SandboxErrors.SPACE_FAILED,
                onBack = actions.onClose,
                primaryLabel = "Tentar de novo",
                onPrimary = actions.onRetry,
            )
            ArStage.RUNNING -> {
                SpaceSessionView(
                    state = state,
                    actions = actions,
                    playground = playground,
                    lens = lens,
                    onTracking = { tracking = it },
                    onRadar = { dots = it },
                )
                Column(
                    modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SandboxHint(
                        text = SpaceHintPolicy.hint(
                            tracking = tracking,
                            items = playground.bodies.size,
                            hands = playground.handsSeen,
                            holding = playground.holding,
                        ),
                        warning = !tracking,
                    )
                    SandboxQuickActions(
                        muted = state.muted,
                        frontCamera = false,
                        onToggleSound = actions.onToggleSound,
                        onSwitchCamera = null,
                        onMenu = actions.onClose,
                    )
                    SpaceRadar(dots = dots)
                }
                SandboxToolbar(
                    shape = state.shape,
                    tint = state.tint,
                    count = playground.bodies.size,
                    hasSelection = playground.selectedId != null,
                    onShape = actions.onShape,
                    onTint = actions.onTint,
                    onThrow = {
                        if (lens.ready) {
                            playground.create(
                                state.shape,
                                state.tint,
                                lens.ahead(SpaceGridPolicy.SPAWN_DISTANCE_METERS),
                                SystemClock.elapsedRealtime(),
                            )
                        }
                    },
                    onDelete = playground::deleteSelected,
                    onClear = playground::clear,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    primaryLabel = "Criar aqui",
                    limit = SpaceGridPolicy.MAX_ITEMS,
                )
            }
        }
    }
}
