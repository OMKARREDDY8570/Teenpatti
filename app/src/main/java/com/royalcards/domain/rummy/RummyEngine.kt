package com.royalcards.domain.rummy

import java.security.SecureRandom

enum class DrawSource { CLOSED, DISCARD }
sealed interface RummyAction {
    data class Draw(val source: DrawSource) : RummyAction
    data class Discard(val cardId: Int) : RummyAction
    data class Declare(val discardCardId: Int) : RummyAction
}

sealed interface RummyActionResult {
    data class Accepted(val state: RummyRoundState) : RummyActionResult
    data class Rejected(val state: RummyRoundState, val reason: String) : RummyActionResult
}

object RummyEngine {
    fun apply(state: RummyRoundState, action: RummyAction): RummyActionResult {
        if (state.finished) return reject(state, "This round has already finished.")
        state.players.getOrNull(state.currentPlayerIndex)
            ?: return reject(state, "Invalid current player.")
        return when (action) {
            is RummyAction.Draw -> draw(state, action.source)
            is RummyAction.Discard -> discard(state, action.cardId)
            is RummyAction.Declare -> declare(state, action.discardCardId)
        }
    }

    private fun draw(state: RummyRoundState, source: DrawSource): RummyActionResult {
        if (state.hasDrawn) return reject(state, "You have already drawn this turn.")
        val player = state.players[state.currentPlayerIndex]
        var closedDeck = state.closedDeck
        var discardPile = state.discardPile
        if (source == DrawSource.CLOSED && closedDeck.isEmpty()) {
            if (discardPile.size <= 1) return reject(state, "No cards remain to recycle.")
            val visibleTop = discardPile.last()
            val recycle = discardPile.dropLast(1).toMutableList()
            val secureRandom = SecureRandom()
            for (i in recycle.lastIndex downTo 1) {
                val j = secureRandom.nextInt(i + 1)
                val temp = recycle[i]; recycle[i] = recycle[j]; recycle[j] = temp
            }
            closedDeck = recycle
            discardPile = listOf(visibleTop)
        }
        val card = when (source) {
            DrawSource.CLOSED -> closedDeck.lastOrNull()
                ?: return reject(state, "The closed deck is empty.")
            DrawSource.DISCARD -> discardPile.lastOrNull()
                ?: return reject(state, "The discard pile is empty.")
        }
        val newClosed = if (source == DrawSource.CLOSED) closedDeck.dropLast(1) else closedDeck
        val newDiscard = if (source == DrawSource.DISCARD) discardPile.dropLast(1) else discardPile
        val players = state.players.toMutableList()
        players[state.currentPlayerIndex] = player.copy(hand = player.hand + card)
        return RummyActionResult.Accepted(state.copy(
            players = players, closedDeck = newClosed, discardPile = newDiscard,
            hasDrawn = true, message = "Choose a card to discard"
        ))
    }

    private fun discard(state: RummyRoundState, cardId: Int): RummyActionResult {
        if (!state.hasDrawn) return reject(state, "Draw a card before discarding.")
        val player = state.players[state.currentPlayerIndex]
        if (player.hand.size != 14) return reject(state, "A discard requires a 14-card hand.")
        val card = player.hand.firstOrNull { it.id == cardId }
            ?: return reject(state, "That card is not in your hand.")
        val players = state.players.toMutableList()
        players[state.currentPlayerIndex] = player.copy(hand = player.hand.filterNot { it.id == cardId })
        val nextIndex = (state.currentPlayerIndex + 1) % players.size
        return RummyActionResult.Accepted(state.copy(
            players = players, discardPile = state.discardPile + card,
            currentPlayerIndex = nextIndex, hasDrawn = false,
            message = "${players[nextIndex].name}'s turn"
        ))
    }

    private fun declare(state: RummyRoundState, discardCardId: Int): RummyActionResult {
        if (!state.hasDrawn) return reject(state, "Draw a card before declaring.")
        val player = state.players[state.currentPlayerIndex]
        if (player.hand.size != 14) return reject(state, "A declaration requires 14 cards before the final discard.")
        val discard = player.hand.firstOrNull { it.id == discardCardId }
            ?: return reject(state, "Select a card from your hand to discard.")
        val finalHand = player.hand.filterNot { it.id == discardCardId }
        val validation = RummyRules.validateDeclaration(finalHand, state.wildRank)
        if (!validation.valid) return reject(state, validation.reason)
        val players = state.players.toMutableList()
        players[state.currentPlayerIndex] = player.copy(hand = finalHand)
        return RummyActionResult.Accepted(state.copy(
            players = players, discardPile = state.discardPile + discard,
            finished = true, winnerId = player.id, hasDrawn = false,
            message = "${player.name} made a valid declaration"
        ))
    }

    fun validateDeclaration(hand: List<RummyCard>, wildRank: Int,): RummyValidation =
        RummyRules.validateDeclaration(hand, wildRank)

    private fun reject(state: RummyRoundState, reason: String) =
        RummyActionResult.Rejected(state.copy(message = reason), reason)
}
