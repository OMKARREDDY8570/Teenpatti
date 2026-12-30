package com.royalcards.domain.rummy

/**
 * Indian 13-card Rummy validation. A valid declaration must partition all 13
 * cards into valid melds, contain at least two sequences and at least one pure
 * sequence. Wild cards are never allowed to make a pure sequence.
 */
object RummyRules {
    fun isWild(card: RummyCard, wildRank: Int): Boolean =
        card.printedJoker || (!card.printedJoker && card.rank == wildRank)

    fun validateDeclaration(hand: List<RummyCard>, wildRank: Int): RummyValidation {
        require(wildRank in 1..13)
        if (hand.size != 13) return invalid("A declaration must contain exactly 13 cards.")
        if (hand.map { it.id }.toSet().size != hand.size) return invalid("Duplicate physical cards detected.")

        val allMask = (1 shl hand.size) - 1
        val candidates = mutableListOf<Candidate>()
        for (mask in 1..allMask) {
            val count = Integer.bitCount(mask)
            if (count < 3 || count > 13) continue
            val cards = hand.indices.filter { mask and (1 shl it) != 0 }.map(hand::get)
            classify(cards, wildRank)?.let { candidates += Candidate(mask, RummyMeld(cards, it)) }
        }
        val byCard = Array(hand.size) { i -> candidates.filter { it.mask and (1 shl i) != 0 } }
        val memo = HashMap<Long, List<RummyMeld>?>()

        fun search(remaining: Int, sequences: Int, pure: Int): List<RummyMeld>? {
            if (remaining == 0) return if (sequences >= 2 && pure >= 1) emptyList() else null
            val key = remaining.toLong() or (sequences.coerceAtMost(2).toLong() shl 13) or
                (pure.coerceAtMost(1).toLong() shl 15)
            if (memo.containsKey(key)) return memo[key]
            val first = Integer.numberOfTrailingZeros(remaining)
            for (candidate in byCard[first]) {
                if (candidate.mask and remaining != candidate.mask) continue
                val type = candidate.meld.type
                val nextSeq = sequences + if (type == MeldType.SET) 0 else 1
                val nextPure = pure + if (type == MeldType.PURE_SEQUENCE) 1 else 0
                val tail = search(remaining xor candidate.mask, nextSeq, nextPure)
                if (tail != null) {
                    val result = listOf(candidate.meld) + tail
                    memo[key] = result
                    return result
                }
            }
            memo[key] = null
            return null
        }

        val result = search(allMask, 0, 0)
        return if (result == null) {
            invalid("Invalid declaration: arrange all 13 cards into at least two sequences, including one pure sequence.")
        } else {
            RummyValidation(true, result, "Valid declaration", 0)
        }
    }

    fun deadwoodPoints(hand: List<RummyCard>, wildRank: Int): Int =
        hand.filterNot { isWild(it, wildRank) }.sumOf { it.points }

    fun calculateDropPoints(hand: List<RummyCard>, wildRank: Int, middleDrop: Boolean): Int =
        if (middleDrop) 40 else minOf(80, deadwoodPoints(hand, wildRank))

    private data class Candidate(val mask: Int, val meld: RummyMeld)

    private fun classify(cards: List<RummyCard>, wildRank: Int): MeldType? {
        val wild = cards.count { isWild(it, wildRank) }
        val natural = cards.filterNot { isWild(it, wildRank) }
        if (natural.size + wild != cards.size) return null

        if (wild == 0 && isPureSequence(natural)) return MeldType.PURE_SEQUENCE
        if (isSequence(natural, wild, cards.size)) return MeldType.IMPURE_SEQUENCE
        if (isSet(natural, wild, cards.size)) return MeldType.SET
        return null
    }

    private fun isPureSequence(cards: List<RummyCard>): Boolean {
        if (cards.size < 3 || cards.map { it.suit }.distinct().size != 1) return false
        val ranks = cards.map { it.rank }.sorted()
        if (ranks.distinct().size != ranks.size) return false
        if (ranks.zipWithNext().all { (a, b) -> b == a + 1 }) return true
        val aceHigh = ranks.map { if (it == 1) 14 else it }.sorted()
        return aceHigh.zipWithNext().all { (a, b) -> b == a + 1 }
    }

    private fun isSequence(natural: List<RummyCard>, wild: Int, total: Int): Boolean {
        if (total < 3 || natural.map { it.suit }.distinct().size > 1) return false
        val rawRanks = natural.map { it.rank }
        if (rawRanks.distinct().size != rawRanks.size) return false
        if (natural.isEmpty()) return wild == total
        val suit = natural.first().suit
        if (natural.any { it.suit != suit }) return false
        // Check both low-ace (A-2-3) and high-ace (Q-K-A) interpretations.
        val rankVariants = listOf(rawRanks, rawRanks.map { if (it == 1) 14 else it })
        for (ranks in rankVariants) {
            val sorted = ranks.sorted()
            for (start in 1..(14 - total + 1)) {
                val run = (start until start + total).toSet()
                if (sorted.all { it in run } && run.size - sorted.size == wild) return true
            }
        }
        return false
    }

    private fun isSet(natural: List<RummyCard>, wild: Int, total: Int): Boolean {
        if (total !in 3..4 || natural.isEmpty()) return false
        if (natural.map { it.rank }.distinct().size != 1) return false
        if (natural.map { it.suit }.distinct().size != natural.size) return false
        return natural.size + wild == total
    }

    private fun invalid(reason: String) = RummyValidation(false, emptyList(), reason, 0)
}
