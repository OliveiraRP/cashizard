package com.houseofrafa.cashizard.presentation.common

import com.houseofrafa.cashizard.domain.model.Space

/** One side of the space switch: a space and the avatars that stand for it. */
data class SpaceOption(
    val spaceId: String,
    val name: String,
    /** The signed-in user first. A personal space has just them. */
    val members: List<MemberBadge>,
)

/** What the header's space switch shows: every space, and which is active. */
data class SpaceSwitcherUi(
    val options: List<SpaceOption>,
    val selectedIndex: Int,
) {
    val selected: SpaceOption? get() = options.getOrNull(selectedIndex)

    companion object {
        /** Null until the spaces are loaded, so the header shows nothing rather than a guess. */
        fun of(spaces: List<Space>, activeSpaceId: String?, currentUserId: String?): SpaceSwitcherUi? {
            if (spaces.isEmpty()) return null
            val options = spaces.map { space ->
                SpaceOption(
                    spaceId = space.id,
                    name = space.name,
                    members = space.memberBadges(currentUserId),
                )
            }
            val selected = options.indexOfFirst { it.spaceId == activeSpaceId }.coerceAtLeast(0)
            return SpaceSwitcherUi(options, selected)
        }
    }
}
