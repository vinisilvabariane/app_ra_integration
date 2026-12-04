package com.raintegration.screenshot

import com.android.tools.screenshot.PreviewTest
import com.raintegration.core.designsystem.theme.ClaramenteTheme
import com.raintegration.feature.ar.view.ArHomeScreen
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@PreviewTest
@Preview(showBackground = true, device = PreviewDevices.PHONE)
@Composable
fun ArHomePreview() {
    ClaramenteTheme {
        ArHomeScreen(onStart = { _, _ -> })
    }
}
