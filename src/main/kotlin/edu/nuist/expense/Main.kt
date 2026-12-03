package edu.nuist.expense

import edu.nuist.expense.cli.ExpenseLedgerCli
import edu.nuist.expense.storage.JsonExpenseRepository
import edu.nuist.expense.storage.LedgerStorageException
import java.nio.file.Path
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    val dataFile = System.getenv("EXPENSE_LEDGER_FILE")
        ?.takeIf(String::isNotBlank)
        ?.let(Path::of)
        ?: Path.of("data", "expenses.json")

    try {
        println(ExpenseLedgerCli(JsonExpenseRepository(dataFile)).run(args.toList()))
    } catch (exception: IllegalArgumentException) {
        System.err.println("Error: ${exception.message}")
        exitProcess(2)
    } catch (exception: LedgerStorageException) {
        System.err.println("Storage error: ${exception.message}")
        exitProcess(1)
    }
}
