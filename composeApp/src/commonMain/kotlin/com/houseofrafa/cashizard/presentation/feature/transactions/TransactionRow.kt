package com.houseofrafa.cashizard.presentation.feature.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.houseofrafa.cashizard.domain.model.TransactionSource
import com.houseofrafa.cashizard.domain.model.TransactionType
import com.houseofrafa.cashizard.domain.usecase.TransactionDetails
import com.houseofrafa.cashizard.presentation.common.MemberBadge
import com.houseofrafa.cashizard.presentation.common.color
import com.houseofrafa.cashizard.presentation.designsystem.components.CashListRow
import com.houseofrafa.cashizard.presentation.designsystem.components.IconDisc
import com.houseofrafa.cashizard.presentation.designsystem.components.IconDiscStyle
import com.houseofrafa.cashizard.presentation.designsystem.components.InitialAvatar
import com.houseofrafa.cashizard.presentation.designsystem.format.formatEur
import com.houseofrafa.cashizard.presentation.designsystem.theme.CashizardTheme
import com.houseofrafa.cashizard.presentation.designsystem.tokens.CategoryColors
import com.houseofrafa.cashizard.presentation.designsystem.tokens.iconFor

/**
 * One transaction in a day card: category disc (with the bank dot and, in a
 * shared space, who added it), title, subtitle and the signed amount.
 * [title] and [subtitle] default to the feed's wording; the uncategorized
 * inbox overrides them, since "Uncategorized" on every row says nothing.
 */
@Composable
internal fun TransactionRow(
    details: TransactionDetails,
    members: Map<String, MemberBadge>,
    onClick: () -> Unit,
    title: String = details.rowTitle(members),
    subtitle: String? = details.rowSubtitle(),
) {
    val colors = CashizardTheme.colors
    val dimens = CashizardTheme.dimens
    val transaction = details.transaction
    val isTransfer = transaction.type == TransactionType.TRANSFER
    val isBank = transaction.source == TransactionSource.BANK
    // Bank imports weren't added by anyone, so they carry the bank dot instead.
    val creator = if (isBank) null else members[transaction.createdBy]

    val amountColor = when (transaction.type) {
        TransactionType.EXPENSE -> colors.negative
        TransactionType.INCOME -> colors.positive
        TransactionType.TRANSFER -> colors.textSecondary
    }
    val amountText = when (transaction.type) {
        TransactionType.EXPENSE -> "−${transaction.amount.formatEur()}"
        TransactionType.INCOME -> transaction.amount.formatEur(withSign = true)
        TransactionType.TRANSFER -> transaction.amount.formatEur()
    }

    CashListRow(
        title = title,
        subtitle = subtitle,
        minHeight = 0.dp,
        verticalPadding = 10.dp,
        onClick = onClick,
        leading = {
            if (isTransfer) {
                IconDiscWithBadge(
                    icon = iconFor("arrow-right-left"),
                    color = colors.surfaceRaised,
                    style = IconDiscStyle.Solid,
                    size = dimens.iconDisc,
                    iconSize = 18.dp,
                    showBadge = isBank,
                    creator = creator,
                )
            } else {
                IconDiscWithBadge(
                    icon = iconFor(details.category?.icon),
                    color = CategoryColors.parse(details.group?.color),
                    style = IconDiscStyle.Solid,
                    size = dimens.iconDisc,
                    iconSize = 18.dp,
                    showBadge = isBank,
                    creator = creator,
                )
            }
        },
        trailing = {
            Text(text = amountText, style = CashizardTheme.typography.amount, color = amountColor)
        },
    )
}

/**
 * An [IconDisc] with a small red dot at its top-right corner for transactions
 * the bank sync created automatically — a quiet "this wasn't typed by hand"
 * marker, regardless of whether it's since been categorized — and, in a
 * shared space, the initial of whoever added a manual one.
 */
@Composable
private fun IconDiscWithBadge(
    icon: ImageVector,
    color: Color,
    style: IconDiscStyle,
    size: Dp,
    iconSize: Dp,
    showBadge: Boolean,
    creator: MemberBadge?,
) {
    Box {
        IconDisc(icon = icon, color = color, style = style, size = size, iconSize = iconSize)
        // Who added it, in a shared space: their initial tucked into the
        // disc's lower corner, ringed in the card color to lift it off.
        if (creator != null) {
            InitialAvatar(
                initial = creator.initial,
                color = creator.color(),
                size = 16.dp,
                textStyle = CashizardTheme.typography.tabLabel,
                ringColor = CashizardTheme.colors.surface,
                contentDescription = "Added by ${creator.displayName}",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 3.dp, y = 3.dp),
            )
        }
        if (showBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .size(10.dp)
                    .background(CashizardTheme.colors.background, CircleShape)
                    .padding(1.5.dp)
                    .background(CashizardTheme.colors.negative, CircleShape),
            )
        }
    }
}

/**
 * Transfers read as "source → destination"; everything else is its category.
 *
 * A transfer from another space may have a side this user cannot see (the
 * other member's personal wallet). It is named after the person who made it
 * rather than left blank.
 */
internal fun TransactionDetails.rowTitle(members: Map<String, MemberBadge>): String {
    if (transaction.type != TransactionType.TRANSFER) return category?.name ?: "Uncategorized"
    val hidden = members[transaction.createdBy]?.let { "${it.displayName}'s wallet" } ?: "Another space"
    return "${fromWallet?.name ?: hidden} → ${toWallet?.name ?: hidden}"
}

/** The user's own note if they wrote one; otherwise the bank's description, for auto-imported rows. */
internal fun TransactionDetails.rowSubtitle(): String? =
    transaction.note?.takeIf { it.isNotBlank() } ?: transaction.description?.takeIf { it.isNotBlank() }
