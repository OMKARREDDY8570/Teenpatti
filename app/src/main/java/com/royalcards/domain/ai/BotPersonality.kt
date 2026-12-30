package com.royalcards.domain.ai

enum class BotPersonality(val displayName: String, val risk: Double, val bluff: Double, val patience: Double) {
    PROFESSIONAL("The Professional", 0.42, 0.12, 0.88),
    AGGRESSIVE("The Aggressive", 0.91, 0.55, 0.25),
    CONSERVATIVE("The Conservative", 0.18, 0.04, 0.94),
    BLUFF_MASTER("The Bluff Master", 0.63, 0.86, 0.52),
    MATHEMATICIAN("The Mathematician", 0.35, 0.08, 0.97),
    UNPREDICTABLE("The Unpredictable", 0.57, 0.48, 0.42),
    VETERAN("The Veteran", 0.49, 0.24, 0.82),
    BEGINNER("The Beginner", 0.7, 0.2, 0.3)
}

enum class Difficulty { EASY, NORMAL, HARD, EXPERT, MASTER }
data class BotProfile(val id: String, val name: String, val personality: BotPersonality, val difficulty: Difficulty, val avatarKey: String)
