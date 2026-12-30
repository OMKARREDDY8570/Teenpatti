package com.royalcards.domain.rummy

enum class DrawSource { CLOSED, DISCARD }
sealed interface RummyAction {
    data class Draw(val source: DrawSource) : RummyAction
    data class Discard(val cardId: Int) : RummyAction
    data object Declare : RummyAction
}

sealed interface RummyActionResult {
    data class Accepted(val state: RummyRoundState) : RummyActionResult
    data class Rejected(val state: RummyRoundState, val reason: String) : RummyActionResult
}

object RummyEngine {
    fun apply(state: RummyRoundState, action: RummyAction): RummyActionResult {
        if (state.finished) return reject(state, "This round has already finished.")
        val player = state.players.getOrNull(state.currentPlayerIndex)
            ?: return reject(state, "Invalid current player.")
        return when (action) {
            is RummyAction.Draw -> draw(state, action.source)
            is RummyAction.Discard -> discard(state, action.cardId)
            RummyAction.Declare -> declare(state)
        }
    }

    private fun draw(state: RummyRoundState, source: DrawSource): RummyActionResult {
        if (state.hasDrawn) return reject(state, "You have already drawn this turn.")
        val player = state.players[state.currentPlayerIndex]
        val card = when (source) {
            DrawSource.CLOSED -> state.closedDeck.lastOrNull()
                ?: return reject(state, "The closed deck is empty.")
            DrawSource.DISCARD -> state.discardPile.lastOrNull()
                ?: return reject(state, "The discard pile is empty.")
        }
        val newClosed = if (source == DrawSource.CLOSED) state.closedDeck.dropLast(1) else state.closedDeck
        val newDiscard = if (source == DrawSource.DISCARD) state.discardPile.dropLast(1) else state.discardPile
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

    private fun declare(state: RummyRoundState): RummyActionResult {
        if (!state.hasDrawn) return reject(state, "Draw and discard before declaring.")
        val player = state.players[state.currentPlayerIndex]
        if (player.hand.size != 14) return reject(state, "A declaration must contain 13 cards after discard.")
        return reject(state, "Discard one card before declaring.")
    }

    fun validateDeclaration(hand: List<RummyCard>, wildRank: Int): RummyValidation =
        RummyRules.validateDeclaration(hand, wildRank)

    private fun reject(state: RummyRoundState, reason: String) =
        RummyActionResult.Rejected(state.copy(message = reason), reason)
}
