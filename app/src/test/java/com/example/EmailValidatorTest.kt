package com.example

import com.example.data.model.VerificationStatus
import com.example.data.util.EmailValidationResult
import com.example.data.util.EmailValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmailValidatorTest {
    @Test
    fun `empty email is rejected`() {
        val result = EmailValidator.validateGmail("   ")
        assertTrue(result is EmailValidationResult.Invalid)
    }

    @Test
    fun `invalid format email is rejected`() {
        val result = EmailValidator.validateGmail("not-an-email")
        assertTrue(result is EmailValidationResult.Invalid)
    }

    @Test
    fun `non gmail domain is rejected`() {
        val result = EmailValidator.validateGmail("user@outlook.com")
        assertTrue(result is EmailValidationResult.Invalid)
    }

    @Test
    fun `valid gmail is normalized and accepted`() {
        val result = EmailValidator.validateGmail("  Name.Test@Gmail.com ")
        assertTrue(result is EmailValidationResult.Valid)
        assertEquals("name.test@gmail.com", (result as EmailValidationResult.Valid).normalizedEmail)
    }

    @Test
    fun `maskEmail hides middle characters`() {
        val masked = EmailValidator.maskEmail("farelfahreza@gmail.com")
        assertEquals("fa***a@gmail.com", masked)
    }

    @Test
    fun `VerificationStatus fromRaw safely falls back to BELUM_DIPROSES`() {
        assertEquals(VerificationStatus.BELUM_DIPROSES, VerificationStatus.fromRaw("UNKNOWN_VALUE"))
        assertEquals(VerificationStatus.BERHASIL_DIVERIFIKASI, VerificationStatus.fromRaw("BERHASIL_DIVERIFIKASI"))
    }
}
