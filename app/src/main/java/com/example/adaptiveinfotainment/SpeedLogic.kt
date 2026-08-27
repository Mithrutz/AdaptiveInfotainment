package com.example.adaptiveinfotainment

object SpeedLogic {

    /**
     * Valideaza inputul utilizatorului pentru limita custom (US2).
     * Returneaza null daca e valid, sau un mesaj de eroare daca nu.
     */
    fun validateSpeedLimitInput(input: String): Float? {
        val value = input.trim().toFloatOrNull() ?: return null
        if (value <= 0f) return null
        if (value > 300f) return null // limita superioara rezonabila (mph)
        return value
    }

    /**
     * Determina daca vehiculul depaseste limita activa (US3/US4).
     */
    fun isOverspeeding(currentSpeed: Float, activeLimit: Float): Boolean {
        return currentSpeed > activeLimit
    }
}