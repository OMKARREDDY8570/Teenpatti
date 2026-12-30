package com.royalcards.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PlayerProfileEntity::class, MatchHistoryEntity::class, UnlockedCosmeticEntity::class],
    version = 1,
    exportSchema = true
)
abstract class RoyalCardsDatabase : RoomDatabase() {
    abstract fun dao(): RoyalCardsDao

    companion object {
        @Volatile private var INSTANCE: RoyalCardsDatabase? = null

        fun get(context: Context): RoyalCardsDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoyalCardsDatabase::class.java,
                    "royal_cards.db"
                ).build().also { INSTANCE = it }
            }
    }
}
