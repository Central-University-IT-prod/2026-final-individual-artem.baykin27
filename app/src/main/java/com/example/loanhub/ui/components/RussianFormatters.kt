package com.example.loanhub.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * VisualTransformation для даты ДД.ММ.ГГГГ.
 * Храним только цифры (до 8), отображаем с точками.
 * Сохраняет позицию курсора через корректный OffsetMapping.
 */
class DateVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(8)
        val formatted = when (digits.length) {
            0 -> ""
            1, 2 -> digits
            3, 4 -> "${digits.take(2)}.${digits.drop(2)}"
            else -> "${digits.take(2)}.${digits.take(4).drop(2)}.${digits.drop(4)}"
        }
        return TransformedText(
            AnnotatedString(formatted),
            DateOffsetMapping(originalLength = digits.length, transformedLength = formatted.length)
        )
    }
}

/** Форматирует 6 цифр кода подразделения в XXX-XXX. */
fun formatDepartmentCodeDigits(digits: String): String {
    val d = digits.filter { it.isDigit() }.take(6)
    return when (d.length) {
        0, 1, 2, 3 -> d
        else -> "${d.take(3)}-${d.drop(3)}"
    }
}

/** Маска кода подразделения XXX-XXX. Храним 6 цифр. */
class DepartmentCodeVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(6)
        val formatted = when (digits.length) {
            0, 1, 2, 3 -> digits
            else -> "${digits.take(3)}-${digits.drop(3)}"
        }
        return TransformedText(
            AnnotatedString(formatted),
            DepartmentCodeOffsetMapping(originalLength = digits.length, transformedLength = formatted.length)
        )
    }
}

private class DepartmentCodeOffsetMapping(val originalLength: Int, val transformedLength: Int) : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int {
        val raw = when {
            offset <= 3 -> offset
            else -> offset + 1
        }
        return raw.coerceIn(0, transformedLength)
    }

    override fun transformedToOriginal(offset: Int): Int {
        val raw = when {
            offset <= 3 -> offset
            else -> (offset - 1).coerceIn(0, originalLength)
        }
        return raw.coerceIn(0, originalLength)
    }
}

/** Маска телефона +7 (XXX) XXX-XX-XX. Храним 10 цифр. */
class PhoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        var digits = text.text.filter { it.isDigit() }
        if (digits.length > 10 && (digits.startsWith("8") || digits.startsWith("7"))) {
            digits = digits.drop(1)
        }
        val main = digits.take(10)
        val formatted = buildString {
            append("+7")
            if (main.isNotEmpty()) append(" ")
            if (main.isNotEmpty()) append("(").append(main.take(3))
            if (main.length > 3) append(") ").append(main.drop(3).take(3))
            if (main.length > 6) append("-").append(main.drop(6).take(2))
            if (main.length > 8) append("-").append(main.drop(8))
        }
        return TransformedText(
            AnnotatedString(formatted),
            PhoneOffsetMapping(originalLength = main.length, transformedLength = formatted.length)
        )
    }
}

private class PhoneOffsetMapping(val originalLength: Int, val transformedLength: Int) : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int {
        if (offset <= 0) return 2
        val raw = when {
            offset <= 3 -> 2 + 1 + 1 + offset
            offset <= 6 -> 2 + 1 + 4 + 2 + (offset - 3)
            offset <= 8 -> 2 + 1 + 4 + 2 + 4 + 1 + (offset - 6)
            else -> 2 + 1 + 4 + 2 + 4 + 1 + 3 + 1 + (offset - 8).coerceAtMost(2)
        }
        return raw.coerceIn(0, transformedLength)
    }

    override fun transformedToOriginal(offset: Int): Int {
        if (offset <= 3) return 0
        val raw = when {
            offset <= 7 -> offset - 4
            offset <= 12 -> offset - 8
            offset <= 15 -> offset - 11
            else -> offset - 13
        }
        return raw.coerceIn(0, originalLength)
    }
}

/** Маска СНИЛС XXX-XXX-XXX XX */
class SnilsVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(11)
        val formatted = when (digits.length) {
            0 -> ""
            1, 2, 3 -> digits
            in 4..6 -> "${digits.take(3)}-${digits.drop(3)}"
            in 7..9 -> "${digits.take(3)}-${digits.take(6).drop(3)}-${digits.drop(6)}"
            else -> "${digits.take(3)}-${digits.take(6).drop(3)}-${digits.take(9).drop(6)} ${digits.drop(9)}"
        }
        return TransformedText(
            AnnotatedString(formatted),
            SnilsOffsetMapping(originalLength = digits.length, transformedLength = formatted.length)
        )
    }
}

private class SnilsOffsetMapping(val originalLength: Int, val transformedLength: Int) : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int {
        val raw = when {
            offset <= 3 -> offset
            offset <= 6 -> offset + 1
            offset <= 9 -> offset + 2
            else -> offset + 3
        }
        return raw.coerceIn(0, transformedLength)
    }

    override fun transformedToOriginal(offset: Int): Int {
        val raw = when {
            offset <= 3 -> offset
            offset <= 7 -> offset - 1
            offset <= 11 -> offset - 2
            else -> offset - 3
        }
        return raw.coerceIn(0, originalLength)
    }
}

/** Маска ИНН XXXX XXXXXX или XXXX XXXXXXXX (10 или 12 цифр) */
class InnVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(12)
        val formatted = when (digits.length) {
            0 -> ""
            in 1..4 -> digits
            in 5..10 -> "${digits.take(4)} ${digits.drop(4)}"
            else -> "${digits.take(4)} ${digits.drop(4)}"
        }
        return TransformedText(
            AnnotatedString(formatted),
            InnOffsetMapping(originalLength = digits.length, transformedLength = formatted.length)
        )
    }
}

private class InnOffsetMapping(val originalLength: Int, val transformedLength: Int) : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int {
        val raw = if (offset <= 4) offset else offset + 1
        return raw.coerceIn(0, transformedLength)
    }

    override fun transformedToOriginal(offset: Int): Int {
        val raw = if (offset <= 4) offset else offset - 1
        return raw.coerceIn(0, originalLength)
    }
}

private class DateOffsetMapping(val originalLength: Int, val transformedLength: Int) : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int {
        val raw = when {
            offset <= 2 -> offset
            offset <= 4 -> offset + 1
            offset <= 8 -> offset + 2
            else -> transformedLength
        }
        return raw.coerceIn(0, transformedLength)
    }

    override fun transformedToOriginal(offset: Int): Int {
        val raw = when {
            offset <= 2 -> offset
            offset <= 5 -> offset - 1
            offset <= 10 -> offset - 2
            else -> originalLength
        }
        return raw.coerceIn(0, originalLength)
    }
}
