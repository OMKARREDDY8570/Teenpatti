package com.royalcards.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.royalcards.data.database.PlayerProfileEntity
import com.royalcards.data.database.RoyalCardsDatabase
import com.royalcards.data.preferences.GamePreferences
import com.royalcards.data.preferences.GameSettings
import com.royalcards.data.repository.PlayerRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RoyalCardsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PlayerRepository(RoyalCardsDatabase.get(application))
    private val preferences = GamePreferences(application)

    val profile = repository.profile.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val recentMatches = repository.recentMatches.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val unlockedCosmetics = repository.unlockedCosmetics.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val settings = preferences.settings.stateIn(viewModelScope, SharingStarted.Eagerly, GameSettings())

    init { viewModelScope.launch { repository.ensureProfile() } }

    fun renamePlayer(name: String) {
        viewModelScope.launch { repository.rename(name) }
    }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        viewModelScope.launch { preferences.update(transform) }
    }

    fun recordMatch(mode: String, won: Boolean, pointsDelta: Long, xp: Long) {
        viewModelScope.launch { repository.recordMatch(mode, won, pointsDelta, xp) }
    }

    fun unlockCosmetic(id: String) {
        viewModelScope.launch { repository.unlock(id) }
    }
}
