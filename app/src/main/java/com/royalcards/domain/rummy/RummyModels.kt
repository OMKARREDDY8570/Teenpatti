package com.royalcards.domain.rummy

enum class RummySuit { CLUBS, DIAMONDS, HEARTS, SPADES }

data class RummyCard(
    val id: Int,
    val suit: RummySuit,
    /** 1 = Ace, 2..10, 11 = Jack, 12 = Queen, 13 = King. */
    val rank: Int,
    val printedJoker: Boolean = false
) {
    init { require(rank in 1..13) }
    val points: Int get() = if (printedJoker) 0 else if (rank == 1 || rank >= 11) 10 else rank
}

enum class MeldType { PURE_SEQUENCE, IMPURE_SEQUENCE, SET }

data class RummyMeld(val cards: List<RummyCard>, val type: MeldType) {
    init { require(cards.size >= 3) }
}

data class RummyValidation(
    val valid: Boolean,
    val melds: List<RummyMeld>,
    val reason: String,
    val points: Int
)

data class RummyPlayerState(
    val id: String,
    val name: String,
    val hand: List<RummyCard>,
    val isHuman: Boolean = false,
    val folded: Boolean = false
)

data class RummyRoundState(
    val players: List<RummyPlayerState>,
    val closedDeck: List<RummyCard>,
    val discardPile: List<RummyCard>,
    val wildRank: Int,
    val currentPlayerIndex: Int = 0,
    val hasDrawn: Boolean = false,
    val finished: Boolean = false,
    val winnerId: String? = null,
    val message: String = "Draw a card"
)
