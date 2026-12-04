package com.raintegration.core.designsystem.component

import com.raintegration.core.designsystem.theme.RaColors
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RaColors.Background),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = RaColors.Primary)
    }
}
