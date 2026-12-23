package com.bgm.personal.ui

internal object GameSpaceFormRules {
    const val MAX_NAME_LENGTH = 32
    const val MAX_DESCRIPTION_LENGTH = 512

    fun isValid(name: String, description: String): Boolean =
        name.trim().isNotEmpty() &&
            name.trim().length <= MAX_NAME_LENGTH &&
            description.length <= MAX_DESCRIPTION_LENGTH
}
