package com.houseofrafa.cashizard.domain.model

/**
 * A budget space the current user belongs to. [role] is the current user's role.
 * [members] are everyone in it, the current user included, in join order.
 */
data class Space(
    val id: String,
    val name: String,
    val role: SpaceRole,
    val createdBy: String,
    val members: List<SpaceMember> = emptyList(),
) {
    /** More than one person sees this space's data, so it is attributed per person. */
    val isShared: Boolean get() = members.size > 1

    fun member(userId: String): SpaceMember? = members.firstOrNull { it.userId == userId }
}

/** One person in a space, with the name shown on their avatar. */
data class SpaceMember(
    val userId: String,
    val displayName: String,
) {
    /** The single letter shown in the person's avatar circle. */
    val initial: String get() = displayName.trim().take(1).uppercase().ifEmpty { "?" }
}

/** Aggregated space figures from the `space_totals` view. */
data class SpaceTotals(
    val spaceId: String,
    val totalBalance: Money,
    val savingsInvestmentsBalance: Money,
)
