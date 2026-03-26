package com.example.loanhub

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * E2E test for the critical path: Credits -> Form -> Preview.
 * Covers consumer loan flow as representative for all form types.
 */
@RunWith(AndroidJUnit4::class)
class FormCriticalPathTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun consumerLoan_formToPreview_success() {
        // 1. Navigate to Credits tab
        composeTestRule.onNode(hasText("Кредиты")).performClick()

        // 2. Click Consumer loan
        composeTestRule.onNode(hasText("Потребительский кредит")).performClick()

        // 3. Step 0: Fill passport and personal data
        composeTestRule.onNode(hasTestTag("field_fullName")).performTextInput("Иванов Иван Иванович")
        composeTestRule.onNode(hasTestTag("field_passportSeries")).performTextInput("1234")
        composeTestRule.onNode(hasTestTag("field_passportNumber")).performTextInput("123456")
        composeTestRule.onNode(hasTestTag("field_departmentCode")).performTextInput("123456")
        composeTestRule.onNode(hasTestTag("field_issuedBy")).performTextInput("МВД России")
        composeTestRule.onNode(hasTestTag("field_issueDate")).performTextInput("01011990")
        composeTestRule.onNode(hasTestTag("field_inn")).performTextInput("1234567890")

        composeTestRule.onNode(hasTestTag("button_next")).performClick()

        // 4. Step 1: Fill contacts
        composeTestRule.onNode(hasTestTag("field_registrationAddress")).performTextInput("Москва")
        composeTestRule.onNode(hasTestTag("field_snils")).performTextInput("12345678900")
        composeTestRule.onNode(hasTestTag("field_email")).performTextInput("test@example.com")
        composeTestRule.onNode(hasTestTag("field_phone")).performTextInput("79001234567")

        composeTestRule.onNode(hasTestTag("button_next")).performClick()

        // 5. Step 2: Fill financial data
        composeTestRule.onNode(hasTestTag("field_organizationName")).performTextInput("ООО Тест")
        composeTestRule.onNode(hasTestTag("field_organizationInn")).performTextInput("1234567890")
        composeTestRule.onNode(hasTestTag("field_monthlyIncome")).performTextInput("50000")
        composeTestRule.onNode(hasTestTag("field_loanAmount")).performTextInput("100000")
        composeTestRule.onNode(hasTestTag("field_termMonths")).performTextInput("12")

        composeTestRule.onNode(hasTestTag("button_next")).performClick()

        // 6. Verify we reached Preview screen
        composeTestRule.onNode(hasText("Предварительный просмотр")).assertExists()
    }
}
