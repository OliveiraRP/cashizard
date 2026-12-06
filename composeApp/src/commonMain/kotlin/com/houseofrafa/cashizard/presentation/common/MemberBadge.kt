package com.houseofrafa.cashizard.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.houseofrafa.cashizard.domain.model.Space
import com.houseofrafa.cashizard.presentation.designsystem.theme.CashizardTheme
import com.houseofrafa.cashizard.presentation.designsystem.tokens.AvatarColors

/**
 * How one space member is drawn: their initial, and which avatar color is
 * theirs. [otherIndex] is null for the signed-in user, who is always the
 * accent; everyone else gets the palette slot of their position.
 */
data class MemberBadge(
    val userId: String,
    val displayName: String,
    val initial: String,
    val otherIndex: Int?,
) {
    val isMe: Boolean get() = otherIndex == null
}

@Composable
fun MemberBadge.color(): Color =
    otherIndex?.let(AvatarColors::forOther) ?: CashizardTheme.colors.accent

/**
 * The space's members as badges: the signed-in user first, then everyone else
 * in the order they joined — which is also the order their colors are dealt.
 */
fun Space.memberBadges(currentUserId: String?): List<MemberBadge> {
    val me = members.filter { it.userId == currentUserId }
    val others = members.filter { it.userId != currentUserId }
    return me.map { MemberBadge(it.userId, it.displayName, it.initial, otherIndex = null) } +
        others.mapIndexed { index, member ->
            MemberBadge(member.userId, member.displayName, member.initial, otherIndex = index)
        }
}
