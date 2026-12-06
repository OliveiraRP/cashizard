package com.houseofrafa.cashizard.domain.session

import com.houseofrafa.cashizard.domain.model.Space
import com.houseofrafa.cashizard.domain.repository.AuthRepository
import com.houseofrafa.cashizard.domain.repository.SpaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The signed-in user's spaces, which one is active, and a change signal for
 * everything derived from it.
 *
 * Every screen is scoped to one space and every balance is computed server-side,
 * so a write anywhere invalidates reads everywhere. Holding these facts in one
 * app-scoped object means screens observe them directly instead of having them
 * threaded down through the component tree — and switching space is just a new
 * [activeSpaceId], which every screen already reloads on.
 */
class SpaceSession(
    private val spaceRepository: SpaceRepository,
    private val authRepository: AuthRepository,
) {
    private val _spaces = MutableStateFlow<List<Space>>(emptyList())

    /** Every space the user belongs to: personal spaces first, then shared ones. */
    val spaces: StateFlow<List<Space>> = _spaces.asStateFlow()

    private val _activeSpace = MutableStateFlow<Space?>(null)
    val activeSpace: StateFlow<Space?> = _activeSpace.asStateFlow()

    private val _activeSpaceId = MutableStateFlow<String?>(null)
    val activeSpaceId: StateFlow<String?> = _activeSpaceId.asStateFlow()

    private val _currentUserId = MutableStateFlow<String?>(null)

    /** Who is signed in, for telling "me" apart from the other members of a space. */
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    private val _dataVersion = MutableStateFlow(0)

    /** Bumped after a write so screens reading computed balances reload. */
    val dataVersion: StateFlow<Int> = _dataVersion.asStateFlow()

    private val loadLock = Mutex()

    /**
     * Resolves the spaces once. Safe to call from every screen that needs one.
     * The user's personal space is active first.
     */
    suspend fun ensureLoaded() {
        loadLock.withLock {
            if (_activeSpace.value != null) return
            val spaces = runCatching { spaceRepository.getSpaces() }
                .getOrDefault(emptyList())
                .sortedWith(compareBy<Space> { it.isShared }.thenBy { it.name })
            _currentUserId.value = runCatching { authRepository.currentUserId() }.getOrNull()
            _spaces.value = spaces
            activate(spaces.firstOrNull())
        }
    }

    /** Makes [spaceId] the active space. Unknown ids are ignored. */
    fun selectSpace(spaceId: String) {
        val space = _spaces.value.firstOrNull { it.id == spaceId } ?: return
        if (space.id != _activeSpaceId.value) activate(space)
    }

    /**
     * Forgets everything about the signed-in user. Called when the signed-in
     * shell goes away, so the next account to sign in never starts on the
     * previous one's space.
     */
    fun clear() {
        _spaces.value = emptyList()
        _currentUserId.value = null
        activate(null)
    }

    fun notifyDataChanged() = _dataVersion.update { version -> version + 1 }

    /** Sheets are only opened once a space exists, so this cannot fail in practice. */
    fun requireSpaceId(): String = requireNotNull(_activeSpaceId.value) {
        "A sheet cannot open before a space is resolved."
    }

    private fun activate(space: Space?) {
        _activeSpace.value = space
        _activeSpaceId.value = space?.id
    }
}
