package com.royalcards.domain.rummy

import java.security.SecureRandom

object RummyDeck {
    fun shuffledDeck(includePrintedJokers: Boolean = true, random: SecureRandom = SecureRandom()): MutableList<RummyCard> {
        val cards = mutableListOf<RummyCard>()
        var id = 0
        for (suit in RummySuit.entries) for (rank in 1..13) cards += RummyCard(id++, suit, rank)
        if (includePrintedJokers) repeat(2) {
            cards += RummyCard(id++, RummySuit.SPADES, 1, printedJoker = true)
        }
        for (i in cards.lastIndex downTo 1) {
            val j = random.nextInt(i + 1)
            val tmp = cards[i]; cards[i] = cards[j]; cards[j] = tmp
        }
        return cards
    }

    fun deal(players: Int = 2, random: SecureRandom = SecureRandom()): RummyRoundState {
        require(players in 2..6)
        val deck = shuffledDeck(random = random)
        val hands = List(players) { p ->
            RummyPlayerState(if (p == 0) "human" else "bot_$p", if (p == 0) "YOU" else "BOT $p",
                deck.subList(p * 13, (p + 1) * 13).toList(), isHuman = p == 0)
        }
        val rest = deck.drop(players * 13)
        val wild = rest.first().rank
        return RummyRoundState(hands, rest.drop(1), listOf(rest.first()), wild)
    }
}
