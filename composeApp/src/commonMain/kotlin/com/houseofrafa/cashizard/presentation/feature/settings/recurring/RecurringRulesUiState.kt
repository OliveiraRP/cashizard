package com.houseofrafa.cashizard.presentation.feature.settings.recurring

import com.houseofrafa.cashizard.domain.model.Money
import com.houseofrafa.cashizard.domain.model.TransactionType
import kotlinx.datetime.LocalDate

/** One recurring rule, with its category and wallets already resolved for display. */
data class RecurringRuleRow(
    val ruleId: String,
    val type: TransactionType,
    val amount: Money,
    /** The category, or "From → To" for a transfer. */
    val title: String,
    val note: String?,
    /** Icon name from the registry; a transfer always uses the transfer icon. */
    val icon: String,
    /** Group color hex; null for transfers, which are always gray. */
    val colorHex: String?,
    val dayOfMonth: Int,
    val nextRun: LocalDate,
    val active: Boolean,
)

data class RecurringRulesUiState(
    val rules: List<RecurringRuleRow> = emptyList(),
    /**
     * The rule whose remove button was tapped once. A second tap removes it —
     * stopping a salary or rent by a stray tap would be easy to miss.
     */
    val confirmingRuleId: String? = null,
    val loading: Boolean = true,
    val errorMessage: String? = null,
    /** The sheet has asked to close; the host plays the dismiss animation. */
    val closeRequested: Boolean = false,
)
