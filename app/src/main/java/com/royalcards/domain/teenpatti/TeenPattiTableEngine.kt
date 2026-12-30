package com.royalcards.domain.teenpatti

import com.royalcards.game.Card
import com.royalcards.game.Deck
import com.royalcards.game.TeenPattiRules

data class TablePlayer(
    val id: String,
    val name: String,
    val cards: List<Card>,
    val chips: Int,
    val contribution: Int = 0,
    val seen: Boolean = false,
    val folded: Boolean = false,
    val isHuman: Boolean = false
)

enum class TeenPattiAction { BLIND, SEE, CHAAL, PACK, SHOW, SIDESHOW }
enum class TablePhase { BETTING, SHOWDOWN, COMPLETE }

data class TeenPattiTableState(
    val players: List<TablePlayer>,
    val currentPlayer: Int,
    val boot: Int,
    val pot: Int,
    val highestBlindStake: Int,
    val phase: TablePhase = TablePhase.BETTING,
    val winnerIds: List<String> = emptyList(),
    val message: String = "Place your move",
    val handNumber: Int = 1
) {
    init {
        require(players.size in 2..6)
        require(boot > 0 && pot >= 0)
        require(players.all { it.cards.size == 3 })
        require(players.map { it.id }.distinct().size == players.size)
    }
}

sealed interface TableActionResult {
    data class Accepted(val state: TeenPattiTableState) : TableActionResult
    data class Rejected(val state: TeenPattiTableState, val reason: String) : TableActionResult
}

/**
 * Classic Teen Patti table controller. It owns turn order, contributions,
 * legal action checks, sideshow and settlement. Presentation never computes pots.
 */
object TeenPattiTableEngine {
    fun newTable(names: List<String>, boot: Int = 10, startingChips: Int = 1_000): TeenPattiTableState {
        require(names.size in 2..6 && names.distinct().size == names.size)
        require(boot > 0 && startingChips >= boot)
        val deck = Deck.shuffled()
        val players = names.mapIndexed { index, name ->
            TablePlayer(if (index == 0) "human" else "bot_$index", name,
                deck.subList(index * 3, index * 3 + 3), startingChips - boot, isHuman = index == 0)
        }
        return TeenPattiTableState(players, 0, boot, boot * names.size, boot)
    }

    fun apply(state: TeenPattiTableState, action: TeenPattiAction): TableActionResult {
        if (state.phase != TablePhase.BETTING) return reject(state, "This hand is already complete.")
        val actor = state.players[state.currentPlayer]
        if (actor.folded) return reject(state, "A folded player cannot act.")
        return when (action) {
            TeenPattiAction.SEE -> {
                if (actor.seen) reject(state, "Your cards are already seen.")
                else advance(state.replacePlayer(state.currentPlayer, actor.copy(seen = true)), "${actor.name} sees cards")
            }
            TeenPattiAction.PACK -> finishIfOneLeft(
                state.replacePlayer(state.currentPlayer, actor.copy(folded = true)),
                "${actor.name} packed"
            )
            TeenPattiAction.BLIND -> {
                if (actor.seen) reject(state, "Seen players cannot play blind.")
                else contributeAndAdvance(state, actor, state.highestBlindStake, false, "Blind")
            }
            TeenPattiAction.CHAAL -> {
                val stake = state.highestBlindStake * if (actor.seen) 2 else 1
                contributeAndAdvance(state, actor, stake, actor.seen, "Chaal")
            }
            TeenPattiAction.SHOW -> show(state, actor)
            TeenPattiAction.SIDESHOW -> sideshow(state, actor)
        }
    }

    private fun contributeAndAdvance(
        state: TeenPattiTableState, actor: TablePlayer, targetContribution: Int,
        seen: Boolean, label: String
    ): TableActionResult {
        val due = (targetContribution - actor.contribution).coerceAtLeast(0)
        if (due == 0) return reject(state, "No chips are due for this action.")
        if (actor.chips < due) return reject(state, "Not enough virtual chips.")
        val updated = actor.copy(chips = actor.chips - due, contribution = actor.contribution + due, seen = seen || actor.seen)
        val next = state.copy(
            players = state.players.toMutableList().also { it[state.currentPlayer] = updated },
            pot = state.pot + due,
            highestBlindStake = if (seen) state.highestBlindStake else maxOf(state.highestBlindStake, targetContribution),
            message = "${actor.name}: $label"
        )
        return advance(next, next.message)
    }

    private fun show(state: TeenPattiTableState, actor: TablePlayer): TableActionResult {
        val active = state.players.filterNot { it.folded }
        if (active.size != 2) return reject(state, "Show is available when exactly two players remain.")
        if (!actor.seen) return reject(state, "You must see your cards before requesting a show.")
        val opponent = active.first { it.id != actor.id }
        val cost = state.highestBlindStake * 2
        if (actor.chips < cost) return reject(state, "Not enough chips to show.")
        val updated = actor.copy(chips = actor.chips - cost, contribution = actor.contribution + cost)
        val next = state.copy(
            players = state.players.map { if (it.id == actor.id) updated else it },
            pot = state.pot + cost,
            phase = TablePhase.SHOWDOWN
        )
        val comparison = TeenPattiRules.evaluate(actor.cards).compareTo(TeenPattiRules.evaluate(opponent.cards))
        val winner = when {
            comparison > 0 -> actor.id
            comparison < 0 -> opponent.id
            else -> null
        }
        return settle(next, winner, if (winner == null) "Tie at show — pot split" else "${if (winner == actor.id) actor.name else opponent.name} wins the show")
    }

    private fun sideshow(state: TeenPattiTableState, actor: TablePlayer): TableActionResult {
        if (!actor.seen) return reject(state, "Only a seen player can request a sideshow.")
        val previous = previousActiveSeenPlayer(state) ?: return reject(state, "No eligible seen opponent for a sideshow.")
        val cost = state.highestBlindStake * 2
        if (actor.chips < cost) return reject(state, "Not enough chips for a sideshow.")
        val updated = actor.copy(chips = actor.chips - cost, contribution = actor.contribution + cost)
        val next = state.copy(
            players = state.players.map { if (it.id == actor.id) updated else it },
            pot = state.pot + cost
        )
        val comparison = TeenPattiRules.evaluate(actor.cards).compareTo(TeenPattiRules.evaluate(previous.cards))
        // A tie on sideshow is awarded to the player who did not request it.
        val loserId = if (comparison > 0) previous.id else actor.id
        val loserIndex = next.players.indexOfFirst { it.id == loserId }
        val loser = next.players[loserIndex].copy(folded = true)
        return advance(next.replacePlayer(loserIndex, loser), "Sideshow: ${loser.name} packs")
    }

    private fun previousActiveSeenPlayer(state: TeenPattiTableState): TablePlayer? {
        for (offset in 1 until state.players.size) {
            val index = (state.currentPlayer - offset + state.players.size) % state.players.size
            val candidate = state.players[index]
            if (!candidate.folded && candidate.seen) return candidate
        }
        return null
    }

    private fun advance(state: TeenPattiTableState, message: String): TableActionResult {
        val active = state.players.withIndex().filter { !it.value.folded }
        if (active.size <= 1) return finishIfOneLeft(state, message)
        var next = (state.currentPlayer + 1) % state.players.size
        while (state.players[next].folded) next = (next + 1) % state.players.size
        return TableActionResult.Accepted(state.copy(currentPlayer = next, message = message))
    }

    private fun finishIfOneLeft(state: TeenPattiTableState, message: String): TableActionResult {
        val active = state.players.filterNot { it.folded }
        return if (active.size == 1) settle(state.copy(phase = TablePhase.SHOWDOWN), active.first().id, "${active.first().name} wins — all opponents packed")
        else advance(state, message)
    }

    private fun settle(state: TeenPattiTableState, winnerId: String?, message: String): TableActionResult {
        val active = if (winnerId == null) state.players.filterNot { it.folded } else state.players.filter { it.id == winnerId }
        if (active.isEmpty()) return reject(state, "No eligible winner.")
        val winners = active.map { it.id }
        val share = state.pot / winners.size
        val remainder = state.pot % winners.size
        val paid = state.players.map { player ->
            val index = winners.indexOf(player.id)
            if (index < 0) player else player.copy(chips = player.chips + share + if (index == 0) remainder else 0)
        }
        return TableActionResult.Accepted(state.copy(
            players = paid, phase = TablePhase.COMPLETE, winnerIds = winners,
            message = message
        ))
    }

    private fun TeenPattiTableState.replacePlayer(index: Int, player: TablePlayer) =
        copy(players = players.toMutableList().also { it[index] = player })

    private fun reject(state: TeenPattiTableState, reason: String) =
        TableActionResult.Rejected(state.copy(message = reason), reason)
}
