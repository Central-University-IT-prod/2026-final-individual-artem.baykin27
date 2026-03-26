package com.example.loanhub.ui.form

import com.example.loanhub.domain.model.LoanType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormValidationTest {

    @Test
    fun validateFormStep0_emptyFields_returnsNoErrors() {
        val state = FormState(currentStep = 0)
        val errors = validateFormStep(state, LoanType.CONSUMER)
        assertTrue(errors.isEmpty())
    }

    @Test
    fun validateFormStep0_invalidPassportSeries_returnsError() {
        val state = FormState(
            currentStep = 0,
            fullName = "Иванов Иван Иванович",
            passportSeries = "12",
            passportNumber = "123456",
            issuedBy = "МВД",
            issueDate = "01.01.1990",
            departmentCode = "123456",
            inn = "1234567890"
        )
        val errors = validateFormStep(state, LoanType.CONSUMER)
        assertEquals("4 цифры", errors["passportSeries"])
    }

    @Test
    fun validateFormStep0_invalidFullName_twoWords_returnsError() {
        val state = FormState(
            currentStep = 0,
            fullName = "Иван Иванов",
            passportSeries = "1234",
            passportNumber = "123456",
            issuedBy = "МВД",
            issueDate = "01.01.1990",
            departmentCode = "123456",
            inn = "1234567890"
        )
        val errors = validateFormStep(state, LoanType.CONSUMER)
        assertTrue(errors.containsKey("fullName"))
    }

    @Test
    fun validateFormStep0_validConsumerData_returnsNoErrors() {
        val state = FormState(
            currentStep = 0,
            fullName = "Иванов Иван Иванович",
            passportSeries = "1234",
            passportNumber = "123456",
            issuedBy = "МВД",
            issueDate = "01.01.1990",
            departmentCode = "123456",
            inn = "1234567890"
        )
        val errors = validateFormStep(state, LoanType.CONSUMER)
        assertTrue(errors.isEmpty())
    }

    @Test
    fun validateFormStep0_leasingUsesFullName_sameAsConsumer() {
        val state = FormState(
            currentStep = 0,
            fullName = "Иванов Иван Иванович",
            passportSeries = "1234",
            passportNumber = "123456",
            issuedBy = "МВД",
            issueDate = "01.01.1990",
            departmentCode = "123456",
            inn = "1234567890"
        )
        val errors = validateFormStep(state, LoanType.LEASING)
        assertTrue(errors.isEmpty())
    }

    @Test
    fun validateFormStep1_emptyFields_returnsNoErrors() {
        val state = FormState(currentStep = 1)
        val errors = validateFormStep(state, LoanType.CONSUMER)
        assertTrue(errors.isEmpty())
    }

    @Test
    fun validateFormStep1_invalidEmail_returnsError() {
        val state = FormState(
            currentStep = 1,
            registrationAddress = "Москва",
            snils = "123-456-789 00",
            email = "invalid",
            phone = "79001234567"
        )
        val errors = validateFormStep(state, LoanType.CONSUMER)
        assertTrue(errors.containsKey("email"))
    }

    @Test
    fun validateFormStep2_invalidMonthlyIncome_returnsError() {
        val state = FormState(
            currentStep = 2,
            organizationName = "ООО Рога",
            organizationInn = "1234567890",
            monthlyIncome = "abc",
            loanAmount = "100000",
            termMonths = "12"
        )
        val errors = validateFormStep(state, LoanType.CONSUMER)
        assertTrue(errors.containsKey("monthlyIncome"))
    }

    @Test
    fun hasAllRequiredFilled_step0_empty_returnsFalse() {
        val state = FormState(currentStep = 0)
        assertTrue(!hasAllRequiredFilled(state, LoanType.CONSUMER))
    }

    @Test
    fun hasAllRequiredFilled_step0_allFilled_returnsTrue() {
        val state = FormState(
            currentStep = 0,
            fullName = "Иванов Иван Иванович",
            passportSeries = "1234",
            passportNumber = "123456",
            issuedBy = "МВД",
            issueDate = "01.01.1990",
            departmentCode = "123456",
            inn = "1234567890"
        )
        assertTrue(hasAllRequiredFilled(state, LoanType.CONSUMER))
    }

    @Test
    fun hasAllRequiredFilled_step0_carLoan_requiresSeparateFio() {
        val state = FormState(
            currentStep = 0,
            lastName = "Иванов",
            firstName = "Иван",
            middleName = "Иванович",
            passportSeries = "1234",
            passportNumber = "123456",
            issuedBy = "МВД",
            issueDate = "01.01.1990",
            departmentCode = "123456",
            inn = "1234567890"
        )
        assertTrue(hasAllRequiredFilled(state, LoanType.CAR_LOAN))
    }
}
