package com.houseofrafa.cashizard.presentation.feature.transactions.uncategorized

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.stack.animation.slide
import com.arkivanov.decompose.extensions.compose.stack.animation.stackAnimation
import com.houseofrafa.cashizard.domain.model.TransactionType
import com.houseofrafa.cashizard.domain.usecase.TransactionDetails
import com.houseofrafa.cashizard.presentation.common.daySectionLabel
import com.houseofrafa.cashizard.presentation.designsystem.components.FormCard
import com.houseofrafa.cashizard.presentation.designsystem.components.SectionHeader
import com.houseofrafa.cashizard.presentation.designsystem.components.SheetCloseButton
import com.houseofrafa.cashizard.presentation.designsystem.components.SheetScaffold
import com.houseofrafa.cashizard.presentation.designsystem.theme.CashizardTheme
import com.houseofrafa.cashizard.presentation.feature.transactions.TransactionRow
import com.houseofrafa.cashizard.presentation.feature.transactions.addtransaction.AddTransactionSheetContent

/**
 * The inbox sheet. The list and the embedded edit form each draw their own
 * header, so the push slides the whole page — the form is a complete sheet
 * page in its own right.
 */
@Composable
fun UncategorizedSheetContent(
    component: UncategorizedSheetComponent,
    modifier: Modifier = Modifier,
) {
    Children(
        stack = component.stack,
        modifier = modifier.fillMaxSize(),
        animation = stackAnimation(slide()),
    ) { created ->
        when (val child = created.instance) {
            UncategorizedSheetComponent.Child.List -> UncategorizedListPage(component)

            is UncategorizedSheetComponent.Child.Categorize -> {
                val formState by child.component.viewModel.state.collectAsState()
                // Saved, deleted or backed out of: the form only ever asks to
                // close, and here closing means returning to the list.
                LaunchedEffect(formState.closeRequested) {
                    if (formState.closeRequested) child.component.onDismissed()
                }
                AddTransactionSheetContent(child.component)
            }
        }
    }
}

@Composable
private fun UncategorizedListPage(component: UncategorizedSheetComponent) {
    val state by component.viewModel.state.collectAsState()
    val colors = CashizardTheme.colors
    val dimens = CashizardTheme.dimens

    SheetScaffold(
        title = "Uncategorized",
        leading = { SheetCloseButton(onClick = component::onCloseClick) },
    ) {
        when {
            state.loading && state.days.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    color = colors.accent,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(32.dp),
                )
            }

            state.errorMessage != null -> Box(
                Modifier.fillMaxSize().padding(dimens.space32),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = state.errorMessage.orEmpty(),
                    style = CashizardTheme.typography.footnote,
                    color = colors.textTertiary,
                    textAlign = TextAlign.Center,
                )
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = "Imported from your bank without a matching rule. Pick a category for each.",
                    style = CashizardTheme.typography.footnote,
                    color = colors.textTertiary,
                    modifier = Modifier.padding(horizontal = dimens.screenPadding, vertical = dimens.space4),
                )
                state.days.forEach { day ->
                    SectionHeader(title = day.date.daySectionLabel())
                    FormCard(
                        modifier = Modifier.padding(horizontal = dimens.listPadding),
                        cornerRadius = dimens.radiusCard,
                        separatorInset = dimens.space16 + dimens.iconDisc + dimens.space12,
                        rows = day.transactions.map { details ->
                            {
                                TransactionRow(
                                    details = details,
                                    members = emptyMap(),
                                    title = details.inboxTitle(),
                                    subtitle = details.inboxSubtitle(),
                                    onClick = { component.onTransactionClick(details.transaction) },
                                )
                            }
                        },
                    )
                }
                Spacer(Modifier.padding(bottom = dimens.space32).navigationBarsPadding())
            }
        }
    }
}

/** With no category to name it, the bank's own description is the best title. */
private fun TransactionDetails.inboxTitle(): String =
    transaction.description?.takeIf { it.isNotBlank() }
        ?: transaction.note?.takeIf { it.isNotBlank() }
        ?: if (transaction.type == TransactionType.INCOME) "Income" else "Expense"

/** Which wallet it landed in — what you need to know before filing it. */
private fun TransactionDetails.inboxSubtitle(): String? =
    (if (transaction.type == TransactionType.INCOME) toWallet else fromWallet)?.name
