package com.raintegration.feature.music.view

import com.raintegration.core.designsystem.component.BrandMark
import com.raintegration.core.designsystem.theme.RaColors
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay

@Composable
fun IntroScreen(onDone: () -> Unit) {
    val done by rememberUpdatedState(onDone)
    val logo = remember { Animatable(0.4f) }
    val glow = remember { Animatable(0f) }
    val text = remember { Animatable(0f) }
    val bars = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        listOf(
            async { logo.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)) },
            async { glow.animateTo(1f, tween(900)) },
            async {
                delay(350)
                text.animateTo(1f, tween(600))
            },
            async {
                delay(500)
                bars.animateTo(1f, tween(900))
            },
        ).awaitAll()
        delay(450)
        done()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RaColors.Stage, RaColors.StageDeep)))
            .drawBehind {
                val center = Offset(size.width / 2f, size.height * 0.42f)
                val radius = size.minDimension * (0.35f + 0.25f * glow.value)
                drawCircle(
                    Brush.radialGradient(listOf(RaColors.AccentGlow, RaColors.AccentGlow.copy(alpha = 0f)), center, radius),
                    radius = radius,
                    center = center,
                    alpha = glow.value,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BrandMark(
                modifier = Modifier
                    .size(132.dp)
                    .graphicsLayer {
                        scaleX = logo.value
                        scaleY = logo.value
                        alpha = (logo.value * 1.6f - 0.6f).coerceIn(0f, 1f)
                    },
                background = null,
            )
            Text(
                "Toca Aí",
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 44.sp, lineHeight = 48.sp),
                color = RaColors.StageText,
                modifier = Modifier
                    .padding(top = 28.dp)
                    .graphicsLayer {
                        alpha = text.value
                        translationY = (1f - text.value) * 40f
                    },
            )
            Text(
                "Seu professor de música de bolso. Você toca, ele escuta.",
                style = MaterialTheme.typography.bodyMedium,
                color = RaColors.StageMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = 6.dp, start = 32.dp, end = 32.dp)
                    .graphicsLayer {
                        alpha = text.value
                        translationY = (1f - text.value) * 60f
                    },
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            listOf(0.35f, 0.7f, 1f, 0.55f, 0.85f, 0.45f, 0.75f).forEachIndexed { index, height ->
                val grow = ((bars.value * 1.6f) - index * 0.08f).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .size(width = 5.dp, height = (28f * height * grow + 4f).dp)
                        .background(
                            Brush.verticalGradient(listOf(RaColors.AccentSoft, RaColors.AccentDeep)),
                            shape = RoundedCornerShape(3.dp),
                        ),
                )
            }
        }
    }
}
