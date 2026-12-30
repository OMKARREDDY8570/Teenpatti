package com.royalcards.domain.rummy

import org.junit.Assert.*
import org.junit.Test

class RummyRulesTest {
    private fun c(id: Int, suit: RummySuit, rank: Int, joker: Boolean = false) =
        RummyCard(id, suit, rank, joker)

    @Test fun validDeclarationRequiresTwoSequencesAndPureSequence() {
        val hand = listOf(
            c(1,RummySuit.HEARTS,4), c(2,RummySuit.HEARTS,5), c(3,RummySuit.HEARTS,6),
            c(4,RummySuit.CLUBS,7), c(5,RummySuit.CLUBS,8), c(6,RummySuit.SPADES,2,true),
            c(7,RummySuit.CLUBS,3), c(8,RummySuit.DIAMONDS,3), c(9,RummySuit.SPADES,3),
            c(10,RummySuit.CLUBS,10), c(11,RummySuit.DIAMONDS,10),
            c(12,RummySuit.HEARTS,10), c(13,RummySuit.SPADES,10)
        )
        val result = RummyRules.validateDeclaration(hand, 13)
        assertTrue(result.reason, result.valid)
        assertTrue(result.melds.count { it.type != MeldType.SET } >= 2)
        assertTrue(result.melds.any { it.type == MeldType.PURE_SEQUENCE })
    }

    @Test fun aceLowPureSequenceRecognized() {
        val hand = listOf(
            c(1,RummySuit.HEARTS,1), c(2,RummySuit.HEARTS,2), c(3,RummySuit.HEARTS,3),
            c(4,RummySuit.CLUBS,4), c(5,RummySuit.CLUBS,5), c(6,RummySuit.CLUBS,6),
            c(7,RummySuit.SPADES,7), c(8,RummySuit.SPADES,8), c(9,RummySuit.SPADES,9),
            c(10,RummySuit.HEARTS,10), c(11,RummySuit.CLUBS,10),
            c(12,RummySuit.DIAMONDS,10), c(13,RummySuit.SPADES,10)
        )
        val result = RummyRules.validateDeclaration(hand, 13)
        assertTrue(result.reason, result.valid)
        assertTrue(result.melds.any { it.type == MeldType.PURE_SEQUENCE &&
            it.cards.map { card -> card.rank }.toSet() == setOf(1, 2, 3) })
    }

    @Test fun deckDealsThirteenUniqueCardsToEveryPlayer() {
        val state = RummyDeck.deal(4)
        assertEquals(4, state.players.size)
        assertTrue(state.players.all { it.hand.size == 13 })
        val all = state.players.flatMap { it.hand } + state.closedDeck + state.discardPile
        assertEquals(all.size, all.map { it.id }.toSet().size)
    }

    @Test fun duplicatePhysicalCardRejected() {
        val c = c(1,RummySuit.HEARTS,7)
        assertFalse(RummyRules.validateDeclaration(List(13) { c }, 3).valid)
    }

    @Test fun printedJokerHasZeroDeadwoodPoints() {
        val hand = listOf(c(1,RummySuit.CLUBS,9,true), c(2,RummySuit.HEARTS,1), c(3,RummySuit.SPADES,13))
        assertEquals(20, RummyRules.deadwoodPoints(hand, 9))
    }

    @Test fun kingAceTwoDoesNotWrapIntoSequence() {
        val hand = listOf(c(1,RummySuit.HEARTS,13),c(2,RummySuit.HEARTS,1),c(3,RummySuit.HEARTS,2))
        assertFalse(RummyRules.validateDeclaration(hand, 9).valid)
    }
}
