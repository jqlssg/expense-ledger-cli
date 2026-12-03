package edu.nuist.expense.cli

import edu.nuist.expense.storage.JsonExpenseRepository
import java.nio.file.Files
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class ExpenseLedgerCliTest {
    @Test
    fun `adds lists summarizes and deletes persisted entries`() {
        val repository = JsonExpenseRepository(Files.createTempDirectory("expense-cli").resolve("expenses.json"))
        val cli = ExpenseLedgerCli(repository)
        val addResult = cli.run(
            listOf(
                "add", "--date", "2026-12-03", "--amount", "12.50",
                "--category", "Food", "--note", "Lunch break",
            ),
        )
        val id = addResult.substringAfter("Added ").substringBefore(" ")

        assertEquals("$id | 2026-12-03 | 12.50 | Food | Lunch break", cli.run(listOf("list", "--month", "2026-12")))
        assertEquals("Summary for 2026-12\nTotal: 12.50\nFood: 12.50", cli.run(listOf("summary", "--month", "2026-12")))
        assertEquals("Deleted $id.", cli.run(listOf("delete", "--id", id)))
        assertEquals("No expenses found.", cli.run(listOf("list")))
    }

    @Test
    fun `validates missing options and date and month formats`() {
        val file = Files.createTempDirectory("expense-cli-validation").resolve("expenses.json")
        val cli = ExpenseLedgerCli(JsonExpenseRepository(file))

        assertThrows(IllegalArgumentException::class.java) { cli.run(listOf("add", "--amount", "1.00")) }
        assertThrows(IllegalArgumentException::class.java) {
            cli.run(listOf("add", "--date", "tomorrow", "--amount", "1.00", "--category", "Food"))
        }
        assertThrows(IllegalArgumentException::class.java) { cli.run(listOf("summary", "--month", "2026/12")) }
    }

    @Test
    fun `rejects invalid amounts and repeated or unknown options`() {
        val file = Files.createTempDirectory("expense-cli-options").resolve("expenses.json")
        val cli = ExpenseLedgerCli(JsonExpenseRepository(file))

        assertThrows(IllegalArgumentException::class.java) {
            cli.run(listOf("add", "--date", "2026-12-03", "--amount", "free", "--category", "Food"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            cli.run(
                listOf(
                    "list", "--month", "2026-12", "--month", "2026-11",
                ),
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            cli.run(listOf("list", "--unknown", "value"))
        }
    }

    @Test
    fun `returns useful result when deleting a missing expense`() {
        val file = Files.createTempDirectory("expense-cli-delete").resolve("expenses.json")
        val cli = ExpenseLedgerCli(JsonExpenseRepository(file))

        assertEquals("No expense found with ID missing.", cli.run(listOf("delete", "--id", "missing")))
    }
}
