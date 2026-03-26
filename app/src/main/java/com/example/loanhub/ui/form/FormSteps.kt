package com.example.loanhub.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusOrder
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.loanhub.domain.model.Currency
import com.example.loanhub.domain.model.LoanType
import com.example.loanhub.ui.components.DateTextField
import com.example.loanhub.ui.components.DepartmentCodeVisualTransformation
import com.example.loanhub.ui.components.formatDepartmentCodeDigits
import com.example.loanhub.ui.components.InnVisualTransformation
import com.example.loanhub.ui.components.PhoneVisualTransformation
import com.example.loanhub.ui.components.SnilsVisualTransformation
import com.example.loanhub.ui.components.SuggestTextField
import com.example.loanhub.data.repository.SuggestRepository
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.testTag

@Composable
fun FormStep0(
    state: FormState,
    loanType: LoanType,
    onUpdate: (String, String) -> Unit,
    onSubmit: () -> Unit = {},
    onValidateField: (String) -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    val refs = remember { List(9) { FocusRequester() } }

    fun focusMod(i: Int, next: FocusRequester?) = Modifier
        .fillMaxWidth()
        .focusRequester(refs[i])
        .then(if (next != null) Modifier.focusOrder { this.next = next } else Modifier)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (loanType.requiresSeparateFio) {
            SuggestTextField(
                value = state.lastName,
                onValueChange = { onUpdate("lastName", it) },
                label = "Фамилия",
                suggestions = { SuggestRepository.suggestSurname(it) },
                modifier = focusMod(0, refs[1]),
                isError = "lastName" in state.errors,
                supportingText = state.errors["lastName"]?.let { { Text(it) } },
                imeAction = ImeAction.Next,
                onFocusLost = { onValidateField("lastName") }
            )
            SuggestTextField(
                value = state.firstName,
                onValueChange = { onUpdate("firstName", it) },
                label = "Имя",
                suggestions = { SuggestRepository.suggestFirstName(it) },
                modifier = focusMod(1, refs[2]),
                isError = "firstName" in state.errors,
                supportingText = state.errors["firstName"]?.let { { Text(it) } },
                imeAction = ImeAction.Next,
                onFocusLost = { onValidateField("firstName") }
            )
            SuggestTextField(
                value = state.middleName,
                onValueChange = { onUpdate("middleName", it) },
                label = "Отчество",
                suggestions = { SuggestRepository.suggestMiddleName(it) },
                modifier = focusMod(2, refs[3]),
                isError = "middleName" in state.errors,
                supportingText = state.errors["middleName"]?.let { { Text(it) } },
                imeAction = ImeAction.Next,
                onFocusLost = { onValidateField("middleName") }
            )
        } else {
            SuggestTextField(
                value = state.fullName,
                onValueChange = { onUpdate("fullName", it) },
                label = "ФИО",
                suggestions = { SuggestRepository.suggestName(it) },
                modifier = focusMod(0, refs[3]).testTag("field_fullName"),
                isError = "fullName" in state.errors,
                supportingText = state.errors["fullName"]?.let { { Text(it) } },
                imeAction = ImeAction.Next,
                onFocusLost = { onValidateField("fullName") }
            )
        }
        OutlinedTextField(
            value = state.passportSeries,
            onValueChange = { onUpdate("passportSeries", it) },
            label = { Text("Серия паспорта") },
            modifier = focusMod(3, refs[4]).onFocusChanged { if (!it.isFocused) onValidateField("passportSeries") }.testTag("field_passportSeries"),
            isError = "passportSeries" in state.errors,
            supportingText = state.errors["passportSeries"]?.let { { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) })
        )
        OutlinedTextField(
            value = state.passportNumber,
            onValueChange = { onUpdate("passportNumber", it) },
            label = { Text("Номер паспорта") },
            modifier = focusMod(4, refs[5]).onFocusChanged { if (!it.isFocused) onValidateField("passportNumber") }.testTag("field_passportNumber"),
            isError = "passportNumber" in state.errors,
            supportingText = state.errors["passportNumber"]?.let { { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) })
        )
        OutlinedTextField(
            value = state.departmentCode,
            onValueChange = { onUpdate("departmentCode", it) },
            label = { Text("Код подразделения") },
            modifier = focusMod(5, refs[6]).onFocusChanged { if (!it.isFocused) onValidateField("departmentCode") }.testTag("field_departmentCode"),
            isError = "departmentCode" in state.errors,
            supportingText = state.errors["departmentCode"]?.let { { Text(it) } },
            singleLine = true,
            visualTransformation = DepartmentCodeVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) })
        )
        SuggestTextField(
            value = state.issuedBy,
            onValueChange = { onUpdate("issuedBy", it) },
            label = "Кем выдан",
            suggestions = {
                val query = if (state.departmentCode.length >= 6)
                    formatDepartmentCodeDigits(state.departmentCode) else it
                SuggestRepository.suggestFmsUnit(query)
            },
            initialQueryWhenEmpty = if (state.departmentCode.length >= 6)
                formatDepartmentCodeDigits(state.departmentCode) else null,
            modifier = focusMod(6, refs[7]).testTag("field_issuedBy"),
            isError = "issuedBy" in state.errors,
            supportingText = state.errors["issuedBy"]?.let { { Text(it) } },
            imeAction = ImeAction.Next,
            onFocusLost = { onValidateField("issuedBy") }
        )
        DateTextField(
            value = state.issueDate,
            onValueChange = { onUpdate("issueDate", it) },
            label = "Дата выдачи (ДД.ММ.ГГГГ)",
            modifier = focusMod(7, refs[8]).testTag("field_issueDate"),
            isError = "issueDate" in state.errors,
            supportingText = state.errors["issueDate"]?.let { { Text(it) } },
            imeAction = ImeAction.Next,
            onFocusLost = { onValidateField("issueDate") }
        )
        SuggestTextField(
            value = state.inn,
            onValueChange = { onUpdate("inn", it) },
            label = "ИНН",
            suggestions = { if (it.length >= 4) SuggestRepository.suggestParty(it) else emptyList() },
            modifier = focusMod(8, null).testTag("field_inn"),
            isError = "inn" in state.errors,
            supportingText = state.errors["inn"]?.let { { Text(it) } },
            imeAction = ImeAction.Done,
            visualTransformation = InnVisualTransformation(),
            keyboardType = KeyboardType.Number,
            onDone = onSubmit,
            onFocusLost = { onValidateField("inn") }
        )
    }
}

@Composable
fun FormStep1(
    state: FormState,
    loanType: LoanType,
    onUpdate: (String, String) -> Unit,
    onSubmit: () -> Unit = {},
    onValidateField: (String) -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    val refs = remember { List(5) { FocusRequester() } }
    val (r0, r1, r2, r3, r4) = refs

    fun focusMod(i: Int, next: FocusRequester?) = Modifier
        .fillMaxWidth()
        .focusRequester(refs[i])
        .then(if (next != null) Modifier.focusOrder { this.next = next } else Modifier)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SuggestTextField(
            value = state.registrationAddress,
            onValueChange = { onUpdate("registrationAddress", it) },
            label = "Адрес постоянной регистрации",
            suggestions = { SuggestRepository.suggestAddress(it) },
            modifier = focusMod(0, r1).testTag("field_registrationAddress"),
            isError = "registrationAddress" in state.errors,
            supportingText = state.errors["registrationAddress"]?.let { { Text(it) } },
            imeAction = ImeAction.Next,
            onFocusLost = { onValidateField("registrationAddress") }
        )
        OutlinedTextField(
            value = state.snils,
            onValueChange = { onUpdate("snils", it) },
            label = { Text("СНИЛС") },
            modifier = focusMod(1, if (loanType != LoanType.CREDIT_CARD) r2 else r3).onFocusChanged { if (!it.isFocused) onValidateField("snils") }.testTag("field_snils"),
            isError = "snils" in state.errors,
            supportingText = state.errors["snils"]?.let { { Text(it) } },
            singleLine = true,
            visualTransformation = SnilsVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) })
        )
        if (loanType != LoanType.CREDIT_CARD) {
            SuggestTextField(
                value = state.email,
                onValueChange = { onUpdate("email", it) },
                label = "Email",
                suggestions = { SuggestRepository.suggestEmail(it) },
                modifier = focusMod(2, r3).testTag("field_email"),
                isError = "email" in state.errors,
                supportingText = state.errors["email"]?.let { { Text(it) } },
                imeAction = ImeAction.Next,
                onFocusLost = { onValidateField("email") }
            )
        }
        OutlinedTextField(
            value = state.phone,
            onValueChange = { onUpdate("phone", it) },
            label = { Text("Номер телефона") },
            modifier = (if (loanType.requiresPostalIndex) focusMod(3, r4) else focusMod(3, null)).onFocusChanged { if (!it.isFocused) onValidateField("phone") }.testTag("field_phone"),
            isError = "phone" in state.errors,
            supportingText = state.errors["phone"]?.let { { Text(it) } },
            singleLine = true,
            visualTransformation = PhoneVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = if (loanType.requiresPostalIndex) ImeAction.Next else ImeAction.Done),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Next) },
                onDone = { if (loanType.requiresPostalIndex) focusManager.moveFocus(FocusDirection.Next) else onSubmit() }
            )
        )
        if (loanType.requiresPostalIndex) {
            OutlinedTextField(
                value = state.postalIndex,
                onValueChange = { onUpdate("postalIndex", it) },
                label = { Text("Почтовый индекс") },
                modifier = focusMod(4, null).onFocusChanged { if (!it.isFocused) onValidateField("postalIndex") },
                isError = "postalIndex" in state.errors,
                supportingText = state.errors["postalIndex"]?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSubmit() })
            )
        }
    }
}

@Composable
fun FormStep2(
    state: FormState,
    loanType: LoanType,
    onUpdate: (String, String) -> Unit,
    onCurrencyChange: (String, Currency) -> Unit,
    onSubmit: () -> Unit = {},
    onValidateField: (String) -> Unit = {}
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SuggestTextField(
            value = state.organizationName,
            onValueChange = { onUpdate("organizationName", it) },
            label = "Название организации",
            suggestions = { SuggestRepository.suggestParty(it) },
            modifier = Modifier.fillMaxWidth().testTag("field_organizationName"),
            isError = "organizationName" in state.errors,
            supportingText = state.errors["organizationName"]?.let { { Text(it) } },
            imeAction = ImeAction.Next,
            onFocusLost = { onValidateField("organizationName") }
        )
        OutlinedTextField(
            value = state.organizationInn,
            onValueChange = { onUpdate("organizationInn", it) },
            label = { Text("ИНН работодателя") },
            modifier = Modifier.fillMaxWidth().onFocusChanged { if (!it.isFocused) onValidateField("organizationInn") }.testTag("field_organizationInn"),
            isError = "organizationInn" in state.errors,
            supportingText = state.errors["organizationInn"]?.let { { Text(it) } },
            singleLine = true,
            visualTransformation = InnVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) })
        )
        if (loanType.requiresPropertyAddress) {
            SuggestTextField(
                value = state.propertyAddress,
                onValueChange = { onUpdate("propertyAddress", it) },
                label = "Адрес объекта покупки",
                suggestions = { SuggestRepository.suggestAddress(it) },
                modifier = Modifier.fillMaxWidth(),
                isError = "propertyAddress" in state.errors,
                supportingText = state.errors["propertyAddress"]?.let { { Text(it) } },
                imeAction = ImeAction.Next,
                onFocusLost = { onValidateField("propertyAddress") }
            )
        }
        if (loanType.requiresCarBrand) {
            SuggestTextField(
                value = state.carBrand,
                onValueChange = { onUpdate("carBrand", it) },
                label = "Марка автомобиля",
                suggestions = { SuggestRepository.suggestCarBrand(it) },
                modifier = Modifier.fillMaxWidth(),
                isError = "carBrand" in state.errors,
                supportingText = state.errors["carBrand"]?.let { { Text(it) } },
                imeAction = ImeAction.Next,
                onFocusLost = { onValidateField("carBrand") }
            )
        }
        CurrencyAmountField(
            value = state.monthlyIncome,
            onValueChange = { onUpdate("monthlyIncome", it) },
            currency = state.monthlyIncomeCurrency,
            onCurrencyChange = { onCurrencyChange("income", it) },
            label = "Ежемесячный доход",
            error = state.errors["monthlyIncome"],
            modifier = Modifier.fillMaxWidth().testTag("field_monthlyIncome"),
            imeAction = ImeAction.Next,
            focusManager = focusManager,
            keyboardType = KeyboardType.Decimal,
            onDone = if (!loanType.requiresLoanAmount && !loanType.requiresTerm) onSubmit else null,
            onFocusLost = { onValidateField("monthlyIncome") }
        )
        if (loanType.requiresLoanAmount) {
            CurrencyAmountField(
                value = state.loanAmount,
                onValueChange = { onUpdate("loanAmount", it) },
                currency = state.loanAmountCurrency,
                onCurrencyChange = { onCurrencyChange("loan", it) },
                label = "Желаемая сумма кредита",
                error = state.errors["loanAmount"],
                modifier = Modifier.fillMaxWidth().testTag("field_loanAmount"),
                imeAction = if (loanType.requiresTerm) ImeAction.Next else ImeAction.Done,
                focusManager = focusManager,
                keyboardType = KeyboardType.Decimal,
                onDone = if (!loanType.requiresTerm) onSubmit else null,
                onFocusLost = { onValidateField("loanAmount") }
            )
        }
        if (loanType.requiresTerm) {
            OutlinedTextField(
                value = state.termMonths,
                onValueChange = { onUpdate("termMonths", it) },
                label = { Text("Срок (месяцев)") },
                modifier = Modifier.fillMaxWidth().onFocusChanged { if (!it.isFocused) onValidateField("termMonths") }.testTag("field_termMonths"),
                isError = "termMonths" in state.errors,
                supportingText = state.errors["termMonths"]?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSubmit() })
            )
        }
    }
}

@Composable
private fun CurrencyAmountField(
    value: String,
    onValueChange: (String) -> Unit,
    currency: Currency,
    onCurrencyChange: (Currency) -> Unit,
    label: String,
    error: String?,
    modifier: Modifier = Modifier.fillMaxWidth(),
    imeAction: ImeAction = ImeAction.Done,
    focusManager: FocusManager? = null,
    keyboardType: KeyboardType = KeyboardType.Decimal,
    onDone: (() -> Unit)? = null,
    onFocusLost: (() -> Unit)? = null
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("$label (${currency.displayName})") },
            modifier = modifier.onFocusChanged { if (!it.isFocused) onFocusLost?.invoke() },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(
                onNext = { focusManager?.moveFocus(FocusDirection.Next) },
                onDone = { if (onDone != null) onDone() else focusManager?.clearFocus() }
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        CurrencySelector(
            selected = currency,
            onSelect = onCurrencyChange
        )
    }
}

@Composable
private fun CurrencySelector(
    selected: Currency,
    onSelect: (Currency) -> Unit
) {
    val currencies = Currency.entries
    Column {
        Text("Валюта:", style = MaterialTheme.typography.labelMedium)
        currencies.chunked(3).forEach { rowCurrencies ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowCurrencies.forEach { curr ->
                    androidx.compose.material3.FilterChip(
                        selected = selected == curr,
                        onClick = { onSelect(curr) },
                        label = { Text(curr.code) }
                    )
                }
            }
        }
    }
}
