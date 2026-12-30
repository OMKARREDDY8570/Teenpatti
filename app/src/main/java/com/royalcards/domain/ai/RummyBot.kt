package com.royalcards.domain.ai

import com.royalcards.domain.rummy.*

/**
 * Heuristic rummy planner. It scores card retention by natural sequence/set
 * proximity and protects jokers; it never receives opponents' private hands.
 */
object RummyBot {
    fun chooseDiscard(hand: List<RummyCard>, wildRank: Int): RummyCard {
        require(hand.size >= 2)
        return hand.minBy { card ->
            if (RummyRules.isWild(card, wildRank)) 10_000
            else {
                val sameSuitNear = hand.count { it.id != card.id && it.suit == card.suit &&
                    kotlin.math.abs(it.rank - card.rank) <= 2 }
                val sameRank = hand.count { it.id != card.id && it.rank == card.rank }
                val aceBridge = if (card.rank == 1) hand.count { it.suit == card.suit && it.rank in 2..3 } else 0
                val raw = card.points * 10 - sameSuitNear * 17 - sameRank * 19 - aceBridge * 10
                raw
            }
        }
    }

    fun chooseDrawSource(hand: List<RummyCard>, topDiscard: RummyCard?, wildRank: Int): DrawSource {
        if (topDiscard == null) return DrawSource.CLOSED
        val baseline = hand.sumOf { connectionScore(it, hand, wildRank) }
        val withDiscard = hand + topDiscard
        val gain = withDiscard.sumOf { connectionScore(it, withDiscard, wildRank) } - baseline
        return if (gain > 0) DrawSource.DISCARD else DrawSource.CLOSED
    }

    private fun connectionScore(card: RummyCard, hand: List<RummyCard>, wildRank: Int): Int {
        if (RummyRules.isWild(card, wildRank)) return 100
        val neighbors = hand.count { it.id != card.id && it.suit == card.suit && kotlin.math.abs(it.rank-card.rank) <= 2 }
        val matches = hand.count { it.id != card.id && it.rank == card.rank }
        return neighbors * 3 + matches * 2
    }
}
