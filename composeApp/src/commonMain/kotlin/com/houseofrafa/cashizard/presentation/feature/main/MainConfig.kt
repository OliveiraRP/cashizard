package com.houseofrafa.cashizard.presentation.feature.main

import com.houseofrafa.cashizard.presentation.feature.transactions.addtransaction.EditTransactionArgs
import kotlinx.serialization.Serializable

/** The tab destinations, as persisted by the child stack. */
@Serializable
sealed interface MainConfig {
    @Serializable
    data object Transactions : MainConfig

    @Serializable
    data object Wallets : MainConfig

    @Serializable
    data object Analytics : MainConfig

    @Serializable
    data object Settings : MainConfig
}

/** What the modal page sheet can be opened at. */
@Serializable
sealed interface SheetConfig {
    @Serializable
    data object AddTransaction : SheetConfig

    @Serializable
    data class EditTransaction(val args: EditTransactionArgs) : SheetConfig

    /** The inbox of transactions still waiting for a category. */
    @Serializable
    data object Uncategorized : SheetConfig

    /** Settings' list of monthly recurring transactions. */
    @Serializable
    data object RecurringRules : SheetConfig

    @Serializable
    data object AddWallet : SheetConfig

    @Serializable
    data object AddAccount : SheetConfig

    @Serializable
    data object EditWallets : SheetConfig

    @Serializable
    data class WalletDetails(val walletId: String) : SheetConfig

    @Serializable
    data object FilterCategories : SheetConfig

    @Serializable
    data object EditProfile : SheetConfig

    /** The standalone Edit-Categories sheet, opened from Settings. */
    @Serializable
    data object EditCategories : SheetConfig

    @Serializable
    data object ConnectBankAccount : SheetConfig

    /** Settings' "Automatic Categorization Rules" sheet. */
    @Serializable
    data object EditRules : SheetConfig
}
