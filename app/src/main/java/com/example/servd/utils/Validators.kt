package com.example.servd.utils

/** Pure credential validation — no Android/Firebase deps, so it is fully unit-testable. */
object Validators {

    fun isValidEmail(email: String): Boolean =
        email.isNotBlank() && email.contains("@") && email.substringAfter("@").contains(".")

    fun isValidPassword(password: String): Boolean =
        password.length >= MIN_PASSWORD_LENGTH

    fun isValidCredentials(email: String, password: String): Boolean =
        isValidEmail(email) && isValidPassword(password)

    const val MIN_PASSWORD_LENGTH = 6
}
