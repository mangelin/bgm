package com.bgm.personal.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppThemeTest {
    @Test
    fun italianLanguageLabelIsTranslated() {
        assertTrue(translateUiText("Language", mapOf("Language" to "Lingua")) == "Lingua")
    }

    @Test
    fun darkThemeIsSelectedOnlyForDarkSetting() {
        assertTrue(isDarkTheme(APP_THEME_DARK))
        assertFalse(isDarkTheme(APP_THEME_LIGHT))
        assertFalse(isDarkTheme(DEFAULT_APP_THEME))
    }
}
