package com.bgm.personal.ui

internal fun categorySlug(name: String): String =
    name.trim().lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')

internal fun isValidCategory(name: String, description: String): Boolean =
    name.isNotBlank() && name.length <= 32 &&
        description.isNotBlank() && description.length <= 512
