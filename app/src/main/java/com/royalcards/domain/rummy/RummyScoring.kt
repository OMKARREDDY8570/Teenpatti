package com.royalcards.domain.rummy

data class RummyPlayerScore(
    val playerId: String,
    val points: Int,
    val winner: Boolean,
    val reason: String
)

object RummyScoring {
    /** Scores the round after a valid declaration. The declarer receives zero. */
    fun settle(players: List<RummyPlayerState>, winnerId: String, wildRank: Int): List<RummyPlayerScore> {
        require(players.any { it.id == winnerId }) { "Winner must belong to this round." }
        return players.map { player ->
            if (player.id == winnerId) RummyPlayerScore(player.id, 0, true, "Valid declaration")
            else {
                val validation = RummyRules.validateDeclaration(player.hand, wildRank)
                val points = if (validation.valid) 0 else {
                    val hasPureSequence = hasPureSequence(player.hand, wildRank)
                    if (!hasPureSequence) 80 else RummyRules.deadwoodPoints(player.hand, wildRank).coerceAtMost(80)
                }
                RummyPlayerScore(player.id, points, false,
                    if (points == 80 && !hasPureSequence(player.hand)) "No pure sequence" else "Deadwood")
            }
        }
    }

    fun dropScore(hand: List<RummyCard>, wildRank: Int, middleDrop: Boolean): Int =
        RummyRules.calculateDropPoints(hand, wildRank, middleDrop)

    private fun hasPureSequence(hand: List<RummyCard>, wildRank: Int): Boolean {
        // A natural run of 3+ cards is a pure sequence regardless of other groups.
        val groups = hand.filterNot { RummyRules.isWild(it, wildRank) }.groupBy { it.suit }
        return groups.values.any { cards ->
            val ranks = cards.map { it.rank }.distinct()
            fun run(values: List<Int>) = values.sorted().windowed(3).any { it[1] == it[0] + 1 && it[2] == it[1] + 1 }
            run(ranks) || run(ranks.map { if (it == 1) 14 else it })
        }
    }
}
