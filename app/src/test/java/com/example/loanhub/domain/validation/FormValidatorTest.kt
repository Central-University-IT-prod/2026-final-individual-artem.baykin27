package com.example.loanhub.domain.validation

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FormValidatorTest {

    @Test
    fun validatePassport_validFormat_returnsNull() {
        assertNull(FormValidator.validatePassport("1234", "567890"))
    }

    @Test
    fun validatePassport_invalidFormat_returnsError() {
        assertNotNull(FormValidator.validatePassport("123", "56789"))
    }

    @Test
    fun validateInn_valid10Digits_returnsNull() {
        assertNull(FormValidator.validateInn("1234567890"))
    }

    @Test
    fun validateInn_valid12Digits_returnsNull() {
        assertNull(FormValidator.validateInn("123456789012"))
    }

    @Test
    fun validateEmail_valid_returnsNull() {
        assertNull(FormValidator.validateEmail("test@example.com"))
    }

    @Test
    fun validateEmail_invalid_returnsError() {
        assertNotNull(FormValidator.validateEmail("invalid"))
    }

    @Test
    fun validateDate_futureDate_returnsError() {
        val futureYear = java.time.LocalDate.now().year + 1
        assertNotNull(FormValidator.validateDate("01.01.$futureYear"))
    }

    @Test
    fun validateDate_pastDate_returnsNull() {
        assertNull(FormValidator.validateDate("01.01.1990"))
    }

    @Test
    fun validateFullName_twoWords_returnsError() {
        assertNotNull(FormValidator.validateFullNameThreeWords("Иван Иванов"))
    }

    @Test
    fun validateFullName_threeWords_returnsNull() {
        assertNull(FormValidator.validateFullNameThreeWords("Иванов Иван Иванович"))
    }

    @Test
    fun validateRequired_blank_returnsError() {
        assertNotNull(FormValidator.validateRequired("", "Тест"))
    }

    @Test
    fun validateRequired_filled_returnsNull() {
        assertNull(FormValidator.validateRequired("value", "Тест"))
    }

    @Test
    fun validatePostalIndex_valid6Digits_returnsNull() {
        assertNull(FormValidator.validatePostalIndex("123456"))
    }

    @Test
    fun validatePostalIndex_invalid_returnsError() {
        assertNotNull(FormValidator.validatePostalIndex("12345"))
    }

    @Test
    fun validateTerm_valid_returnsNull() {
        assertNull(FormValidator.validateTerm("12"))
    }

    @Test
    fun validateTerm_invalid_returnsError() {
        assertNotNull(FormValidator.validateTerm("999"))
    }

    @Test
    fun validatePositiveNumber_valid_returnsNull() {
        assertNull(FormValidator.validatePositiveNumber("1000", "Сумма"))
    }

    @Test
    fun validatePositiveNumber_negative_returnsError() {
        assertNotNull(FormValidator.validatePositiveNumber("-1", "Сумма"))
    }
}
