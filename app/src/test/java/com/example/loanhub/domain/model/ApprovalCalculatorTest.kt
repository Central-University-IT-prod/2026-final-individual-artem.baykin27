package com.example.loanhub.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ApprovalCalculatorTest {

    @Test
    fun monthlyPayment_calculatesCorrectly() {
        val payment = ApprovalCalculator.monthlyPayment(100000.0, 12)
        assertEquals(8791.59, payment, 0.01)
    }

    @Test
    fun calculate_highProbability_whenLowRatio() {
        assertEquals(
            ApprovalProbability.HIGH,
            ApprovalCalculator.calculate(100000, 30000.0)
        )
    }

    @Test
    fun calculate_mediumProbability_whenMediumRatio() {
        assertEquals(
            ApprovalProbability.MEDIUM,
            ApprovalCalculator.calculate(100000, 45000.0)
        )
    }

    @Test
    fun calculate_lowProbability_whenHighRatio() {
        assertEquals(
            ApprovalProbability.LOW,
            ApprovalCalculator.calculate(100000, 60000.0)
        )
    }
}
