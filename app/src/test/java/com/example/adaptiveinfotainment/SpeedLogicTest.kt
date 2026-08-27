package com.example.adaptiveinfotainment

import org.junit.Assert.*
import org.junit.Test

class SpeedLogicTest {

    // ===================== US2 — Custom Speed Limit Input Validation =====================

    // ---- Equivalence Classes ----

    @Test
    fun validateInput_validPositiveInteger_returnsValue() {
        assertEquals(65f, SpeedLogic.validateSpeedLimitInput("65"))
    }

    @Test
    fun validateInput_validDecimalValue_returnsValue() {
        assertEquals(72.5f, SpeedLogic.validateSpeedLimitInput("72.5"))
    }

    @Test
    fun validateInput_nonNumericText_returnsNull() {
        assertNull(SpeedLogic.validateSpeedLimitInput("abc"))
    }

    @Test
    fun validateInput_emptyString_returnsNull() {
        assertNull(SpeedLogic.validateSpeedLimitInput(""))
    }

    @Test
    fun validateInput_whitespaceOnly_returnsNull() {
        assertNull(SpeedLogic.validateSpeedLimitInput("   "))
    }

    @Test
    fun validateInput_negativeValue_returnsNull() {
        assertNull(SpeedLogic.validateSpeedLimitInput("-10"))
    }

    // ---- Boundary Value Analysis ----

    @Test
    fun validateInput_zero_returnsNull() {
        // Boundary: 0 este limita inferioara invalida
        assertNull(SpeedLogic.validateSpeedLimitInput("0"))
    }

    @Test
    fun validateInput_justAboveZero_returnsValue() {
        // Boundary: 0.1 este prima valoare valida deasupra pragului
        assertEquals(0.1f, SpeedLogic.validateSpeedLimitInput("0.1"))
    }

    @Test
    fun validateInput_justBelowZero_returnsNull() {
        // Boundary: -0.1 este imediat sub pragul invalid
        assertNull(SpeedLogic.validateSpeedLimitInput("-0.1"))
    }

    @Test
    fun validateInput_upperBoundaryValue_returnsValue() {
        // Boundary: 300 este limita superioara valida (inclusiv)
        assertEquals(300f, SpeedLogic.validateSpeedLimitInput("300"))
    }

    @Test
    fun validateInput_justAboveUpperBoundary_returnsNull() {
        // Boundary: 300.1 depaseste limita superioara
        assertNull(SpeedLogic.validateSpeedLimitInput("300.1"))
    }

    // ---- Negative Tests ----

    @Test
    fun validateInput_specialCharacters_returnsNull() {
        assertNull(SpeedLogic.validateSpeedLimitInput("!@#"))
    }

    @Test
    fun validateInput_mixedAlphanumeric_returnsNull() {
        assertNull(SpeedLogic.validateSpeedLimitInput("65mph"))
    }

    @Test
    fun validateInput_multipleDecimalPoints_returnsNull() {
        assertNull(SpeedLogic.validateSpeedLimitInput("6.5.2"))
    }

    // ===================== US3/US4 — Overspeed Detection =====================

    // ---- Equivalence Classes ----

    @Test
    fun isOverspeeding_speedWellBelowLimit_returnsFalse() {
        assertFalse(SpeedLogic.isOverspeeding(30f, 65f))
    }

    @Test
    fun isOverspeeding_speedWellAboveLimit_returnsTrue() {
        assertTrue(SpeedLogic.isOverspeeding(100f, 65f))
    }

    @Test
    fun isOverspeeding_speedIsZero_returnsFalse() {
        assertFalse(SpeedLogic.isOverspeeding(0f, 65f))
    }

    // ---- Boundary Value Analysis ----

    @Test
    fun isOverspeeding_speedEqualsLimit_returnsFalse() {
        // Boundary: exact la limita = NU e overspeeding (nu poate fi "peste" daca e egal)
        assertFalse(SpeedLogic.isOverspeeding(65f, 65f))
    }

    @Test
    fun isOverspeeding_speedOneUnitAboveLimit_returnsTrue() {
        // Boundary: prima valoare care declanseaza alerta
        assertTrue(SpeedLogic.isOverspeeding(65.1f, 65f))
    }

    @Test
    fun isOverspeeding_speedOneUnitBelowLimit_returnsFalse() {
        // Boundary: ultima valoare inainte de alerta
        assertFalse(SpeedLogic.isOverspeeding(64.9f, 65f))
    }

    // ---- Negative Tests ----

    @Test
    fun isOverspeeding_negativeSpeed_returnsFalse() {
        // Negativ: viteza negativa nu are sens fizic, dar nu trebuie sa crape logica
        assertFalse(SpeedLogic.isOverspeeding(-5f, 65f))
    }

    @Test
    fun isOverspeeding_negativeLimit_speedPositive_returnsTrue() {
        // Negativ: limita invalida (negativa) - orice viteza pozitiva e "peste"
        assertTrue(SpeedLogic.isOverspeeding(10f, -5f))
    }

    @Test
    fun isOverspeeding_zeroLimit_anyPositiveSpeed_returnsTrue() {
        assertTrue(SpeedLogic.isOverspeeding(1f, 0f))
    }
}