package edu.nuist.expense.storage

import edu.nuist.expense.domain.Expense
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import java.time.DateTimeException
import java.time.LocalDate
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlin.concurrent.read
import kotlin.concurrent.write

class JsonExpenseRepository(private val file: Path) : ExpenseRepository {
    private val lock = ReentrantReadWriteLock()
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    override fun all(): List<Expense> = lock.read { readFile() }

    override fun add(expense: Expense) = lock.write {
        val current = readFile()
        require(current.none { it.id == expense.id }) { "Expense ID already exists" }
        writeFile(current + expense)
    }

    override fun delete(id: String): Boolean = lock.write {
        val current = readFile()
        val remaining = current.filterNot { it.id == id }
        if (remaining.size == current.size) {
            false
        } else {
            writeFile(remaining)
            true
        }
    }

    private fun readFile(): List<Expense> {
        if (!Files.exists(file)) return emptyList()
        val contents = try {
            Files.readString(file)
        } catch (exception: IOException) {
            throw LedgerStorageException("Could not read expense data: ${exception.message}", exception)
        }

        return try {
            json.decodeFromString<List<ExpenseRecord>>(contents).map(::restoreExpense)
        } catch (exception: SerializationException) {
            throw LedgerStorageException("Expense data is invalid: ${exception.message}", exception)
        }
    }

    private fun restoreExpense(record: ExpenseRecord): Expense = try {
        Expense.restore(
            record.id,
            LocalDate.parse(record.date),
            record.amountMinor,
            record.category,
            record.note,
        )
    } catch (exception: DateTimeException) {
        throw SerializationException("Expense data contains an invalid date", exception)
    } catch (exception: IllegalArgumentException) {
        throw SerializationException("Expense data contains an invalid record", exception)
    }

    private fun writeFile(expenses: List<Expense>) {
        val parent = file.toAbsolutePath().parent
        try {
            Files.createDirectories(parent)
            val temporaryFile = Files.createTempFile(parent, "expenses-", ".tmp")
            try {
                val records = expenses.map { expense ->
                    ExpenseRecord(
                        expense.id,
                        expense.date.toString(),
                        expense.amountMinor,
                        expense.category,
                        expense.note,
                    )
                }
                Files.writeString(temporaryFile, json.encodeToString(records))
                try {
                    Files.move(temporaryFile, file, REPLACE_EXISTING, ATOMIC_MOVE)
                } catch (atomicMoveException: AtomicMoveNotSupportedException) {
                    try {
                        Files.move(temporaryFile, file, REPLACE_EXISTING)
                    } catch (fallbackException: IOException) {
                        fallbackException.addSuppressed(atomicMoveException)
                        throw fallbackException
                    }
                }
            } finally {
                Files.deleteIfExists(temporaryFile)
            }
        } catch (exception: IOException) {
            throw LedgerStorageException("Could not write expense data: ${exception.message}", exception)
        }
    }

    @Serializable
    private data class ExpenseRecord(
        val id: String,
        val date: String,
        val amountMinor: Long,
        val category: String,
        val note: String,
    )
}
