package com.raintegration.feature.ar.view

import com.raintegration.core.designsystem.component.ScreenTitle
import com.raintegration.core.designsystem.theme.ClaramenteColors
import com.raintegration.feature.ar.state.ArMode
import com.raintegration.feature.ar.state.ArModel
import com.raintegration.feature.ar.state.ArModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ArHomeScreen(onStart: (ArMode, ArModel) -> Unit) {
    var launching by remember { mutableStateOf<ArModel?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClaramenteColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        ScreenTitle(
            eyebrow = "Realidade aumentada",
            title = "Escolha um modelo",
            subtitle = "Coloque objetos 3D no mundo real pela câmera.",
        )
        ArScannerSection(onScan = { onStart(ArMode.QR, ArModels.default) })
        ArExamplesSection(onOpen = { launching = it })
    }

    launching?.let { model ->
        ArLaunchDialog(
            model = model,
            onStart = { mode ->
                launching = null
                onStart(mode, model)
            },
            onDismiss = { launching = null },
        )
    }
}
