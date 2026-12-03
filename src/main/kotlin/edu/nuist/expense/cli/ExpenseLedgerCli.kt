package edu.nuist.expense.cli

import edu.nuist.expense.domain.Expense
import edu.nuist.expense.domain.formatMoney
import edu.nuist.expense.domain.summarize
import edu.nuist.expense.storage.ExpenseRepository
import java.math.BigDecimal
import java.time.DateTimeException
import java.time.LocalDate
import java.time.YearMonth

class ExpenseLedgerCli(private val repository: ExpenseRepository) {
    fun run(arguments: List<String>): String {
        require(arguments.isNotEmpty()) { usage }
        return when (arguments.first()) {
            "add" -> add(arguments.drop(1))
            "list" -> list(arguments.drop(1))
            "delete" -> delete(arguments.drop(1))
            "summary" -> summary(arguments.drop(1))
            "help", "--help", "-h" -> usage
            else -> throw IllegalArgumentException("Unknown command '${arguments.first()}'.\n$usage")
        }
    }

    private fun add(arguments: List<String>): String {
        val options = parseOptions(
            arguments,
            setOf("date", "amount", "category", "note"),
            setOf("date", "amount", "category"),
        )
        val date = parseDate(options.getValue("date"))
        val amount = try {
            BigDecimal(options.getValue("amount"))
        } catch (exception: NumberFormatException) {
            throw IllegalArgumentException("Amount must be a valid decimal number", exception)
        }
        val expense = Expense.create(date, amount, options.getValue("category"), options["note"].orEmpty())
        repository.add(expense)
        return "Added ${expense.id} (${expense.date}, ${formatMoney(expense.amountMinor)}, ${expense.category})"
    }

    private fun list(arguments: List<String>): String {
        val options = parseOptions(arguments, setOf("month"))
        val month = options["month"]?.let(::parseMonth)
        val expenses = repository.all()
            .filter { month == null || YearMonth.from(it.date) == month }
            .sortedWith(compareBy<Expense> { it.date }.thenBy { it.id })
        if (expenses.isEmpty()) return "No expenses found."
        return expenses.joinToString("\n") {
            "${it.id} | ${it.date} | ${formatMoney(it.amountMinor)} | ${it.category}" +
                if (it.note.isEmpty()) "" else " | ${it.note}"
        }
    }

    private fun delete(arguments: List<String>): String {
        val options = parseOptions(arguments, setOf("id"), setOf("id"))
        return if (repository.delete(options.getValue("id"))) {
            "Deleted ${options.getValue("id")}."
        } else {
            "No expense found with ID ${options.getValue("id")}."
        }
    }

    private fun summary(arguments: List<String>): String {
        val options = parseOptions(arguments, setOf("month"), setOf("month"))
        val month = parseMonth(options.getValue("month"))
        val result = summarize(repository.all(), month)
        if (result.byCategory.isEmpty()) return "No expenses found for $month."
        val categories = result.byCategory.entries.joinToString("\n") { (category, amount) ->
            "$category: ${formatMoney(amount)}"
        }
        return "Summary for $month\nTotal: ${formatMoney(result.totalMinor)}\n$categories"
    }

    private fun parseOptions(
        arguments: List<String>,
        allowed: Set<String>,
        required: Set<String> = emptySet(),
    ): Map<String, String> {
        val options = linkedMapOf<String, String>()
        var index = 0
        while (index < arguments.size) {
            val key = arguments[index].removePrefix("--")
            require(arguments[index].startsWith("--") && key in allowed) { "Unknown option '${arguments[index]}'" }
            require(key !in options) { "Option '--$key' was provided more than once" }
            val value = arguments.getOrNull(index + 1)
                ?: throw IllegalArgumentException("Option '--$key' requires a value")
            require(!value.startsWith("--")) { "Option '--$key' requires a value" }
            options[key] = value
            index += 2
        }
        val missing = required - options.keys
        require(missing.isEmpty()) { "Missing required option(s): ${missing.joinToString { "--$it" }}" }
        return options
    }

    private fun parseDate(value: String): LocalDate = try {
        LocalDate.parse(value)
    } catch (exception: DateTimeException) {
        throw IllegalArgumentException("Date must use YYYY-MM-DD format", exception)
    }

    private fun parseMonth(value: String): YearMonth = try {
        YearMonth.parse(value)
    } catch (exception: DateTimeException) {
        throw IllegalArgumentException("Month must use YYYY-MM format", exception)
    }

    companion object {
        const val usage = """Usage:
  expense-ledger add --date YYYY-MM-DD --amount DECIMAL --category NAME [--note TEXT]
  expense-ledger list [--month YYYY-MM]
  expense-ledger delete --id ID
  expense-ledger summary --month YYYY-MM
  expense-ledger help"""
    }
}
