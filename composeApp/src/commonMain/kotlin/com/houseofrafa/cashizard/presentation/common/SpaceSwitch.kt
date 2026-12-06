package com.houseofrafa.cashizard.presentation.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.houseofrafa.cashizard.presentation.designsystem.components.InitialAvatar
import com.houseofrafa.cashizard.presentation.designsystem.theme.CashizardTheme

private val TrackPadding = 2.dp
private val SegmentHeight = 28.dp

/**
 * Space between a segment's edge and its outermost avatar. Each segment is
 * sized to its own avatars plus this on both sides, so a single initial sits
 * exactly as close to its edge as the overlapping pair does to theirs.
 */
private val SegmentInset = 5.dp
private val AvatarSize = 22.dp

/** How far the second avatar of a shared space tucks under the first. */
private val AvatarOverlap = 8.dp

/**
 * The header's space switch: a capsule with one segment per space and a thumb
 * that slides to the active one, like an iOS switch.
 *
 * A personal space is the signed-in user's own initial; a shared space is two
 * overlapping initials — the user first, the other member behind. The inactive
 * side is dimmed, so the switch reads as on/off at a glance. Tapping a segment
 * selects it; with two spaces that is exactly a toggle.
 */
@Composable
fun SpaceSwitch(
    state: SpaceSwitcherUi,
    onSelect: (spaceId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CashizardTheme.colors
    val dimens = CashizardTheme.dimens
    val count = state.options.size
    val widths = state.options.map { it.segmentWidth() }

    // Segments differ in width, so the thumb animates its size along with
    // its position as it slides from one to the other.
    val thumbSpec = spring<Dp>(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)
    val thumbOffset by animateDpAsState(
        targetValue = widths.take(state.selectedIndex).fold(0.dp) { acc, width -> acc + width },
        animationSpec = thumbSpec,
        label = "spaceSwitchThumb",
    )
    val thumbWidth by animateDpAsState(
        targetValue = widths.getOrElse(state.selectedIndex) { 0.dp },
        animationSpec = thumbSpec,
        label = "spaceSwitchThumbWidth",
    )

    Box(
        modifier = modifier
            .background(colors.surfaceChip, RoundedCornerShape(dimens.radiusPill))
            .padding(TrackPadding),
    ) {
        // The thumb sits under the segments, so the avatars draw on top of it.
        Box(
            Modifier
                .offset(x = thumbOffset)
                .width(thumbWidth)
                .height(SegmentHeight)
                .background(colors.surfaceRaised, RoundedCornerShape(dimens.radiusPill)),
        )
        Row {
            state.options.forEachIndexed { index, option ->
                SpaceSegment(
                    option = option,
                    selected = index == state.selectedIndex,
                    // A single space has nothing to switch to.
                    onClick = if (count > 1) ({ onSelect(option.spaceId) }) else null,
                )
            }
        }
    }
}

@Composable
private fun SpaceSegment(option: SpaceOption, selected: Boolean, onClick: (() -> Unit)?) {
    val colors = CashizardTheme.colors

    val contentAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0.4f,
        label = "spaceSegmentAlpha",
    )
    // The ring around an overlapping avatar must match what is behind it,
    // which changes as the thumb slides in or out.
    val ringColor by animateColorAsState(
        targetValue = if (selected) colors.surfaceRaised else colors.surfaceChip,
        label = "spaceSegmentRing",
    )

    val clickable = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.Tab,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .size(width = option.segmentWidth(), height = SegmentHeight)
            .then(clickable)
            .semantics(mergeDescendants = true) {
                contentDescription = option.name
                this.selected = selected
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.alpha(contentAlpha)) {
            SegmentAvatars(option = option, ringColor = ringColor)
        }
    }
}

/** How wide a segment's avatars are: one circle, or two overlapping ones. */
private fun SpaceOption.avatarsWidth(): Dp =
    if (members.size >= 2) AvatarSize * 2 - AvatarOverlap else AvatarSize

private fun SpaceOption.segmentWidth(): Dp = avatarsWidth() + SegmentInset * 2

/** One avatar for a personal space; the first two, overlapping, for a shared one. */
@Composable
private fun SegmentAvatars(option: SpaceOption, ringColor: Color) {
    val shown = option.members.take(2)

    if (shown.size < 2) {
        val only = shown.firstOrNull()
        InitialAvatar(
            initial = only?.initial ?: option.name.take(1).uppercase(),
            color = only?.color() ?: CashizardTheme.colors.accent,
            size = AvatarSize,
        )
        return
    }

    Box(Modifier.width(AvatarSize * 2 - AvatarOverlap)) {
        // Drawn back to front: the other member sits behind, the user in front.
        InitialAvatar(
            initial = shown[1].initial,
            color = shown[1].color(),
            size = AvatarSize,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
        InitialAvatar(
            initial = shown[0].initial,
            color = shown[0].color(),
            size = AvatarSize,
            ringColor = ringColor,
            modifier = Modifier.align(Alignment.CenterStart),
        )
    }
}
