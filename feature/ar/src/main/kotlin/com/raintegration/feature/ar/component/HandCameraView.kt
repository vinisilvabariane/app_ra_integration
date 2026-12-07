package com.raintegration.feature.ar.component

import com.raintegration.feature.ar.helper.HandCameraFeed
import com.raintegration.feature.ar.model.TrackedHand
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

@Composable
internal fun HandCameraView(
    feed: HandCameraFeed,
    front: Boolean,
    onHands: (List<TrackedHand>) -> Unit,
    onFailed: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val owner = LocalActivity.current as? ComponentActivity
    val currentOnHands by rememberUpdatedState(onHands)
    val currentOnFailed by rememberUpdatedState(onFailed)
    val preview = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    AndroidView(
        factory = { preview },
        modifier = modifier.fillMaxSize().onSizeChanged { feed.resize(it.width, it.height) },
    )
    DisposableEffect(front, owner) {
        if (owner != null) {
            feed.start(owner, preview, front, { currentOnHands(it) }, { currentOnFailed(it) })
        }
        onDispose {
            feed.stop()
            currentOnHands(emptyList())
        }
    }
}
