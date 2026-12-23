package com.bgm.personal.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class UiLocalizationTest {
    private val italian = mapOf("Italiano" to "Italiano")

    @Test
    fun englishLeavesTextUnchanged() {
        assertEquals("Statistics", translateUiText("Statistics", emptyMap()))
        assertEquals("12 matches", translateUiText("12 matches", emptyMap()))
    }

    @Test
    fun italianUsesDictionaryAndFormatsDynamicLabels() {
        assertEquals("Statistiche", translateUiText("Statistics", mapOf("Statistics" to "Statistiche")))
        assertEquals("12 partite", translateUiText("12 matches", italian))
        assertEquals("Scegli da 1 a 20 giorni.", translateUiText("Choose from 1 to 20 days.", italian))
        assertEquals("Pagina 2 di 5", translateUiText("Page 2 of 5", italian))
        assertEquals("Ultima sincronizzazione: Dec 23, 2026", translateUiText("Last sync: Dec 23, 2026", italian))
        assertEquals("File modificato: Dec 23, 2026", translateUiText("File modified: Dec 23, 2026", italian))
        assertEquals("+4 altri", translateUiText("+4 more", italian))
        assertEquals("Versione 0.1.0 (1)", translateUiText("Version 0.1.0 (1)", italian))
    }
}
