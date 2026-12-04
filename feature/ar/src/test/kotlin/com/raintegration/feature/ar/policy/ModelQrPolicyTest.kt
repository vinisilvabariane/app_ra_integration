package com.raintegration.feature.ar.policy

import org.junit.Assert.assertEquals
import org.junit.Test

class ModelQrPolicyTest {

    @Test
    fun prefixedCodesResolveToTheModelId() {
        assertEquals("solar", ModelQrPolicy.idFrom(" RAINTEGRATION:SOLAR "))
    }

    @Test
    fun bareIdsAreAccepted() {
        assertEquals("solar", ModelQrPolicy.idFrom("solar"))
    }
}
