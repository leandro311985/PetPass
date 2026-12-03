package com.leandro.petpass.presentation.common

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DateInputTest {
    @Test
    fun `accepts valid leap day`() {
        assertTrue("29022024".isValidDateDigits())
    }

    @Test
    fun `rejects invalid calendar dates`() {
        assertFalse("29022023".isValidDateDigits())
        assertFalse("32122024".isValidDateDigits())
        assertFalse("01132024".isValidDateDigits())
    }

    @Test
    fun `rejects incomplete or non numeric dates`() {
        assertFalse("0101202".isValidDateDigits())
        assertFalse("01a12024".isValidDateDigits())
    }
}
