package com.houseofrafa.cashizard.presentation.feature.transactions.uncategorized

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.backhandler.BackCallback
import com.houseofrafa.cashizard.domain.model.Transaction
import com.houseofrafa.cashizard.presentation.arch.koinViewModel
import com.houseofrafa.cashizard.presentation.feature.transactions.addtransaction.AddTransactionSheetComponent
import com.houseofrafa.cashizard.presentation.feature.transactions.addtransaction.EditTransactionArgs

/**
 * Hosts the uncategorized inbox: a list, and the full edit form pushed on top
 * of it for one transaction at a time.
 *
 * The form is the very same [AddTransactionSheetComponent] the Transactions tab
 * opens, embedded as a child, so categorizing here offers everything editing
 * does — including "Always categorize this way". When it asks to close (saved,
 * deleted, or backed out of) this pops back to the list instead.
 */
class UncategorizedSheetComponent(
    componentContext: ComponentContext,
    private val onDismiss: () -> Unit,
) : ComponentContext by componentContext {

    private val navigation = StackNavigation<UncategorizedSheetConfig>()

    val viewModel: UncategorizedViewModel = koinViewModel()

    val stack: Value<ChildStack<*, Child>> = childStack(
        source = navigation,
        serializer = UncategorizedSheetConfig.serializer(),
        initialConfiguration = UncategorizedSheetConfig.List,
        handleBackButton = false,
        childFactory = ::createChild,
    )

    init {
        // The embedded form registers its own back handling and, as a child,
        // gets the press first; this only ever sees it on the list.
        backHandler.register(
            BackCallback {
                if (stack.value.backStack.isEmpty()) viewModel.onRequestClose() else navigation.pop()
            },
        )
    }

    fun onCloseClick() = viewModel.onRequestClose()

    fun onDismissed() = onDismiss()

    fun onTransactionClick(transaction: Transaction) =
        navigation.pushNew(UncategorizedSheetConfig.Categorize(EditTransactionArgs.of(transaction)))

    /** The embedded form is done; the list reloads on its own from the save. */
    fun onFormClosed() = navigation.pop()

    private fun createChild(config: UncategorizedSheetConfig, context: ComponentContext): Child =
        when (config) {
            UncategorizedSheetConfig.List -> Child.List

            is UncategorizedSheetConfig.Categorize -> Child.Categorize(
                AddTransactionSheetComponent(
                    componentContext = context,
                    editing = config.args.toEditing(),
                    embedded = true,
                    onDismiss = ::onFormClosed,
                ),
            )
        }

    sealed interface Child {
        data object List : Child

        data class Categorize(val component: AddTransactionSheetComponent) : Child
    }
}
