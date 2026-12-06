package com.houseofrafa.cashizard.presentation.feature.transactions.uncategorized

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.houseofrafa.cashizard.domain.session.SpaceSession
import com.houseofrafa.cashizard.domain.usecase.GetUncategorizedTransactions
import com.houseofrafa.cashizard.domain.usecase.TransactionDay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The uncategorized inbox. Reloads after every save — categorizing one
 * transaction bumps the session's data version — and asks to close once
 * nothing is left, which drops the user back on the Transactions tab.
 */
class UncategorizedViewModel(
    private val getUncategorizedTransactions: GetUncategorizedTransactions,
    private val spaceSession: SpaceSession,
) : ViewModel() {

    private val _state = MutableStateFlow(UncategorizedUiState())
    val state: StateFlow<UncategorizedUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        combine(
            spaceSession.activeSpaceId.filterNotNull(),
            spaceSession.dataVersion,
        ) { spaceId, version -> spaceId to version }
            .distinctUntilChanged()
            .onEach { (spaceId, _) -> load(spaceId) }
            .launchIn(viewModelScope)
    }

    fun onRequestClose() = _state.update { it.copy(closeRequested = true) }

    private fun load(spaceId: String) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(loading = true, errorMessage = null) }
            try {
                val days = getUncategorizedTransactions(spaceId)
                    .groupBy { it.transaction.occurredOn }
                    .map { (date, items) -> TransactionDay(date, items) }
                    .sortedByDescending { it.date }
                _state.update {
                    it.copy(
                        days = days,
                        loading = false,
                        closeRequested = it.closeRequested || days.isEmpty(),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(loading = false, errorMessage = "Couldn't load your transactions.")
                }
            }
        }
    }
}
