package com.royalcards.domain.rummy

import org.junit.Assert.*
import org.junit.Test

class RummyRulesTest {
    private fun card(id: Int, suit: RummySuit, rank: Int, joker: Boolean = false) =
        RummyCard(id, suit, rank, joker)

    @Test fun pureSequenceRecognized() {
        val hand = listOf(card(1,RummySuit.HEARTS,4),card(2,RummySuit.HEARTS,5),card(3,RummySuit.HEARTS,6))
        assertTrue(RummyRules.validateDeclaration(hand + filler(10, 8), 13).melds.isEmpty().not())
    }

    @Test fun deckDealsThirteenUniqueCardsToEveryPlayer() {
        val state = RummyDeck.deal(4)
        assertEquals(4, state.players.size)
        assertTrue(state.players.all { it.hand.size == 13 })
        val all = state.players.flatMap { it.hand } + state.closedDeck + state.discardPile
        assertEquals(all.size, all.map { it.id }.toSet().size)
    }

    @Test fun duplicatePhysicalCardRejected() {
        val c = card(1,RummySuit.HEARTS,7)
        assertFalse(RummyRules.validateDeclaration(List(13) { c }, 3).valid)
    }

    @Test fun jokerCannotCreatePureSequence() {
        val cards = listOf(card(1,RummySuit.CLUBS,4),card(2,RummySuit.CLUBS,5),card(3,RummySuit.CLUBS,9,true))
        assertFalse(RummyRules.validateDeclaration(cards, 13).valid)
    }

    private fun filler(start: Int, count: Int): List<RummyCard> {
        val suits = RummySuit.entries
        return (0 until count).map { i -> card(start+i, suits[i%4], (i%13)+1) }
    }
}
