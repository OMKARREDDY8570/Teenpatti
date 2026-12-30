package com.royalcards.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: String = "local",
    val displayName: String = "Player",
    val xp: Long = 0,
    val level: Int = 1,
    val virtualChips: Long = 5_000,
    val wins: Int = 0,
    val losses: Int = 0,
    val gamesPlayed: Int = 0
)

@Entity(tableName = "match_history")
data class MatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameMode: String,
    val won: Boolean,
    val pointsDelta: Long,
    val playedAtEpochMillis: Long
)

@Entity(tableName = "unlocked_cosmetics")
data class UnlockedCosmeticEntity(
    @PrimaryKey val cosmeticId: String,
    val unlockedAtEpochMillis: Long
)
