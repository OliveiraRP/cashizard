package com.houseofrafa.cashizard.domain.usecase

import com.houseofrafa.cashizard.domain.repository.TransactionRepository
import com.houseofrafa.cashizard.domain.repository.WalletRepository

/**
 * The space's inbox of transactions waiting for a category, newest first and
 * across every month — an import from weeks ago is just as unsorted as today's.
 * They have no category by definition, so only the wallets need resolving.
 */
class GetUncategorizedTransactions(
    private val transactionRepository: TransactionRepository,
    private val walletRepository: WalletRepository,
) {
    suspend operator fun invoke(spaceId: String): List<TransactionDetails> {
        val transactions = transactionRepository.getUncategorizedTransactions(spaceId)
        if (transactions.isEmpty()) return emptyList()

        val walletsById = walletRepository.getWallets(spaceId, includeArchived = true)
            .associateBy { it.id }

        return transactions.map { transaction ->
            TransactionDetails(
                transaction = transaction,
                category = null,
                group = null,
                fromWallet = transaction.fromWalletId?.let { walletsById[it] },
                toWallet = transaction.toWalletId?.let { walletsById[it] },
            )
        }
    }
}
