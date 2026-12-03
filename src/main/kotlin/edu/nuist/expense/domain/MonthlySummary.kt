package edu.nuist.expense.domain

import java.time.YearMonth

data class MonthlySummary(
    val month: YearMonth,
    val totalMinor: Long,
    val byCategory: Map<String, Long>,
)

fun summarize(expenses: List<Expense>, month: YearMonth): MonthlySummary {
    val categoryTotals = expenses.asSequence()
        .filter { YearMonth.from(it.date) == month }
        .groupingBy { it.category }
        .fold(0L) { total, expense -> Math.addExact(total, expense.amountMinor) }
        .toSortedMap()

    return MonthlySummary(month, categoryTotals.values.fold(0L, Math::addExact), categoryTotals)
}
