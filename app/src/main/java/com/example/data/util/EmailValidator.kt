package com.example.data.util

import java.security.MessageDigest
import java.util.Locale

sealed interface EmailValidationResult {
    data class Valid(val normalizedEmail: String) : EmailValidationResult
    data class Invalid(val message: String) : EmailValidationResult
}

object EmailValidator {
    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9+._%-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,63}$"
    )

    fun validateGmail(rawInput: String): EmailValidationResult {
        val trimmed = rawInput.trim().lowercase(Locale.ROOT)
        if (trimmed.isEmpty()) {
            return EmailValidationResult.Invalid("Alamat Gmail tidak boleh kosong.")
        }
        if (trimmed.length > 254) {
            return EmailValidationResult.Invalid("Alamat email terlalu panjang (maksimal 254 karakter).")
        }
        if (!EMAIL_REGEX.matches(trimmed)) {
            return EmailValidationResult.Invalid("Format email tidak valid. Contoh: name@gmail.com")
        }
        val domain = trimmed.substringAfter("@")
        if (domain != "gmail.com" && domain != "googlemail.com") {
            return EmailValidationResult.Invalid("Harap masukkan alamat Gmail yang valid (@gmail.com).")
        }
        return EmailValidationResult.Valid(trimmed)
    }

    fun maskEmail(email: String): String {
        val trimmed = email.trim()
        val atIndex = trimmed.indexOf('@')
        if (atIndex <= 0) return "***"
        val local = trimmed.substring(0, atIndex)
        val domain = trimmed.substring(atIndex)
        val visiblePrefix = local.take(2)
        val visibleSuffix = if (local.length > 4) local.takeLast(1) else ""
        return "$visiblePrefix***$visibleSuffix$domain"
    }

    fun sha256Hex(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(value.trim().lowercase(Locale.ROOT).toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
