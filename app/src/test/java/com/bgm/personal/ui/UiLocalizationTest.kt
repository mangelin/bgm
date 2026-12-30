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

    @Test
    fun germanUsesDictionaryAndFormatsDynamicLabels() {
        val german = mapOf("Statistics" to "Statistiken")
        assertEquals("Statistiken", translateUiText("Statistics", german, GERMAN_LANGUAGE))
        assertEquals("12 Partien", translateUiText("12 matches", german, GERMAN_LANGUAGE))
        assertEquals("Wähle zwischen 1 und 20 Tagen.", translateUiText("Choose from 1 to 20 days.", german, GERMAN_LANGUAGE))
        assertEquals("Wähle zwischen 0 und 20 Punkten.", translateUiText("Choose from 0 to 20 points.", german, GERMAN_LANGUAGE))
        assertEquals("Seite 2 von 5", translateUiText("Page 2 of 5", german, GERMAN_LANGUAGE))
        assertEquals("Letzte Synchronisierung: Dec 23, 2026", translateUiText("Last sync: Dec 23, 2026", german, GERMAN_LANGUAGE))
        assertEquals("Datei geändert: Dec 23, 2026", translateUiText("File modified: Dec 23, 2026", german, GERMAN_LANGUAGE))
        assertEquals("+4 weitere", translateUiText("+4 more", german, GERMAN_LANGUAGE))
        assertEquals("Version 0.2.0 (2)", translateUiText("Version 0.2.0 (2)", german, GERMAN_LANGUAGE))
        assertEquals(
            "Gewinner: 5 Pkt. · Podium: 10 für Gold, 6 für Silber, 2 für Bronze",
            translateUiText("Winner: 5 pts · Podium: 10 for gold, 6 for silver, 2 for bronze", german, GERMAN_LANGUAGE),
        )
    }

    @Test
    fun frenchUsesDictionaryAndFormatsDynamicLabels() {
        val french = mapOf("Statistics" to "Statistiques")
        assertEquals("Statistiques", translateUiText("Statistics", french, FRENCH_LANGUAGE))
        assertEquals("12 parties", translateUiText("12 matches", french, FRENCH_LANGUAGE))
        assertEquals("Choisissez entre 1 et 20 jours.", translateUiText("Choose from 1 to 20 days.", french, FRENCH_LANGUAGE))
        assertEquals("Choisissez entre 0 et 20 points.", translateUiText("Choose from 0 to 20 points.", french, FRENCH_LANGUAGE))
        assertEquals("Page 2 sur 5", translateUiText("Page 2 of 5", french, FRENCH_LANGUAGE))
        assertEquals("Dernière synchronisation : Dec 23, 2026", translateUiText("Last sync: Dec 23, 2026", french, FRENCH_LANGUAGE))
        assertEquals("Fichier modifié : Dec 23, 2026", translateUiText("File modified: Dec 23, 2026", french, FRENCH_LANGUAGE))
        assertEquals("+4 autres", translateUiText("+4 more", french, FRENCH_LANGUAGE))
        assertEquals("Version 0.2.0 (2)", translateUiText("Version 0.2.0 (2)", french, FRENCH_LANGUAGE))
        assertEquals(
            "Vainqueur : 5 pts · Podium : 10 pour l’or, 6 pour l’argent, 2 pour le bronze",
            translateUiText("Winner: 5 pts · Podium: 10 for gold, 6 for silver, 2 for bronze", french, FRENCH_LANGUAGE),
        )
    }
}
