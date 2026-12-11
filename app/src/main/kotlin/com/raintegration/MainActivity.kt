package com.raintegration

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaTheme
import com.raintegration.di.AppContainer
import com.raintegration.feature.music.viewmodel.LearnViewModel
import com.raintegration.feature.music.viewmodel.MusicViewModel
import com.raintegration.navigation.AppNavigation
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

class MainActivity : ComponentActivity() {
    private val container by lazy { AppContainer(applicationContext) }
    private val musicViewModel: MusicViewModel by viewModels()
    private val learnViewModel: LearnViewModel by viewModels {
        viewModelFactory { initializer { LearnViewModel(container.loadProgress, container.completeLesson) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val stage = RaColors.Stage.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(stage),
            navigationBarStyle = SystemBarStyle.dark(stage),
        )
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            RaTheme {
                AppNavigation(musicViewModel = musicViewModel, learnViewModel = learnViewModel)
            }
        }
    }
}
