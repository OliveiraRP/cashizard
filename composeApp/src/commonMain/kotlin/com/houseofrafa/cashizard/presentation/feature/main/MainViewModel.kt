package com.houseofrafa.cashizard.presentation.feature.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.houseofrafa.cashizard.domain.model.Space
import com.houseofrafa.cashizard.domain.session.SpaceSession
import com.houseofrafa.cashizard.presentation.common.SpaceSwitcherUi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The signed-in shell's own state. Navigation lives in [MainComponent]; this
 * owns the active space, the header's space switch and the post-write reload
 * signal.
 */
class MainViewModel(
    private val spaceSession: SpaceSession,
) : ViewModel() {

    val activeSpace: StateFlow<Space?> = spaceSession.activeSpace

    val spaceSwitcher: StateFlow<SpaceSwitcherUi?> = combine(
        spaceSession.spaces,
        spaceSession.activeSpaceId,
        spaceSession.currentUserId,
    ) { spaces, activeId, userId -> SpaceSwitcherUi.of(spaces, activeId, userId) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        viewModelScope.launch { spaceSession.ensureLoaded() }
    }

    /** Every tab observes the active space id, so this alone reloads them all. */
    fun onSpaceSelect(spaceId: String) = spaceSession.selectSpace(spaceId)

    /** A sheet attaches to a space, so it stays closed until one is resolved. */
    fun hasActiveSpace(): Boolean = spaceSession.activeSpaceId.value != null

    /** Called when a sheet saves, so every screen reading balances reloads. */
    fun onDataChanged() = spaceSession.notifyDataChanged()

    /**
     * The shell only goes away on sign-out, and the session is app-scoped, so
     * this is where it forgets the user — otherwise the next account to sign
     * in would start out on this one's space.
     */
    override fun onCleared() {
        spaceSession.clear()
    }
}
