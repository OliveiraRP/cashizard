package com.houseofrafa.cashizard.presentation.feature.transactions.uncategorized

import com.houseofrafa.cashizard.domain.usecase.TransactionDay

data class UncategorizedUiState(
    /** Grouped by day, newest first, across every month. */
    val days: List<TransactionDay> = emptyList(),
    val loading: Boolean = true,
    val errorMessage: String? = null,
    /**
     * The sheet has asked to close; the host plays the dismiss animation. Set
     * on its own once the last transaction is categorized.
     */
    val closeRequested: Boolean = false,
)
