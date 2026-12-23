package com.bgm.personal.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class AppVersionTest {
    @Test
    fun formatsVersionNameAndCode() {
        assertEquals("Version 0.1.0 (1)", formatAppVersion("0.1.0", 1))
        assertEquals("Version 1.4.2 (12)", formatAppVersion("1.4.2", 12))
    }
}
