package com.raintegration.feature.ar.view

import com.raintegration.core.designsystem.component.LoadingScreen
import com.raintegration.feature.ar.component.ArMessageCard
import com.raintegration.feature.ar.component.SandboxHint
import com.raintegration.feature.ar.component.SandboxSessionView
import com.raintegration.feature.ar.component.SandboxToolbar
import com.raintegration.feature.ar.helper.ArCoreSupportProbe
import com.raintegration.feature.ar.helper.ToyPlayground
import com.raintegration.feature.ar.helper.ToySoundPlayer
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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun SandboxScreen(state: SandboxUiState, actions: SandboxActions) {
    val context = LocalContext.current
    val view = LocalView.current
    val activity = LocalActivity.current as? ComponentActivity
    val currentState by rememberUpdatedState(state)
    val sounds = remember { ToySoundPlayer(context) }
    val playground = remember {
        ToyPlayground(
            play = { sound, volume, rate -> if (!currentState.muted) sounds.play(sound, volume, rate) },
            pulse = { strong ->
                view.performHapticFeedback(
                    if (strong) HapticFeedbackConstants.VIRTUAL_KEY else HapticFeedbackConstants.CLOCK_TICK,
                )
            },
        )
    }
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
            actions.onSupport(ArCoreSupportProbe.check(context))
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
                text = "O playground usa a câmera para colocar os objetos no seu ambiente.",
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
            ArStage.NEEDS_INSTALL -> ArMessageCard(
                title = "Falta o ARCore",
                text = "A realidade aumentada precisa do Google Play Services for AR. Instale para continuar.",
                onBack = actions.onClose,
                primaryLabel = "Instalar",
                onPrimary = { activity?.let(ArCoreSupportProbe::requestInstall) },
            )
            ArStage.UNSUPPORTED -> ArMessageCard(
                title = "Aparelho sem suporte a AR",
                text = "Este aparelho não é compatível com o ARCore, então o playground não consegue abrir.",
                onBack = actions.onClose,
            )
            ArStage.FAILED -> ArMessageCard(
                title = "Não foi possível iniciar a AR",
                text = state.failure ?: "Não foi possível verificar o suporte do aparelho a realidade aumentada.",
                onBack = actions.onClose,
                primaryLabel = "Tentar de novo",
                onPrimary = actions.onRetry,
            )
            ArStage.RUNNING -> {
                SandboxSessionView(state = state, actions = actions, playground = playground)
                SandboxHint(
                    text = state.hint(placed = playground.placed, hasSelection = playground.selectedId != null),
                    warning = state.trackingHint != null,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
                AnimatedVisibility(
                    visible = playground.placed,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    SandboxToolbar(
                        shape = state.shape,
                        tint = state.tint,
                        count = playground.bodies.size,
                        hasSelection = playground.selectedId != null,
                        muted = state.muted,
                        onShape = actions.onShape,
                        onTint = actions.onTint,
                        onThrow = { playground.throwBall(state.tint, SystemClock.elapsedRealtime()) },
                        onDelete = playground::deleteSelected,
                        onClear = playground::clear,
                        onToggleSound = actions.onToggleSound,
                    )
                }
            }
        }
    }
}
