package com.houseofrafa.cashizard.presentation.designsystem.tokens

import androidx.compose.ui.graphics.Color

/**
 * Colors for the initial-letter avatars of space members.
 *
 * The signed-in user is always the theme accent (the same blue the space pill
 * always used), so "you" reads the same everywhere. Everyone else in a space
 * takes the next color here, in join order, so two people in one space never
 * share a color. Picked from [CategoryColors.shared] for hues that stay
 * legible with white text and sit far from the accent blue.
 */
object AvatarColors {

    private val othersHex: List<String> = listOf(
        "#FF9F0A", // orange
        "#BF5AF2", // purple
        "#00A88E", // teal
        "#FF2D92", // magenta
        "#C96F4A", // clay
    )

    private val others: List<Color> = othersHex.map(CategoryColors::parse)

    /** The color of the [index]-th member who is not the signed-in user. */
    fun forOther(index: Int): Color = others[index.mod(others.size)]
}
