package com.raintegration.feature.music.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.music.model.LearnUnit
import com.raintegration.feature.music.state.LearnGlyphKind
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

@Composable
internal fun UnitBanner(unit: LearnUnit, color: Color, done: Int, total: Int, practice: Boolean, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(RaRadius.Xl)
    val deep = lerp(color, RaColors.StageDeep, 0.55f)
    val complete = done == total
    Box(modifier = modifier.fillMaxWidth().padding(bottom = 5.dp)) {
        Box(Modifier.matchParentSize().offset(y = 5.dp).clip(shape).background(deep))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Brush.linearGradient(listOf(color, lerp(color, RaColors.StageDeep, 0.3f))))
                .padding(horizontal = 18.dp, vertical = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (complete) "UNIDADE ${unit.ordinal + 1} · COMPLETA" else "UNIDADE ${unit.ordinal + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = RaColors.StageDeep.copy(alpha = 0.7f),
                    )
                    Text(unit.title, style = MaterialTheme.typography.titleLarge, color = RaColors.StageDeep)
                    Text(unit.subtitle, style = MaterialTheme.typography.bodySmall, color = RaColors.StageDeep.copy(alpha = 0.78f))
                }
                Box(
                    modifier = Modifier.padding(start = 12.dp).size(64.dp).clip(CircleShape).background(RaColors.White.copy(alpha = 0.28f)),
                    contentAlignment = Alignment.Center,
                ) {
                    UnitArt(unit = unit, color = RaColors.StageDeep, modifier = Modifier.size(44.dp))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
                LinearProgressIndicator(
                    progress = { done / total.toFloat() },
                    modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(RaRadius.Pill)),
                    color = RaColors.StageDeep,
                    trackColor = RaColors.White.copy(alpha = 0.3f),
                    strokeCap = StrokeCap.Round,
                    drawStopIndicator = {},
                )
                Text(
                    "$done/$total",
                    style = MaterialTheme.typography.labelLarge,
                    color = RaColors.StageDeep,
                    modifier = Modifier.padding(start = 10.dp),
                )
                if (practice) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .clip(RoundedCornerShape(RaRadius.Pill))
                            .background(RaColors.StageDeep.copy(alpha = 0.85f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        LearnGlyph(LearnGlyphKind.MIC, color, Modifier.size(14.dp))
                        Text("VOCÊ TOCA", style = MaterialTheme.typography.labelSmall, color = color, modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }
        }
    }
}
