package com.example.servd

import com.example.servd.utils.Validators
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorsTest {

    @Test
    fun `valid email and 6+ char password pass`() {
        assertTrue(Validators.isValidCredentials("chef@servd.app", "secret1"))
    }

    @Test
    fun `email without at sign is invalid`() {
        assertFalse(Validators.isValidEmail("chef.servd.app"))
    }

    @Test
    fun `email without domain dot is invalid`() {
        assertFalse(Validators.isValidEmail("chef@servd"))
    }

    @Test
    fun `blank email is invalid`() {
        assertFalse(Validators.isValidEmail("   "))
    }

    @Test
    fun `password shorter than minimum is invalid`() {
        assertFalse(Validators.isValidPassword("12345"))
        assertTrue(Validators.isValidPassword("123456"))
    }

    @Test
    fun `credentials fail when either field is bad`() {
        assertFalse(Validators.isValidCredentials("bad-email", "secret1"))
        assertFalse(Validators.isValidCredentials("chef@servd.app", "123"))
    }
}
