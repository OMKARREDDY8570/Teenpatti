package com.royalcards.data.repository

import androidx.room.withTransaction
import com.royalcards.data.database.MatchHistoryEntity
import com.royalcards.data.database.PlayerProfileEntity
import com.royalcards.data.database.RoyalCardsDatabase
import com.royalcards.data.database.UnlockedCosmeticEntity
import kotlinx.coroutines.flow.Flow

class PlayerRepository(private val database: RoyalCardsDatabase) {
    private val dao = database.dao()

    val profile: Flow<PlayerProfileEntity?> = dao.observeProfile()
    val recentMatches: Flow<List<MatchHistoryEntity>> = dao.observeRecentMatches()
    val unlockedCosmetics: Flow<List<UnlockedCosmeticEntity>> = dao.observeUnlocks()

    suspend fun ensureProfile() {
        if (dao.getProfile() == null) dao.saveProfile(PlayerProfileEntity())
    }

    suspend fun rename(displayName: String) {
        val current = dao.getProfile() ?: PlayerProfileEntity()
        dao.saveProfile(current.copy(displayName = displayName.trim().take(24).ifBlank { "Player" }))
    }

    /** Profile and history update atomically so a crash cannot award twice. */
    suspend fun recordMatch(gameMode: String, won: Boolean, pointsDelta: Long, xpEarned: Long) {
        database.withTransaction {
            val current = dao.getProfile() ?: PlayerProfileEntity()
            val nextXp = (current.xp + xpEarned.coerceAtLeast(0)).coerceAtLeast(0)
            val nextLevel = (nextXp / 500L + 1L).coerceAtMost(100L).toInt()
            val nextChips = (current.virtualChips + pointsDelta).coerceAtLeast(0)
            dao.saveProfile(current.copy(
                xp = nextXp, level = nextLevel, virtualChips = nextChips,
                wins = current.wins + if (won) 1 else 0,
                losses = current.losses + if (won) 0 else 1,
                gamesPlayed = current.gamesPlayed + 1
            ))
            dao.addMatch(MatchHistoryEntity(
                gameMode = gameMode, won = won, pointsDelta = pointsDelta,
                playedAtEpochMillis = System.currentTimeMillis()
            ))
        }
    }

    suspend fun unlock(cosmeticId: String) {
        dao.unlockCosmetic(UnlockedCosmeticEntity(cosmeticId, System.currentTimeMillis()))
    }
}
