package com.raintegration.feature.ar.viewmodel

import com.raintegration.feature.ar.state.ArMode
import com.raintegration.feature.ar.state.ArModels
import com.raintegration.feature.ar.state.ArStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArExperienceViewModelTest {

    private fun qrSession() = ArExperienceViewModel().apply { start(ArMode.QR, ArModels.SOLAR) }

    @Test
    fun eachNewQrAddsAModel() {
        val viewModel = qrSession()
        viewModel.onQr("raintegration:solar")
        viewModel.onQr("raintegration:agua")
        assertEquals(listOf(ArModels.SOLAR, ArModels.AGUA), viewModel.state.value.qrModels)
        assertEquals(ArModels.AGUA, viewModel.state.value.model)
        assertEquals("Sistema Solar + Molécula de água", viewModel.state.value.title)
    }

    @Test
    fun readingTheSameQrAgainDoesNotDuplicate() {
        val viewModel = qrSession()
        viewModel.onQr("raintegration:solar")
        viewModel.onQr("raintegration:solar")
        assertEquals(listOf(ArModels.SOLAR), viewModel.state.value.qrModels)
    }

    @Test
    fun unknownQrKeepsPlacedModels() {
        val viewModel = qrSession()
        viewModel.onQr("raintegration:solar")
        viewModel.onQr("https://outro-site")
        assertEquals(listOf(ArModels.SOLAR), viewModel.state.value.qrModels)
        assertEquals("https://outro-site", viewModel.state.value.unknownCode)
    }

    @Test
    fun clearRemovesEveryModel() {
        val viewModel = qrSession()
        viewModel.onQr("raintegration:solar")
        viewModel.onQr("raintegration:agua")
        viewModel.onRescan()
        assertEquals(emptyList<Any>(), viewModel.state.value.qrModels)
        assertNull(viewModel.state.value.model)
    }

    @Test
    fun viewerRunsWithoutCameraOrArCore() {
        val viewModel = ArExperienceViewModel().apply { start(ArMode.VIEWER, ArModels.AGUA) }
        assertEquals(ArStage.RUNNING, viewModel.state.value.stage)
        assertEquals(ArModels.AGUA, viewModel.state.value.model)
        assertEquals("Molécula de água", viewModel.state.value.title)
    }

    @Test
    fun switchingToTheViewerKeepsTheModelAndClearsTheFailure() {
        val viewModel = ArExperienceViewModel().apply { start(ArMode.MARKER, ArModels.SOLIDOS) }
        viewModel.onSessionFailed("sem câmera")
        assertEquals(ArStage.FAILED, viewModel.state.value.stage)
        viewModel.onViewer()
        assertEquals(ArMode.VIEWER, viewModel.state.value.mode)
        assertEquals(ArModels.SOLIDOS, viewModel.state.value.model)
        assertNull(viewModel.state.value.failure)
        assertEquals(ArStage.RUNNING, viewModel.state.value.stage)
    }

    @Test
    fun switchingToTheViewerFromQrPicksTheFirstAvailableModel() {
        val viewModel = ArExperienceViewModel()
        viewModel.start(ArMode.QR, ArModels.SOLAR, available = listOf(ArModels.AGUA, ArModels.SOLAR))
        viewModel.onViewer()
        assertEquals(ArModels.AGUA, viewModel.state.value.model)
    }

    @Test
    fun trackingHintsAreKeptUntilTrackingRecovers() {
        val viewModel = ArExperienceViewModel().apply { start(ArMode.MARKER, ArModels.SOLAR) }
        viewModel.onTrackingHint("Mova o celular mais devagar")
        assertEquals("Mova o celular mais devagar", viewModel.state.value.trackingHint)
        viewModel.onTrackingHint(null)
        assertNull(viewModel.state.value.trackingHint)
    }
}
