package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
internal fun MicCard(title: String, message: String, button: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RaRadius.Xl))
            .background(RaColors.StageRaised)
            .padding(20.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = RaColors.StageText)
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = RaColors.StageMuted,
            modifier = Modifier.padding(top = 6.dp, bottom = 16.dp),
        )
        StageButton(text = button, onClick = onClick, filled = true, modifier = Modifier.fillMaxWidth())
    }
}
