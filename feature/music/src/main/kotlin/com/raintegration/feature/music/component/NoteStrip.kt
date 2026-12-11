package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun NoteStrip(names: List<String>, degrees: List<String>, modifier: Modifier = Modifier) {
    val outline = RoundedCornerShape(RaRadius.Md)
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        names.forEachIndexed { index, name ->
            val isRoot = index == 0
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(outline)
                    .background(if (isRoot) RaColors.Near else RaColors.StageDeep)
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    name,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isRoot) RaColors.Stage else RaColors.StageText,
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.Center,
                )
                Text(
                    degrees.getOrElse(index) { "" },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isRoot) RaColors.Stage else RaColors.StageMuted,
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
