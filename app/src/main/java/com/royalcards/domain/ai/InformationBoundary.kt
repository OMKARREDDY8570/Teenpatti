package com.royalcards.domain.ai

/** The only card data supplied to an AI decision: its own hand and public facts. */
data class PublicPlayerView(
    val id: String,
    val name: String,
    val folded: Boolean,
    val contributed: Int,
    val lastAction: String?
)
data class PublicTableView(
    val pot: Int,
    val activePlayers: List<PublicPlayerView>,
    val actionHistory: List<String>,
    val currentBet: Int,
    val playerHasSeen: Boolean
)
data class BotObservation(val ownCards: List<com.royalcards.game.Card>, val table: PublicTableView)
