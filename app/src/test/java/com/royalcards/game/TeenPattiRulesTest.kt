package com.royalcards.game

import org.junit.Assert.*
import org.junit.Test

class TeenPattiRulesTest {
    private fun c(s: Suit, r: Rank) = Card(s, r)

    @Test fun trailBeatsPureSequence() {
        val trail = listOf(c(Suit.CLUBS,Rank.ACE),c(Suit.HEARTS,Rank.ACE),c(Suit.SPADES,Rank.ACE))
        val pure = listOf(c(Suit.HEARTS,Rank.TWO),c(Suit.HEARTS,Rank.THREE),c(Suit.HEARTS,Rank.FOUR))
        assertTrue(TeenPattiRules.evaluate(trail) > TeenPattiRules.evaluate(pure))
    }

    @Test fun aceTwoThreeRanksAboveKingQueenJack() {
        val a23 = listOf(c(Suit.CLUBS,Rank.ACE),c(Suit.HEARTS,Rank.TWO),c(Suit.SPADES,Rank.THREE))
        val kqj = listOf(c(Suit.CLUBS,Rank.KING),c(Suit.HEARTS,Rank.QUEEN),c(Suit.SPADES,Rank.JACK))
        assertTrue(TeenPattiRules.evaluate(a23) > TeenPattiRules.evaluate(kqj))
    }

    @Test fun pairBeatsHighCard() {
        val pair = listOf(c(Suit.CLUBS,Rank.KING),c(Suit.HEARTS,Rank.KING),c(Suit.SPADES,Rank.TWO))
        val high = listOf(c(Suit.CLUBS,Rank.ACE),c(Suit.HEARTS,Rank.NINE),c(Suit.SPADES,Rank.FOUR))
        assertTrue(TeenPattiRules.evaluate(pair) > TeenPattiRules.evaluate(high))
    }

    @Test fun deckHas52UniqueCards() { assertEquals(52, Deck.shuffled().toSet().size) }
}
