package com.example.loanhub.domain.model

import androidx.compose.ui.graphics.Color

enum class ApprovalProbability(val displayName: String, val color: Color) {
    HIGH("Высокая", Color(0xFF4CAF50)),
    MEDIUM("Средняя", Color(0xFFFFEB3B)),
    LOW("Низкая", Color(0xFFF44336))
}

object ApprovalCalculator {
    private const val INTEREST_RATE = 0.10

    /**
     * Вычисляет ежемесячный платёж по аннуитетной формуле.
     * P = S * (r * (1+r)^n) / ((1+r)^n - 1)
     */
    fun monthlyPayment(principal: Double, termMonths: Int): Double {
        if (termMonths <= 0) return 0.0
        val r = INTEREST_RATE / 12
        val n = termMonths.toDouble()
        return principal * (r * Math.pow(1 + r, n)) / (Math.pow(1 + r, n) - 1)
    }

    /**
     * N = (ежемес. платёж / ежемес. доход) * 100
     * Высокая: N <= 40
     * Средняя: 40 < N <= 50
     * Низкая: N > 50
     */
    fun calculate(monthlyIncomeRub: Int, monthlyPayment: Double): ApprovalProbability {
        if (monthlyIncomeRub <= 0) return ApprovalProbability.LOW
        val n = (monthlyPayment / monthlyIncomeRub) * 100
        return when {
            n <= 40 -> ApprovalProbability.HIGH
            n <= 50 -> ApprovalProbability.MEDIUM
            else -> ApprovalProbability.LOW
        }
    }
}
