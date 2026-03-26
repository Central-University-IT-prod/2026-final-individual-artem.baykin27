package com.example.loanhub.domain.validation

object FormValidator {

    private val PASSPORT_REGEX = Regex("^\\d{4}\\s*\\d{6}$")
    private val INN_REGEX = Regex("^\\d{10}(\\d{2})?$")
    private val SNILS_REGEX = Regex("^\\d{3}-\\d{3}-\\d{3}\\s*\\d{2}$")
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val PHONE_REGEX = Regex("^[78]?\\d{10}$")
    private val DATE_REGEX = Regex("^\\d{2}\\.\\d{2}\\.\\d{4}$")

    fun validatePassport(series: String, number: String): String? {
        val seriesErr = validatePassportSeries(series)
        val numberErr = validatePassportNumber(number)
        return when {
            seriesErr != null -> seriesErr
            numberErr != null -> numberErr
            else -> null
        }
    }

    fun validatePassportSeries(value: String): String? =
        if (value.replace("\\s".toRegex(), "").let { it.length == 4 && it.all { c -> c.isDigit() } }) null
        else "4 цифры"

    fun validatePassportNumber(value: String): String? =
        if (value.replace("\\s".toRegex(), "").let { it.length == 6 && it.all { c -> c.isDigit() } }) null
        else "6 цифр"

    fun validateFullNameThreeWords(value: String): String? {
        if (value.isBlank()) return "Поле «ФИО» обязательно"
        val words = value.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return if (words.size == 3) null else "Укажите ФИО: Фамилия Имя Отчество"
    }

    fun validateDepartmentCode(value: String): String? =
        if (Regex("^\\d{3}-\\d{3}$").matches(value.replace("\\s".toRegex(), ""))) null
        else "Формат: XXX-XXX"

    fun validateInn(value: String): String? {
        val cleaned = value.replace("\\s".toRegex(), "")
        return if (INN_REGEX.matches(cleaned)) null else "ИНН: 10 или 12 цифр"
    }

    fun validateSnils(value: String): String? {
        val cleaned = value.replace("\\s".toRegex(), "-")
        return if (SNILS_REGEX.matches(value) || Regex("^\\d{11}$").matches(value)) null
        else "Формат: XXX-XXX-XXX XX"
    }

    fun validateEmail(value: String): String? =
        if (EMAIL_REGEX.matches(value)) null else "Некорректный email"

    fun validatePhone(value: String): String? {
        val cleaned = value.replace(Regex("[^0-9]"), "")
        return if (PHONE_REGEX.matches(value) || (cleaned.length in 10..11)) null
        else "Формат: 79XXXXXXXXX"
    }

    fun validateRequired(value: String, fieldName: String): String? =
        if (value.isBlank()) "Поле «$fieldName» обязательно" else null

    fun validateDate(value: String): String? {
        if (!DATE_REGEX.matches(value)) return "Формат: ДД.ММ.ГГГГ"
        val parts = value.split(".")
        val day = parts[0].toIntOrNull() ?: return "Формат: ДД.ММ.ГГГГ"
        val month = parts[1].toIntOrNull() ?: return "Формат: ДД.ММ.ГГГГ"
        val year = parts[2].toIntOrNull() ?: return "Формат: ДД.ММ.ГГГГ"
        return try {
            val date = java.time.LocalDate.of(year, month, day)
            if (date.isAfter(java.time.LocalDate.now())) "Дата не может быть в будущем"
            else null
        } catch (_: Exception) {
            "Некорректная дата"
        }
    }

    fun validatePositiveNumber(value: String, fieldName: String): String? {
        val num = value.replace("\\s".toRegex(), "").replace(",", ".").toDoubleOrNull()
        return when {
            value.isBlank() -> "Поле «$fieldName» обязательно"
            num == null -> "Введите число"
            num <= 0 -> "Значение должно быть больше 0"
            else -> null
        }
    }

    fun validateTerm(value: String): String? {
        val num = value.toIntOrNull()
        return when {
            value.isBlank() -> "Укажите срок"
            num == null -> "Введите число"
            num < 1 || num > 360 -> "Срок от 1 до 360 месяцев"
            else -> null
        }
    }

    fun validatePostalIndex(value: String): String? =
        if (Regex("^\\d{6}$").matches(value.replace("\\s".toRegex(), ""))) null
        else "Формат: 6 цифр"
}
