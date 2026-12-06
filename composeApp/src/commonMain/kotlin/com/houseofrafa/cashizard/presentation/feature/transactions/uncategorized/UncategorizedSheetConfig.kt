package com.houseofrafa.cashizard.presentation.feature.transactions.uncategorized

import com.houseofrafa.cashizard.presentation.feature.transactions.addtransaction.EditTransactionArgs
import kotlinx.serialization.Serializable

/** The entries on the uncategorized sheet's push stack. */
@Serializable
sealed interface UncategorizedSheetConfig {
    /** Every transaction still waiting for a category. */
    @Serializable
    data object List : UncategorizedSheetConfig

    /** The full edit form, opened on one of them. */
    @Serializable
    data class Categorize(val args: EditTransactionArgs) : UncategorizedSheetConfig
}
