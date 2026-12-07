package com.raintegration.navigation

import com.raintegration.feature.ar.state.PlayMode
import com.raintegration.feature.ar.state.SandboxActions
import com.raintegration.feature.ar.view.LobbyScreen
import com.raintegration.feature.ar.view.SandboxScreen
import com.raintegration.feature.ar.view.SpaceScreen
import com.raintegration.feature.ar.viewmodel.SandboxViewModel
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

@Composable
fun AppNavigation(sandboxViewModel: SandboxViewModel) {
    val state by sandboxViewModel.state.collectAsState()
    var mode by rememberSaveable { mutableStateOf<PlayMode?>(null) }
    val playing = mode
    if (playing == null) {
        LobbyScreen(
            frontCamera = state.frontCamera,
            onCamera = sandboxViewModel::onCamera,
            onPlay = { mode = PlayMode.STAGE },
            onSpace = { mode = PlayMode.SPACE },
        )
        return
    }
    val leave = {
        mode = null
        sandboxViewModel.onRetry()
    }
    BackHandler(onBack = leave)
    val actions = SandboxActions(
        onClose = leave,
        onCameraState = sandboxViewModel::onCameraState,
        onCameraRequested = sandboxViewModel::onCameraRequested,
        onSessionFailed = sandboxViewModel::onSessionFailed,
        onRetry = sandboxViewModel::onRetry,
        onShape = sandboxViewModel::onShape,
        onTint = sandboxViewModel::onTint,
        onToggleSound = sandboxViewModel::onToggleSound,
        onSwitchCamera = sandboxViewModel::onSwitchCamera,
    )
    when (playing) {
        PlayMode.STAGE -> SandboxScreen(state = state, actions = actions)
        PlayMode.SPACE -> SpaceScreen(state = state, actions = actions)
    }
}
