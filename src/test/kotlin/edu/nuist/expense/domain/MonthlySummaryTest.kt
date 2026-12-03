package edu.nuist.expense.domain

import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MonthlySummaryTest {
    @Test
    fun `aggregates only the requested month by sorted category`() {
        val expenses = listOf(
            Expense.create(LocalDate.parse("2026-12-01"), BigDecimal("2.50"), "Travel", id = "a"),
            Expense.create(LocalDate.parse("2026-12-02"), BigDecimal("4.25"), "Food", id = "b"),
            Expense.create(LocalDate.parse("2026-12-03"), BigDecimal("1.25"), "Food", id = "c"),
            Expense.create(LocalDate.parse("2026-11-30"), BigDecimal("99.00"), "Other", id = "d"),
        )

        val result = summarize(expenses, YearMonth.parse("2026-12"))

        assertEquals(800L, result.totalMinor)
        assertEquals(linkedMapOf("Food" to 550L, "Travel" to 250L), result.byCategory)
    }
}
