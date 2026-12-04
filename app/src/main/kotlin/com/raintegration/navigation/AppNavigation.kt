package com.raintegration.navigation

import com.raintegration.feature.ar.state.ArExperienceActions
import com.raintegration.feature.ar.view.ArExperienceScreen
import com.raintegration.feature.ar.view.ArHomeScreen
import com.raintegration.feature.ar.viewmodel.ArExperienceViewModel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation(arExperienceViewModel: ArExperienceViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            ArHomeScreen(
                onStart = { mode, model ->
                    arExperienceViewModel.start(mode, model)
                    navController.navigate(Routes.AR_EXPERIENCE)
                },
            )
        }
        composable(Routes.AR_EXPERIENCE) {
            val experience by arExperienceViewModel.state.collectAsState()
            ArExperienceScreen(
                state = experience,
                actions = ArExperienceActions(
                    onBack = { navController.popBackStack() },
                    onSupport = arExperienceViewModel::onSupport,
                    onCameraState = arExperienceViewModel::onCameraState,
                    onCameraRequested = arExperienceViewModel::onCameraRequested,
                    onFound = arExperienceViewModel::onFound,
                    onQr = arExperienceViewModel::onQr,
                    onRescan = arExperienceViewModel::onRescan,
                    onSessionFailed = arExperienceViewModel::onSessionFailed,
                    onTrackingHint = arExperienceViewModel::onTrackingHint,
                    onRetry = arExperienceViewModel::onRetry,
                    onViewer = arExperienceViewModel::onViewer,
                    onHandGesture = arExperienceViewModel::onHandGesture,
                ),
            )
        }
    }
}
