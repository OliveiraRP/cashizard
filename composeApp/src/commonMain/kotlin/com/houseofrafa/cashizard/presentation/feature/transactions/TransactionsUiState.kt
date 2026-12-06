package com.houseofrafa.cashizard.presentation.feature.transactions

import com.houseofrafa.cashizard.domain.usecase.TransactionDay
import com.houseofrafa.cashizard.presentation.common.MemberBadge
import kotlinx.datetime.LocalDate

data class TransactionsUiState(
    /** The first day of the displayed month. */
    val month: LocalDate,
    /** The month's transactions, minus any still waiting for a category. */
    val days: List<TransactionDay> = emptyList(),
    val totals: MonthTotals = MonthTotals(),
    /** Transactions waiting for a category, across every month. */
    val uncategorizedCount: Int = 0,
    /**
     * Who is who, by user id — filled only in a shared space, which is the only
     * place a row needs to say who added it.
     */
    val members: Map<String, MemberBadge> = emptyMap(),
    val loading: Boolean = true,
    val errorMessage: String? = null,
) {
    val isEmpty: Boolean get() = !loading && errorMessage == null && days.isEmpty()

    val hasUncategorized: Boolean get() = uncategorizedCount > 0
}
