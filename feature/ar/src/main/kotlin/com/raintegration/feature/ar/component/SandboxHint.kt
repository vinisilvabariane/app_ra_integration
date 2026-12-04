package com.raintegration.feature.ar.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun SandboxHint(text: String, warning: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(RaRadius.Pill))
            .background(if (warning) RaColors.Warning else RaColors.Overlay)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        AnimatedContent(targetState = text, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "hint") { current ->
            Text(
                text = current,
                style = MaterialTheme.typography.labelMedium,
                color = RaColors.White,
                textAlign = TextAlign.Center,
            )
        }
    }
}
