package com.raintegration

import com.raintegration.core.designsystem.theme.ClaramenteColors
import com.raintegration.core.designsystem.theme.ClaramenteTheme
import com.raintegration.feature.ar.viewmodel.ArExperienceViewModel
import com.raintegration.navigation.AppNavigation
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

class MainActivity : ComponentActivity() {
    private val arExperienceViewModel: ArExperienceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val transparent = Color.Transparent.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(transparent, transparent),
            navigationBarStyle = SystemBarStyle.light(transparent, ClaramenteColors.Overlay.toArgb()),
        )
        super.onCreate(savedInstanceState)
        setContent {
            ClaramenteTheme {
                AppNavigation(arExperienceViewModel = arExperienceViewModel)
            }
        }
    }
}
