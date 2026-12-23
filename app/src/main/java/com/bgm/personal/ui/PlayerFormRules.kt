package com.bgm.personal.ui

import java.time.LocalDate

internal val PLAYER_GENDERS = listOf("M", "F", "N")

internal fun isValidPlayer(
    name: String,
    surname: String,
    nickname: String,
    mail: String,
    birthdate: String,
    gender: String,
): Boolean {
    val emailIsValid = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(mail.trim())
    val birthdateIsValid = runCatching { LocalDate.parse(birthdate) }.isSuccess
    return name.isNotBlank() &&
        surname.isNotBlank() &&
        nickname.isNotBlank() &&
        emailIsValid &&
        birthdateIsValid &&
        gender in PLAYER_GENDERS
}

internal fun isValidPlayerGameSpaceSelection(gameSpaceIds: Set<Long>): Boolean = gameSpaceIds.isNotEmpty()

internal fun playerGenderLabel(gender: String): String = when (gender) {
    "M" -> "Male"
    "F" -> "Female"
    else -> "Non Applicable"
}
