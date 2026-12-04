package com.raintegration.core.designsystem.component

import com.raintegration.core.designsystem.theme.RaColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier, color: Color = RaColors.TextTertiary) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = color,
    )
}
