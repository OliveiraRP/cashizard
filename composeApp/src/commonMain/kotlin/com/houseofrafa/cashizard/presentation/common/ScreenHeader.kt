package com.houseofrafa.cashizard.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.houseofrafa.cashizard.presentation.designsystem.theme.CashizardTheme

/**
 * The large screen title shared by the tabs, with the space switch on the right
 * and an optional extra control before it.
 */
@Composable
fun ScreenHeader(
    title: String,
    spaceSwitcher: SpaceSwitcherUi?,
    onSpaceSelect: (spaceId: String) -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = CashizardTheme.colors
    val dimens = CashizardTheme.dimens

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = dimens.screenPadding, end = dimens.screenPadding, bottom = dimens.space4),
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = title,
            style = CashizardTheme.typography.largeTitle,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.space8),
            modifier = Modifier.padding(bottom = 5.dp),
        ) {
            if (trailing != null) trailing()
            if (spaceSwitcher != null) SpaceSwitch(spaceSwitcher, onSpaceSelect)
        }
    }
}
