package com.houseofrafa.cashizard.presentation.feature.settings.recurring

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Trash2
import com.houseofrafa.cashizard.domain.model.TransactionType
import com.houseofrafa.cashizard.presentation.common.dayMonthLabel
import com.houseofrafa.cashizard.presentation.designsystem.components.CashListRow
import com.houseofrafa.cashizard.presentation.designsystem.components.CircleButtonStyle
import com.houseofrafa.cashizard.presentation.designsystem.components.CircleIconButton
import com.houseofrafa.cashizard.presentation.designsystem.components.FormCard
import com.houseofrafa.cashizard.presentation.designsystem.components.IconDisc
import com.houseofrafa.cashizard.presentation.designsystem.components.IconDiscStyle
import com.houseofrafa.cashizard.presentation.designsystem.components.SheetCloseButton
import com.houseofrafa.cashizard.presentation.designsystem.components.SheetScaffold
import com.houseofrafa.cashizard.presentation.designsystem.format.formatEur
import com.houseofrafa.cashizard.presentation.designsystem.theme.CashizardTheme
import com.houseofrafa.cashizard.presentation.designsystem.tokens.CategoryColors
import com.houseofrafa.cashizard.presentation.designsystem.tokens.iconFor

@Composable
fun RecurringRulesSheetContent(
    component: RecurringRulesSheetComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.viewModel.state.collectAsState()
    val colors = CashizardTheme.colors
    val dimens = CashizardTheme.dimens

    SheetScaffold(
        title = "Recurring",
        modifier = modifier,
        leading = { SheetCloseButton(onClick = component::onCloseClick) },
    ) {
        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    color = colors.accent,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(32.dp),
                )
            }

            state.rules.isEmpty() -> CenteredMessage(
                state.errorMessage
                    ?: "No recurring transactions. Turn on \"Repeat monthly\" when adding one to set it up.",
            )

            else -> Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    // A tap outside the armed row backs out of the remove.
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = component.viewModel::onCancelRemove,
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(top = dimens.space8, bottom = dimens.space32),
            ) {
                Text(
                    text = "Created automatically every month. Removing one stops it; " +
                        "transactions it already added are kept.",
                    style = CashizardTheme.typography.footnote,
                    color = colors.textTertiary,
                    modifier = Modifier.padding(
                        start = dimens.screenPadding,
                        end = dimens.screenPadding,
                        bottom = dimens.space12,
                    ),
                )
                FormCard(
                    modifier = Modifier.padding(horizontal = dimens.listPadding),
                    cornerRadius = dimens.radiusCard,
                    separatorInset = dimens.space16 + dimens.iconDisc + dimens.space12,
                    rows = state.rules.map { rule ->
                        {
                            RuleRow(
                                rule = rule,
                                confirming = rule.ruleId == state.confirmingRuleId,
                                onRemoveClick = { component.viewModel.onRemoveClick(rule.ruleId) },
                            )
                        }
                    },
                )
                if (state.errorMessage != null) {
                    Text(
                        text = state.errorMessage.orEmpty(),
                        style = CashizardTheme.typography.footnote,
                        color = colors.errorText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.screenPadding, vertical = dimens.space12),
                    )
                }
                Spacer(Modifier.navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun RuleRow(rule: RecurringRuleRow, confirming: Boolean, onRemoveClick: () -> Unit) {
    val colors = CashizardTheme.colors
    val dimens = CashizardTheme.dimens
    val isTransfer = rule.type == TransactionType.TRANSFER

    val amountColor = when (rule.type) {
        TransactionType.EXPENSE -> colors.negative
        TransactionType.INCOME -> colors.positive
        TransactionType.TRANSFER -> colors.textSecondary
    }
    val amountText = when (rule.type) {
        TransactionType.EXPENSE -> "−${rule.amount.formatEur()}"
        TransactionType.INCOME -> rule.amount.formatEur(withSign = true)
        TransactionType.TRANSFER -> rule.amount.formatEur()
    }
    val schedule = if (rule.active) {
        "Day ${rule.dayOfMonth} · next ${rule.nextRun.dayMonthLabel()}"
    } else {
        "Paused"
    }

    CashListRow(
        title = rule.title,
        subtitle = listOfNotNull(schedule, rule.note).joinToString(" · "),
        minHeight = 0.dp,
        verticalPadding = 10.dp,
        leading = {
            IconDisc(
                icon = iconFor(rule.icon),
                color = if (isTransfer) colors.surfaceRaised else CategoryColors.parse(rule.colorHex),
                style = IconDiscStyle.Solid,
                size = dimens.iconDisc,
                iconSize = 18.dp,
            )
        },
        trailing = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.space8),
            ) {
                Text(text = amountText, style = CashizardTheme.typography.amount, color = amountColor)
                if (confirming) {
                    ConfirmRemovePill(onClick = onRemoveClick)
                } else {
                    CircleIconButton(
                        icon = Lucide.Trash2,
                        onClick = onRemoveClick,
                        contentDescription = "Remove recurring transaction",
                        style = CircleButtonStyle.Neutral,
                        size = 30.dp,
                        iconSize = 15.dp,
                    )
                }
            }
        },
    )
}

/** The armed state of the remove button: an explicit red "Remove", iOS-style. */
@Composable
private fun ConfirmRemovePill(onClick: () -> Unit) {
    val colors = CashizardTheme.colors
    val dimens = CashizardTheme.dimens
    Text(
        text = "Remove",
        style = CashizardTheme.typography.footnoteStrong,
        color = colors.onAccent,
        modifier = Modifier
            .background(colors.negative, RoundedCornerShape(dimens.radiusPill))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = dimens.space12, vertical = 7.dp),
    )
}

@Composable
private fun CenteredMessage(message: String) {
    Box(
        modifier = Modifier.fillMaxSize().padding(CashizardTheme.dimens.space32),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = CashizardTheme.typography.footnote,
            color = CashizardTheme.colors.textTertiary,
            textAlign = TextAlign.Center,
        )
    }
}
