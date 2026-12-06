package com.houseofrafa.cashizard.presentation.feature.settings.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.houseofrafa.cashizard.domain.model.Category
import com.houseofrafa.cashizard.domain.model.CategoryGroup
import com.houseofrafa.cashizard.domain.model.RecurringRule
import com.houseofrafa.cashizard.domain.model.TransactionType
import com.houseofrafa.cashizard.domain.model.Wallet
import com.houseofrafa.cashizard.domain.repository.CategoryRepository
import com.houseofrafa.cashizard.domain.repository.RecurringRuleRepository
import com.houseofrafa.cashizard.domain.repository.WalletRepository
import com.houseofrafa.cashizard.domain.session.SpaceSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Settings' list of monthly recurring transactions for the active space.
 *
 * The server's pg_cron job materializes these rules; removing one here deletes
 * the rule, so nothing new is created from it. Transactions it already made
 * stay — the schema just unlinks them (`on delete set null`).
 */
class RecurringRulesViewModel(
    private val recurringRuleRepository: RecurringRuleRepository,
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository,
    private val spaceSession: SpaceSession,
) : ViewModel() {

    private val _state = MutableStateFlow(RecurringRulesUiState())
    val state: StateFlow<RecurringRulesUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onRequestClose() = _state.update { it.copy(closeRequested = true) }

    /** First tap arms the row; the second, on the same row, removes the rule. */
    fun onRemoveClick(ruleId: String) {
        if (_state.value.confirmingRuleId != ruleId) {
            _state.update { it.copy(confirmingRuleId = ruleId, errorMessage = null) }
            return
        }
        viewModelScope.launch {
            try {
                recurringRuleRepository.deleteRule(ruleId)
                _state.update { current ->
                    current.copy(
                        rules = current.rules.filterNot { it.ruleId == ruleId },
                        confirmingRuleId = null,
                    )
                }
                spaceSession.notifyDataChanged()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(confirmingRuleId = null, errorMessage = "Couldn't remove it. Please try again.")
                }
            }
        }
    }

    /** Tapping anywhere else backs out of a pending remove. */
    fun onCancelRemove() = _state.update { it.copy(confirmingRuleId = null) }

    private fun load() {
        viewModelScope.launch {
            try {
                val spaceId = spaceSession.requireSpaceId()
                val rules = recurringRuleRepository.getRules(spaceId)
                val spaceWallets = walletRepository.getWallets(spaceId, includeArchived = true)
                // A transfer rule may reach into another space.
                val missing = rules
                    .flatMap { listOfNotNull(it.fromWalletId, it.toWalletId) }
                    .filter { id -> spaceWallets.none { it.id == id } }
                val wallets = (spaceWallets + runCatching { walletRepository.getWalletsByIds(missing) }
                    .getOrDefault(emptyList()))
                    .associateBy { it.id }
                val groups = categoryRepository.getGroupsWithCategories(spaceId)
                val categories = groups.flatMap { entry -> entry.categories.map { it to entry.group } }
                    .associateBy { (category, _) -> category.id }

                _state.update {
                    it.copy(
                        rules = rules
                            .sortedWith(compareBy<RecurringRule> { rule -> !rule.active }.thenBy { rule -> rule.dayOfMonth })
                            .map { rule -> rule.toRow(wallets, categories) },
                        loading = false,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(loading = false, errorMessage = "Couldn't load your recurring transactions.")
                }
            }
        }
    }

    private fun RecurringRule.toRow(
        wallets: Map<String, Wallet>,
        categories: Map<String, Pair<Category, CategoryGroup>>,
    ): RecurringRuleRow {
        val entry = categoryId?.let { categories[it] }
        val isTransfer = type == TransactionType.TRANSFER
        val title = if (isTransfer) {
            val from = fromWalletId?.let { wallets[it]?.name } ?: "Another space"
            val to = toWalletId?.let { wallets[it]?.name } ?: "Another space"
            "$from → $to"
        } else {
            entry?.first?.name ?: "Uncategorized"
        }
        return RecurringRuleRow(
            ruleId = id,
            type = type,
            amount = amount,
            title = title,
            note = note?.takeIf { it.isNotBlank() },
            icon = if (isTransfer) "arrow-right-left" else entry?.first?.icon.orEmpty(),
            colorHex = if (isTransfer) null else entry?.second?.color,
            dayOfMonth = dayOfMonth,
            nextRun = nextRun,
            active = active,
        )
    }
}
