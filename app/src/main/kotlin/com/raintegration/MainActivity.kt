package com.raintegration

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaTheme
import com.raintegration.feature.ar.viewmodel.SandboxViewModel
import com.raintegration.navigation.AppNavigation
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

class MainActivity : ComponentActivity() {
    private val sandboxViewModel: SandboxViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val transparent = Color.Transparent.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(transparent, transparent),
            navigationBarStyle = SystemBarStyle.light(transparent, RaColors.Overlay.toArgb()),
        )
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            RaTheme {
                AppNavigation(sandboxViewModel = sandboxViewModel, onClose = ::finish)
            }
        }
    }
}
