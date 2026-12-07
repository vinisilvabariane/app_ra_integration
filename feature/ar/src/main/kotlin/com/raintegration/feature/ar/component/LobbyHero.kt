package com.raintegration.feature.ar.component

import com.raintegration.core.designsystem.theme.RaColors
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
internal fun LobbyHero(modifier: Modifier = Modifier) {
    val loop = rememberInfiniteTransition(label = "lobbyHero")
    val beat by loop.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 2400, easing = LinearEasing), RepeatMode.Restart),
        label = "lobbyBeat",
    )
    Canvas(modifier = modifier) {
        val unit = size.height
        val floor = unit * 0.86f
        val middle = size.width / 2f
        val cube = unit * 0.3f
        val ball = unit * 0.16f
        val pill = Size(unit * 0.2f, unit * 0.34f)
        val hop = abs(sin(beat * 2f * PI.toFloat()))
        val squash = (1f - hop).let { it * it * it } * 0.22f
        val lift = hop * unit * 0.42f
        val sway = sin(beat * 2f * PI.toFloat()) * 5f

        drawRoundRect(
            color = RaColors.Border,
            topLeft = Offset(middle - unit * 0.72f, floor),
            size = Size(unit * 1.44f, unit * 0.035f),
            cornerRadius = CornerRadius(unit * 0.02f),
        )
        rotate(degrees = sway, pivot = Offset(middle - unit * 0.42f, floor)) {
            drawRoundRect(
                color = RaColors.ToyRed,
                topLeft = Offset(middle - unit * 0.42f - cube / 2f, floor - cube),
                size = Size(cube, cube),
                cornerRadius = CornerRadius(cube * 0.16f),
            )
        }
        drawRoundRect(
            color = RaColors.ToyGreen,
            topLeft = Offset(middle + unit * 0.42f - pill.width / 2f, floor - pill.height),
            size = pill,
            cornerRadius = CornerRadius(pill.width * 0.4f),
        )
        drawOval(
            color = RaColors.Ink.copy(alpha = 0.1f * (1f - hop * 0.7f)),
            topLeft = Offset(middle - ball * (1f - hop * 0.4f), floor - unit * 0.02f),
            size = Size(ball * 2f * (1f - hop * 0.4f), unit * 0.04f),
        )
        val wide = ball * (1f + squash * 0.6f)
        val tall = ball * (1f - squash)
        drawOval(
            color = RaColors.ToyYellow,
            topLeft = Offset(middle - wide, floor - lift - tall * 2f),
            size = Size(wide * 2f, tall * 2f),
        )
        drawCircle(
            color = RaColors.White.copy(alpha = 0.55f),
            radius = ball * 0.2f,
            center = Offset(middle - ball * 0.35f, floor - lift - tall * 1.45f),
        )
    }
}
