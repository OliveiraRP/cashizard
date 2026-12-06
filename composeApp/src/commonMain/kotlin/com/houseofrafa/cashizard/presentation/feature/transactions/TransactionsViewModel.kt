package com.houseofrafa.cashizard.presentation.feature.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.houseofrafa.cashizard.domain.repository.TransactionRepository
import com.houseofrafa.cashizard.domain.session.SpaceSession
import com.houseofrafa.cashizard.domain.usecase.GetTransactionFeed
import com.houseofrafa.cashizard.presentation.common.currentMonthStart
import com.houseofrafa.cashizard.presentation.common.endOfMonth
import com.houseofrafa.cashizard.presentation.common.memberBadges
import com.houseofrafa.cashizard.presentation.common.nextMonth
import com.houseofrafa.cashizard.presentation.common.previousMonth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/**
 * The Transactions tab: one month at a time, grouped by day, plus a count of
 * the transactions still waiting for a category. Reloads when the month
 * changes, the space changes, or a transaction is saved.
 */
class TransactionsViewModel(
    private val getTransactionFeed: GetTransactionFeed,
    private val transactionRepository: TransactionRepository,
    private val spaceSession: SpaceSession,
) : ViewModel() {

    private val _state = MutableStateFlow(TransactionsUiState(month = currentMonthStart()))
    val state: StateFlow<TransactionsUiState> = _state.asStateFlow()

    private var loadJob: Job? = null
    private var loadedSpaceId: String? = null

    init {
        combine(
            spaceSession.activeSpaceId.filterNotNull(),
            _state.map { it.month }.distinctUntilChanged(),
            spaceSession.dataVersion,
        ) { spaceId, month, version -> Triple(spaceId, month, version) }
            .distinctUntilChanged()
            .onEach { (spaceId, month, _) -> load(spaceId, month) }
            .launchIn(viewModelScope)

        // Only a shared space attributes rows to people.
        combine(spaceSession.activeSpace, spaceSession.currentUserId) { space, userId ->
            space?.takeIf { it.isShared }
                ?.memberBadges(userId)
                ?.associateBy { it.userId }
                .orEmpty()
        }
            .onEach { members -> _state.update { it.copy(members = members) } }
            .launchIn(viewModelScope)

        viewModelScope.launch { spaceSession.ensureLoaded() }
    }

    fun onPreviousMonth() = _state.update { it.copy(month = it.month.previousMonth()) }

    fun onNextMonth() = _state.update { it.copy(month = it.month.nextMonth()) }

    private fun load(spaceId: String, month: LocalDate) {
        // Switching space is "a different person's app": the old space's rows
        // must not linger on screen while the new ones load.
        val spaceChanged = spaceId != loadedSpaceId
        loadedSpaceId = spaceId

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update {
                if (spaceChanged) {
                    it.copy(
                        days = emptyList(),
                        totals = MonthTotals(),
                        uncategorizedCount = 0,
                        loading = true,
                        errorMessage = null,
                    )
                } else {
                    it.copy(loading = true, errorMessage = null)
                }
            }
            try {
                val uncategorized = async {
                    // The prompt is a convenience; failing to count must not
                    // take the whole month's list down with it.
                    runCatching { transactionRepository.getUncategorizedTransactions(spaceId).size }
                        .getOrDefault(0)
                }
                val days = getTransactionFeed(
                    spaceId = spaceId,
                    from = month,
                    to = month.endOfMonth(),
                    includeUncategorized = false,
                )
                _state.update {
                    it.copy(
                        days = days,
                        totals = days.monthTotals(),
                        uncategorizedCount = uncategorized.await(),
                        loading = false,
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
