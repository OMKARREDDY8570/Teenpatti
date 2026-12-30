package com.royalcards.domain.rummy

import org.junit.Assert.*
import org.junit.Test

class RummyEngineTest {
    @Test fun drawThenDiscardMovesTurnAndKeepsThirteenCards() {
        val state = RummyDeck.deal(2)
        val draw = RummyEngine.apply(state, RummyAction.Draw(DrawSource.CLOSED))
        assertTrue(draw is RummyActionResult.Accepted)
        val afterDraw = (draw as RummyActionResult.Accepted).state
        assertEquals(14, afterDraw.players[0].hand.size)
        val discardId = afterDraw.players[0].hand.last().id
        val result = RummyEngine.apply(afterDraw, RummyAction.Discard(discardId))
        assertTrue(result is RummyActionResult.Accepted)
        val next = (result as RummyActionResult.Accepted).state
        assertEquals(13, next.players[0].hand.size)
        assertEquals(1, next.currentPlayerIndex)
        assertFalse(next.hasDrawn)
    }

    @Test fun cannotDiscardBeforeDrawing() {
        val state = RummyDeck.deal(2)
        val result = RummyEngine.apply(state, RummyAction.Discard(state.players[0].hand.first().id))
        assertTrue(result is RummyActionResult.Rejected)
        val rejected = result as RummyActionResult.Rejected
        assertEquals(13, rejected.state.players[0].hand.size)
    }

    @Test fun faceCardsAndAceCountTenPoints() {
        val hand = listOf(
            RummyCard(1,RummySuit.CLUBS,1),
            RummyCard(2,RummySuit.HEARTS,11),
            RummyCard(3,RummySuit.SPADES,12),
            RummyCard(4,RummySuit.DIAMONDS,13),
            RummyCard(5,RummySuit.CLUBS,8)
        )
        assertEquals(48, RummyRules.deadwoodPoints(hand, 7))
    }

    @Test fun middleDropIsFortyPoints() {
        val hand = RummyDeck.deal(2).players[0].hand
        assertEquals(40, RummyScoring.dropScore(hand, 13, true))
    }
}
