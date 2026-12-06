package com.houseofrafa.cashizard.presentation.feature.transactions.addtransaction

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.houseofrafa.cashizard.domain.model.TransactionType
import com.houseofrafa.cashizard.domain.model.Wallet
import com.houseofrafa.cashizard.presentation.designsystem.theme.CashizardTheme
import com.houseofrafa.cashizard.presentation.designsystem.components.CashListRow
import com.houseofrafa.cashizard.presentation.designsystem.components.FormCard
import com.houseofrafa.cashizard.presentation.designsystem.components.IconDisc
import com.houseofrafa.cashizard.presentation.designsystem.components.IconDiscStyle
import com.houseofrafa.cashizard.presentation.designsystem.components.SectionHeader
import com.houseofrafa.cashizard.presentation.designsystem.format.formatEur
import com.houseofrafa.cashizard.presentation.designsystem.tokens.iconFor

/**
 * Wallet selection for the From/To rows. Follows the wallets screen's row style
 * — neutral disc, regular title, balance trailing — with a check on the current
 * choice. For a transfer's destination, the source wallet is excluded because
 * the schema forbids both sides being the same.
 *
 * A transfer can also reach the user's other spaces (personal ⇄ shared), so its
 * pickers list those wallets too, each space under its own heading. Expense
 * and income stay within the active space.
 */
@Composable
fun WalletPickerScreen(
    component: AddTransactionSheetComponent,
    state: AddTransactionUiState,
    target: WalletTarget,
    modifier: Modifier = Modifier,
) {
    val colors = CashizardTheme.colors
    val dimens = CashizardTheme.dimens
    val isTransfer = state.type == TransactionType.TRANSFER

    // Only a transfer involves two wallets, so only there must the opposite side
    // be excluded. For income/expense the other id is a leftover preselection
    // (e.g. income keeps a stale fromWalletId) and must not hide a wallet.
    val excludedId = if (isTransfer) {
        when (target) {
            WalletTarget.From -> state.toWalletId
            WalletTarget.To -> state.fromWalletId
        }
    } else {
        null
    }
    val selectedId = when (target) {
        WalletTarget.From -> state.fromWalletId
        WalletTarget.To -> state.toWalletId
    }

    val sections = buildList {
        add(PickerSection(title = null, wallets = state.wallets.filter { it.id != excludedId }))
        if (isTransfer) {
            state.otherSpaceWallets.forEach { space ->
                add(PickerSection(title = space.spaceName, wallets = space.wallets.filter { it.id != excludedId }))
            }
        }
    }.filter { it.wallets.isNotEmpty() }

    if (sections.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth().padding(dimens.space32),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "No wallets available.",
                style = CashizardTheme.typography.footnote,
                color = colors.textTertiary,
            )
        }
        return
    }

    // Headings only earn their place once there is more than one space to tell apart.
    val showHeadings = sections.size > 1 || sections.first().title != null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = dimens.space32),
    ) {
        sections.forEachIndexed { index, section ->
            if (showHeadings) {
                SectionHeader(
                    title = section.title ?: state.spaceName,
                    modifier = Modifier.padding(top = if (index == 0) dimens.space8 else dimens.space4),
                )
            } else {
                Spacer(Modifier.height(dimens.space20))
            }
            WalletCard(
                wallets = section.wallets,
                selectedId = selectedId,
                onSelect = { walletId -> component.onWalletSelected(target, walletId) },
            )
        }
    }
}

private data class PickerSection(val title: String?, val wallets: List<Wallet>)

@Composable
private fun WalletCard(wallets: List<Wallet>, selectedId: String?, onSelect: (String) -> Unit) {
    val colors = CashizardTheme.colors
    val dimens = CashizardTheme.dimens

    FormCard(
        modifier = Modifier.padding(horizontal = dimens.listPadding),
        cornerRadius = dimens.radiusCardLarge,
        separatorInset = dimens.space16 + dimens.iconDiscWallet + dimens.space12,
        rows = wallets.map { wallet ->
            {
                CashListRow(
                    title = wallet.name,
                    titleStyle = CashizardTheme.typography.bodyLarge,
                    minHeight = dimens.rowHeight,
                    verticalPadding = dimens.space4,
                    leading = {
                        IconDisc(
                            icon = iconFor(wallet.icon),
                            style = IconDiscStyle.Neutral,
                            size = dimens.iconDiscWallet,
                            iconSize = dimens.space16,
                        )
                    },
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = wallet.balance.formatEur(),
                                style = CashizardTheme.typography.amount,
                                color = colors.textPrimary,
                            )
                            if (wallet.id == selectedId) {
                                Icon(
                                    imageVector = Lucide.Check,
                                    contentDescription = "Selected",
                                    tint = colors.accent,
                                    modifier = Modifier
                                        .padding(start = dimens.space8)
                                        .size(18.dp),
                                )
                            }
                        }
                    },
                    onClick = { onSelect(wallet.id) },
                )
            }
        },
    )
}
