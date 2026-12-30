package com.royalcards.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RoyalCardsDao {
    @Query("SELECT * FROM player_profile WHERE id = 'local' LIMIT 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 'local' LIMIT 1")
    suspend fun getProfile(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: PlayerProfileEntity)

    @Insert
    suspend fun addMatch(match: MatchHistoryEntity)

    @Query("SELECT * FROM match_history ORDER BY playedAtEpochMillis DESC LIMIT 100")
    fun observeRecentMatches(): Flow<List<MatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlockCosmetic(cosmetic: UnlockedCosmeticEntity)

    @Query("SELECT * FROM unlocked_cosmetics ORDER BY unlockedAtEpochMillis")
    fun observeUnlocks(): Flow<List<UnlockedCosmeticEntity>>
}
