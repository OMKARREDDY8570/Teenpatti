package com.royalcards.domain.ai

import com.royalcards.domain.teenpatti.*
import com.royalcards.game.Card
import com.royalcards.game.Deck
import com.royalcards.game.TeenPattiRules
import java.security.SecureRandom
import kotlin.math.pow

data class TeenPattiBotObservation(
    val ownCards: List<Card>,
    val chips: Int,
    val ownSeen: Boolean,
    val pot: Int,
    val activeOpponents: Int,
    val blindStake: Int,
    val canSideshow: Boolean,
    val publicActionHistory: List<String>
)

/**
 * Monte-Carlo hand estimator + personality policy. The observation intentionally
 * contains no opponent cards, so private information cannot leak into decisions.
 */
object TeenPattiBot {
    private val random = SecureRandom()

    fun decide(
        observation: TeenPattiBotObservation,
        personality: BotPersonality,
        difficulty: Difficulty
    ): TeenPattiAction {
        require(observation.ownCards.size == 3)
        val samples = when (difficulty) {
            Difficulty.EASY -> 100
            Difficulty.NORMAL -> 250
            Difficulty.HARD -> 600
            Difficulty.EXPERT -> 1_200
            Difficulty.MASTER -> 2_000
        }
        val winChance = estimateWinChance(observation.ownCards, observation.activeOpponents, samples)
        val rank = TeenPattiRules.evaluate(observation.ownCards)
        val category = rank.type.strength
        val threshold = when (difficulty) {
            Difficulty.EASY -> 0.30
            Difficulty.NORMAL -> 0.36
            Difficulty.HARD -> 0.42
            Difficulty.EXPERT -> 0.46
            Difficulty.MASTER -> 0.49
        } + (0.5 - personality.risk) * 0.22
        val stake = observation.blindStake * if (observation.ownSeen) 2 else 1
        val affordable = observation.chips >= stake
        if (!affordable) return TeenPattiAction.PACK

        if (!observation.ownSeen) {
            val bluffChance = personality.bluff * when (difficulty) {
                Difficulty.EASY -> 0.20
                Difficulty.NORMAL -> 0.14
                Difficulty.HARD -> 0.10
                Difficulty.EXPERT -> 0.07
                Difficulty.MASTER -> 0.05
            }
            if (random.nextDouble() < bluffChance) return TeenPattiAction.BLIND
            return if (winChance >= threshold || category >= 4) TeenPattiAction.SEE else
                if (random.nextDouble() < personality.risk * 0.35) TeenPattiAction.BLIND else TeenPattiAction.PACK
        }

        if (observation.activeOpponents == 1 && winChance >= threshold) return TeenPattiAction.SHOW
        val potOdds = stake.toDouble() / (observation.pot + stake).coerceAtLeast(1)
        val continueThreshold = (threshold + potOdds * (1.0 - personality.risk) * 0.25).coerceIn(0.15, 0.85)
        if (observation.canSideshow && winChance > 0.58 && random.nextDouble() < 0.18 + personality.patience * 0.12) {
            return TeenPattiAction.SIDESHOW
        }
        if (category >= 5 || winChance >= continueThreshold + 0.12) return TeenPattiAction.CHAAL
        if (winChance >= continueThreshold) {
            return if (random.nextDouble() < personality.risk * 0.28) TeenPattiAction.CHAAL else TeenPattiAction.PACK
        }
        return TeenPattiAction.PACK
    }

    fun estimateWinChance(cards: List<Card>, opponents: Int, samples: Int = 500): Double {
        require(cards.size == 3 && opponents >= 1 && samples > 0)
        val full = Deck.shuffled()
        val excluded = cards.toSet()
        val remaining = full.filterNot { it in excluded }
        if (remaining.size < opponents * 3) return 0.0
        val own = TeenPattiRules.evaluate(cards)
        var wins = 0
        repeat(samples) {
            val shuffled = remaining.toMutableList()
            for (i in shuffled.lastIndex downTo 1) {
                val j = random.nextInt(i + 1)
                val temp = shuffled[i]; shuffled[i] = shuffled[j]; shuffled[j] = temp
            }
            var beatsAll = true
            repeat(opponents) { index ->
                val start = index * 3
                val opponent = TeenPattiRules.evaluate(shuffled.subList(start, start + 3))
                if (own <= opponent) beatsAll = false
            }
            if (beatsAll) wins++
        }
        return wins.toDouble() / samples
    }
}
