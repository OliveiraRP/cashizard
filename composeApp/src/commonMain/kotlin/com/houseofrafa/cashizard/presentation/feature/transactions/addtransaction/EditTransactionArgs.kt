package com.houseofrafa.cashizard.presentation.feature.transactions.addtransaction

import com.houseofrafa.cashizard.domain.model.Money
import com.houseofrafa.cashizard.domain.model.Transaction
import com.houseofrafa.cashizard.domain.model.TransactionSource
import com.houseofrafa.cashizard.domain.model.TransactionType
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

/**
 * A transaction to edit, as a navigation config can carry it: primitives
 * only, so the config stays trivially serializable and the form prefills
 * without a refetch. Shared by every stack that opens the edit form.
 */
@Serializable
data class EditTransactionArgs(
    val transactionId: String,
    val type: String,
    val amountCents: Long,
    val fromWalletId: String?,
    val toWalletId: String?,
    val categoryId: String?,
    val occurredOn: String,
    val note: String,
    val description: String?,
    val source: String,
) {
    fun toEditing(): EditingTransaction = EditingTransaction(
        id = transactionId,
        type = TransactionType.fromWire(type),
        amount = Money(amountCents),
        fromWalletId = fromWalletId,
        toWalletId = toWalletId,
        categoryId = categoryId,
        occurredOn = LocalDate.parse(occurredOn),
        note = note,
        description = description,
        source = TransactionSource.fromWire(source),
    )

    companion object {
        fun of(transaction: Transaction): EditTransactionArgs = EditTransactionArgs(
            transactionId = transaction.id,
            type = transaction.type.wire,
            amountCents = transaction.amount.cents,
            fromWalletId = transaction.fromWalletId,
            toWalletId = transaction.toWalletId,
            categoryId = transaction.categoryId,
            occurredOn = transaction.occurredOn.toString(),
            note = transaction.note.orEmpty(),
            description = transaction.description,
            source = transaction.source.wire,
        )
    }
}
