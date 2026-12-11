package com.raintegration.navigation

import com.raintegration.feature.music.view.IntroScreen
import com.raintegration.feature.music.view.LessonScreen
import com.raintegration.feature.music.view.MusicScreen
import com.raintegration.feature.music.viewmodel.LearnViewModel
import com.raintegration.feature.music.viewmodel.MusicViewModel
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

@Composable
fun AppNavigation(musicViewModel: MusicViewModel, learnViewModel: LearnViewModel) {
    val state by musicViewModel.state.collectAsState()
    val learn by learnViewModel.state.collectAsState()
    var intro by rememberSaveable { mutableStateOf(true) }
    AnimatedContent(
        targetState = intro,
        transitionSpec = { fadeIn(tween(500)) togetherWith fadeOut(tween(400)) },
        label = "intro",
    ) { showing ->
        if (showing) {
            IntroScreen(onDone = { intro = false })
        } else {
            AnimatedContent(
                targetState = learn.run != null,
                transitionSpec = {
                    if (targetState) {
                        (slideInVertically { it / 4 } + fadeIn()) togetherWith fadeOut()
                    } else {
                        fadeIn() togetherWith (slideOutVertically { it / 4 } + fadeOut())
                    }
                },
                label = "lesson",
            ) { inLesson ->
                val run = learn.run
                if (inLesson && run != null) {
                    LessonScreen(run = run, actions = learnViewModel.actions)
                } else {
                    MusicScreen(state = state, actions = musicViewModel.actions, learn = learn, learnActions = learnViewModel.actions)
                }
            }
        }
    }
}
