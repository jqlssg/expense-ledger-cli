package edu.nuist.expense.domain

import java.math.BigDecimal
import java.time.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class ExpenseTest {
    private val date = LocalDate.parse("2026-12-03")

    @Test
    fun `stores validated money in minor units and trims text`() {
        val expense = Expense.create(date, BigDecimal("12.30"), "  Food  ", "  Lunch  ", "expense-1")

        assertEquals(1230L, expense.amountMinor)
        assertEquals("Food", expense.category)
        assertEquals("Lunch", expense.note)
        assertEquals("12.30", formatMoney(expense.amountMinor))
    }

    @Test
    fun `rejects excess decimal precision`() {
        assertThrows(IllegalArgumentException::class.java) {
            Expense.create(date, BigDecimal("1.001"), "Food")
        }
    }

    @Test
    fun `rejects non-positive amount and blank category`() {
        assertThrows(IllegalArgumentException::class.java) { Expense.create(date, BigDecimal.ZERO, "Food") }
        assertThrows(IllegalArgumentException::class.java) { Expense.create(date, BigDecimal.ONE, "   ") }
    }
}
