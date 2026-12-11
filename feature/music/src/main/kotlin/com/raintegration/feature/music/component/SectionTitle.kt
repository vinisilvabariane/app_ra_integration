package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun SectionTitle(title: String, modifier: Modifier = Modifier, hint: String? = null) {
    Column(modifier = modifier.fillMaxWidth().padding(top = 20.dp, bottom = 10.dp, start = 4.dp)) {
        Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = RaColors.AccentSoft)
        hint?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = RaColors.StageMuted) }
    }
}
