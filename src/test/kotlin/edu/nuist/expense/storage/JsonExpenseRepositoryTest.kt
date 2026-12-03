package edu.nuist.expense.storage

import edu.nuist.expense.domain.Expense
import java.math.BigDecimal
import java.nio.file.Files
import java.time.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class JsonExpenseRepositoryTest {
    @Test
    fun `persists expenses and deletes by id`() {
        val directory = Files.createTempDirectory("expense-ledger-test")
        val file = directory.resolve("nested/expenses.json")
        val repository = JsonExpenseRepository(file)
        val expense = Expense.create(LocalDate.parse("2026-12-01"), BigDecimal("9.99"), "Travel", id = "id-1")

        repository.add(expense)

        assertEquals(listOf(expense), JsonExpenseRepository(file).all())
        assertFalse(repository.delete("missing"))
        assertTrue(repository.delete("id-1"))
        assertTrue(repository.all().isEmpty())
    }

    @Test
    fun `reports malformed persisted data explicitly`() {
        val file = Files.createTempFile("expense-ledger-invalid", ".json")
        Files.writeString(file, "not-json")

        assertThrows(LedgerStorageException::class.java) { JsonExpenseRepository(file).all() }
    }

    @Test
    fun `reports invalid records in persisted data explicitly`() {
        val file = Files.createTempFile("expense-ledger-invalid-record", ".json")
        Files.writeString(
            file,
            """[{"id":"id-1","date":"not-a-date","amountMinor":500,"category":"Food","note":""}]""",
        )

        assertThrows(LedgerStorageException::class.java) { JsonExpenseRepository(file).all() }
    }
}
