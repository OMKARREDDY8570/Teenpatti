package com.royalcards.domain.ai

import com.royalcards.domain.teenpatti.TeenPattiAction
import com.royalcards.game.Card
import com.royalcards.game.Rank
import com.royalcards.game.Suit
import org.junit.Assert.*
import org.junit.Test

class TeenPattiBotTest {
    @Test fun botCatalogueContainsEightDistinctPersonalities() {
        assertEquals(8, BotPersonality.entries.size)
        assertEquals(8, BotPersonality.entries.map { it.displayName }.toSet().size)
    }

    @Test fun monteCarloEstimateIsAProbability() {
        val cards = listOf(
            Card(Suit.HEARTS, Rank.ACE),
            Card(Suit.HEARTS, Rank.KING),
            Card(Suit.HEARTS, Rank.QUEEN)
        )
        val probability = TeenPattiBot.estimateWinChance(cards, opponents = 2, samples = 80)
        assertTrue(probability in 0.0..1.0)
    }

    @Test fun botChoosesOnlyDefinedLegalActionTypes() {
        val cards = listOf(
            Card(Suit.CLUBS, Rank.ACE),
            Card(Suit.HEARTS, Rank.NINE),
            Card(Suit.SPADES, Rank.FOUR)
        )
        val action = TeenPattiBot.decide(
            TeenPattiBotObservation(cards, 500, true, 100, 2, 10, false, emptyList()),
            BotPersonality.PROFESSIONAL,
            Difficulty.NORMAL
        )
        assertTrue(action in TeenPattiAction.entries)
    }
}
