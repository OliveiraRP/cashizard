package com.houseofrafa.cashizard.presentation.feature.settings.recurring

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.backhandler.BackCallback
import com.houseofrafa.cashizard.presentation.arch.koinViewModel

/**
 * Hosts the "Recurring Transactions" sheet. No internal stack, so the only
 * navigation it owns is turning a back press into a close request.
 */
class RecurringRulesSheetComponent(
    componentContext: ComponentContext,
    private val onDismiss: () -> Unit,
) : ComponentContext by componentContext {

    val viewModel: RecurringRulesViewModel = koinViewModel()

    init {
        backHandler.register(BackCallback { viewModel.onRequestClose() })
    }

    fun onCloseClick() = viewModel.onRequestClose()

    fun onDismissed() = onDismiss()
}
