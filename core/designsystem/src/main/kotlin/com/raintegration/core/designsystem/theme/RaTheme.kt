package com.raintegration.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun RaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RaColors.LightScheme,
        typography = RaTypography.typography,
        content = content,
    )
}
