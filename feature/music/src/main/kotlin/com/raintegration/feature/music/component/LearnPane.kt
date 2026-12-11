package com.raintegration.feature.music.component

import com.raintegration.core.data.model.LearningProgress
import com.raintegration.core.designsystem.component.BrandMark
import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.music.model.LearnUnit
import com.raintegration.feature.music.model.Lesson
import com.raintegration.feature.music.policy.LessonPolicy
import com.raintegration.feature.music.state.MusicLayout
import com.raintegration.feature.music.state.NodeState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.sin

@Composable
internal fun LearnPane(progress: LearningProgress, onOpen: (Lesson) -> Unit, modifier: Modifier = Modifier) {
    val current = LessonPolicy.current(progress.stars)
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        LearnHeader(progress = progress, onOpen = onOpen)
        LearnUnit.entries.forEach { unit ->
            val color = RaColors.Trail[unit.ordinal % RaColors.Trail.size]
            val lessons = Lesson.entries.filter { it.unit == unit }
            val done = lessons.count { (progress.stars[it.name] ?: 0) > 0 }
            val swings = (0..lessons.size).map { index -> sin((index + unit.ordinal) * 1.25).toFloat() * MusicLayout.NodeSwing }
            Spacer(Modifier.height(30.dp))
            UnitBanner(unit = unit, color = color, done = done, total = lessons.size, practice = lessons.any { it.practice })
            Spacer(Modifier.height(18.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        val row = MusicLayout.NodeRow.toPx()
                        val center = MusicLayout.NodeCenter.toPx()
                        val points = swings.mapIndexed { index, swing -> Offset(size.width / 2f + swing.dp.toPx(), index * row + center) }
                        val dash = PathEffect.dashPathEffect(floatArrayOf(1f, 22.dp.toPx()))
                        for (index in 0 until points.lastIndex) {
                            val from = points[index]
                            val to = points[index + 1]
                            val path = Path().apply {
                                moveTo(from.x, from.y)
                                cubicTo(from.x, from.y + row * 0.5f, to.x, to.y - row * 0.5f, to.x, to.y)
                            }
                            val reached = index < lessons.size && (progress.stars[lessons[index].name] ?: 0) > 0
                            drawPath(
                                path,
                                if (reached) color.copy(alpha = 0.85f) else RaColors.StageLine,
                                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round, pathEffect = dash),
                            )
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                lessons.forEachIndexed { index, lesson ->
                    val stars = progress.stars[lesson.name] ?: 0
                    val state = when {
                        lesson == current -> NodeState.CURRENT
                        stars > 0 -> NodeState.DONE
                        LessonPolicy.unlocked(lesson, progress.stars) -> NodeState.OPEN
                        else -> NodeState.LOCKED
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(MusicLayout.NodeRow), contentAlignment = Alignment.TopCenter) {
                        LessonNode(lesson = lesson, state = state, stars = stars, color = color, shift = swings[index].dp, onClick = { onOpen(lesson) })
                        if (index == 1) {
                            BrandMark(
                                modifier = Modifier
                                    .offset(x = if (swings[index] >= 0f) (-124).dp else 124.dp, y = MusicLayout.NodeCenter - 28.dp)
                                    .size(56.dp),
                                background = null,
                            )
                        }
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().height(MusicLayout.TrophyRow), contentAlignment = Alignment.TopCenter) {
                    TrophyNode(complete = done == lessons.size, shift = swings[lessons.size].dp)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
