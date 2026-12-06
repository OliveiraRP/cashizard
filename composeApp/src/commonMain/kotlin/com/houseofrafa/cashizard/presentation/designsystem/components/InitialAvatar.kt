package com.houseofrafa.cashizard.presentation.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.houseofrafa.cashizard.presentation.designsystem.theme.CashizardTheme

/**
 * A person's initial in a solid colored circle.
 *
 * [ringColor] draws a thin outline in the color of whatever sits behind the
 * avatar, which is what lets one avatar overlap another (or a disc) and still
 * read as a separate circle — the iOS "stacked avatars" look.
 */
@Composable
fun InitialAvatar(
    initial: String,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    textStyle: TextStyle = CashizardTheme.typography.caption2,
    ringColor: Color? = null,
    ringWidth: Dp = 1.5.dp,
    contentDescription: String? = null,
) {
    val ring = if (ringColor != null) Modifier.border(ringWidth, ringColor, CircleShape) else Modifier
    Box(
        modifier = modifier
            .size(size)
            .background(color, CircleShape)
            .then(ring)
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            style = textStyle,
            color = CashizardTheme.colors.onAccent,
            maxLines = 1,
        )
    }
}
