package com.royalcards.domain.teenpatti

import org.junit.Assert.*
import org.junit.Test

class TeenPattiTableEngineTest {
    @Test fun packSettlesPotToLastActivePlayer() {
        val table = TeenPattiTableEngine.newTable(listOf("YOU", "BOT"), boot = 10, startingChips = 100)
        val result = TeenPattiTableEngine.apply(table, TeenPattiAction.PACK)
        assertTrue(result is TableActionResult.Accepted)
        val final = (result as TableActionResult.Accepted).state
        assertEquals(TablePhase.COMPLETE, final.phase)
        assertEquals(listOf("bot_1"), final.winnerIds)
        assertEquals(110, final.players[1].chips)
    }

    @Test fun blindCannotActAfterSeeingCards() {
        val table = TeenPattiTableEngine.newTable(listOf("YOU", "BOT"), boot = 10)
        val seen = TeenPattiTableEngine.apply(table, TeenPattiAction.SEE) as TableActionResult.Accepted
        val result = TeenPattiTableEngine.apply(seen.state.copy(currentPlayer = 0), TeenPattiAction.BLIND)
        assertTrue(result is TableActionResult.Rejected)
    }

    @Test fun invalidShowDoesNotChangePot() {
        val table = TeenPattiTableEngine.newTable(listOf("YOU", "BOT", "BOT2"), boot = 10)
        val result = TeenPattiTableEngine.apply(table, TeenPattiAction.SHOW)
        assertTrue(result is TableActionResult.Rejected)
        val rejected = result as TableActionResult.Rejected
        assertEquals(table.pot, rejected.state.pot)
    }
}
