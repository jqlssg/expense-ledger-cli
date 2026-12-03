package edu.nuist.expense.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.util.UUID
import kotlin.ConsistentCopyVisibility

private const val MONEY_SCALE = 2
private const val CATEGORY_MAX_LENGTH = 40
private const val NOTE_MAX_LENGTH = 140

@ConsistentCopyVisibility
data class Expense private constructor(
    val id: String,
    val date: LocalDate,
    val amountMinor: Long,
    val category: String,
    val note: String,
) {
    companion object {
        fun create(
            date: LocalDate,
            amount: BigDecimal,
            category: String,
            note: String = "",
            id: String = UUID.randomUUID().toString(),
        ): Expense {
            val cents = try {
                amount.setScale(MONEY_SCALE, RoundingMode.UNNECESSARY)
                    .movePointRight(MONEY_SCALE)
                    .longValueExact()
            } catch (exception: ArithmeticException) {
                throw IllegalArgumentException("Amount must have at most two decimal places", exception)
            }
            return restore(id, date, cents, category, note)
        }

        fun restore(id: String, date: LocalDate, amountMinor: Long, category: String, note: String): Expense {
            val cleanId = id.trim()
            val cleanCategory = category.trim()
            val cleanNote = note.trim()
            require(cleanId.isNotEmpty()) { "Expense ID cannot be empty" }
            require(amountMinor > 0) { "Amount must be greater than zero" }
            require(cleanCategory.isNotEmpty()) { "Category cannot be empty" }
            require(cleanCategory.length <= CATEGORY_MAX_LENGTH) {
                "Category must be $CATEGORY_MAX_LENGTH characters or fewer"
            }
            require(cleanNote.length <= NOTE_MAX_LENGTH) { "Note must be $NOTE_MAX_LENGTH characters or fewer" }
            return Expense(cleanId, date, amountMinor, cleanCategory, cleanNote)
        }
    }
}

fun formatMoney(amountMinor: Long): String = BigDecimal.valueOf(amountMinor, MONEY_SCALE).toPlainString()
