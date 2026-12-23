package com.bgm.personal.ui

internal const val APP_THEME_LIGHT = "light"
internal const val APP_THEME_DARK = "dark"
internal const val DEFAULT_APP_THEME = APP_THEME_LIGHT

internal fun isDarkTheme(theme: String): Boolean = theme == APP_THEME_DARK
