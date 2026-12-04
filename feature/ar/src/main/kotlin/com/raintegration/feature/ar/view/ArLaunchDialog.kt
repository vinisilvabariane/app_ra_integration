package com.raintegration.feature.ar.view

import com.raintegration.core.designsystem.theme.ClaramenteColors
import com.raintegration.feature.ar.component.ArLaunchPanel
import com.raintegration.feature.ar.state.ArMode
import com.raintegration.feature.ar.state.ArModel
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArLaunchDialog(model: ArModel, onStart: (ArMode) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ClaramenteColors.White,
    ) {
        ArLaunchPanel(model = model, onStart = onStart)
    }
}
