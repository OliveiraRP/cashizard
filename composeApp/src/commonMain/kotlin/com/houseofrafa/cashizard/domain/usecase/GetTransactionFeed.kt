package com.houseofrafa.cashizard.domain.usecase

import com.houseofrafa.cashizard.domain.model.Category
import com.houseofrafa.cashizard.domain.model.CategoryGroup
import com.houseofrafa.cashizard.domain.model.Transaction
import com.houseofrafa.cashizard.domain.model.Wallet
import com.houseofrafa.cashizard.domain.repository.CategoryRepository
import com.houseofrafa.cashizard.domain.repository.TransactionRepository
import com.houseofrafa.cashizard.domain.repository.WalletRepository
import kotlinx.datetime.LocalDate

/**
 * A transaction joined with the display data a row needs. The DB stores only ids;
 * resolving them here keeps the presentation layer free of lookups.
 */
data class TransactionDetails(
    val transaction: Transaction,
    val category: Category?,
    val group: CategoryGroup?,
    val fromWallet: Wallet?,
    val toWallet: Wallet?,
) {
    /** Row title: the category, falling back to the transfer's destination. */
    val title: String
        get() = category?.name ?: toWallet?.name ?: fromWallet?.name.orEmpty()

    /** Icon name for the disc; transfers always use the fixed transfer icon. */
    val icon: String
        get() = category?.icon ?: "arrow-right-left"
}

/** Transactions of one calendar day, newest day first in the feed. */
data class TransactionDay(
    val date: LocalDate,
    val transactions: List<TransactionDetails>,
)

/**
 * Loads the transaction feed for a space and period, resolved and grouped by day.
 * Wallets and categories are fetched once and joined in memory rather than per row.
 */
class GetTransactionFeed(
    private val transactionRepository: TransactionRepository,
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository,
) {
    /**
     * [includeUncategorized] false leaves out expense and income that still
     * await a category; the Transactions tab lists those separately until
     * they are sorted, while a wallet's own history shows everything.
     */
    suspend operator fun invoke(
        spaceId: String,
        from: LocalDate,
        to: LocalDate,
        includeUncategorized: Boolean = true,
    ): List<TransactionDay> {
        val transactions = transactionRepository.getTransactions(spaceId, from, to)
            .filter { includeUncategorized || !it.isUncategorized }
        if (transactions.isEmpty()) return emptyList()

        // Archived wallets still own historical transactions, so include them.
        val spaceWallets = walletRepository.getWallets(spaceId, includeArchived = true)
        val walletsById = spaceWallets.associateBy { it.id } +
            otherSpaceWallets(transactions, spaceWallets.map { it.id }.toSet())
        val groupsWithCategories = categoryRepository.getGroupsWithCategories(spaceId)
        val categoriesById = groupsWithCategories
            .flatMap { it.categories }
            .associateBy { it.id }
        val groupsById = groupsWithCategories.associate { it.group.id to it.group }

        return transactions
            .map { transaction ->
                val category = transaction.categoryId?.let { categoriesById[it] }
                TransactionDetails(
                    transaction = transaction,
                    category = category,
                    group = category?.let { groupsById[it.groupId] },
                    fromWallet = transaction.fromWalletId?.let { walletsById[it] },
                    toWallet = transaction.toWalletId?.let { walletsById[it] },
                )
            }
            .groupBy { it.transaction.occurredOn }
            .map { (date, items) -> TransactionDay(date, items) }
            .sortedByDescending { it.date }
    }

    /**
     * A transfer may cross into another space, so its far side is not among
     * this space's wallets. Those are fetched by id — only the ones the user
     * can see come back; the rest stay unresolved and the UI says whose they are.
     */
    private suspend fun otherSpaceWallets(
        transactions: List<Transaction>,
        known: Set<String>,
    ): Map<String, Wallet> {
        val missing = transactions
            .flatMap { listOfNotNull(it.fromWalletId, it.toWalletId) }
            .filter { it !in known }
            .distinct()
        if (missing.isEmpty()) return emptyMap()
        return runCatching { walletRepository.getWalletsByIds(missing) }
            .getOrDefault(emptyList())
            .associateBy { it.id }
    }
}
