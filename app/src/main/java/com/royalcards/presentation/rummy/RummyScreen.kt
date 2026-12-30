package com.royalcards.presentation.rummy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royalcards.audio.AudioCue
import com.royalcards.audio.GameAudioEngine
import com.royalcards.domain.ai.RummyBot
import com.royalcards.domain.rummy.*
import kotlinx.coroutines.delay

private val gold = Color(0xFFE8C477)
private val felt = Color(0xFF0B513B)
private val ivory = Color(0xFFFFF8E8)
private val red = Color(0xFFB52B35)

@Composable
fun RummyScreen(audio: GameAudioEngine, onBack: () -> Unit, onMatchComplete: (Boolean) -> Unit) {
    var game by remember { mutableStateOf(RummyDeck.deal(2)) }
    var selectedId by remember { mutableStateOf<Int?>(null) }
    var feedback by remember { mutableStateOf("Draw from the closed deck or discard pile") }
    var matchRecorded by remember { mutableStateOf(false) }
    LaunchedEffect(game.finished, game.winnerId) {
        if (game.finished && !matchRecorded) {
            onMatchComplete(game.winnerId == "human")
            matchRecorded = true
        }
    }
    val human = game.players.first()

    LaunchedEffect(game.currentPlayerIndex, game.hasDrawn, game.finished) {
        if (!game.finished && game.currentPlayerIndex != 0) {
            delay(650)
            var current = game
            val bot = current.players[current.currentPlayerIndex]
            if (!current.hasDrawn) {
                val source = RummyBot.chooseDrawSource(bot.hand, current.discardPile.lastOrNull(), current.wildRank)
                val drawn = RummyEngine.apply(current, RummyAction.Draw(source))
                if (drawn is RummyActionResult.Accepted) current = drawn.state
                game = current
                delay(450)
            }
            if (!current.finished && current.currentPlayerIndex != 0 && current.hasDrawn) {
                val hand = current.players[current.currentPlayerIndex].hand
                val winningDiscard = hand.firstOrNull { card ->
                    RummyRules.validateDeclaration(hand.filterNot { it.id == card.id }, current.wildRank).valid
                }
                if (winningDiscard != null) {
                    val declared = RummyEngine.apply(current, RummyAction.Declare(winningDiscard.id))
                    if (declared is RummyActionResult.Accepted) {
                        game = declared.state
                        feedback = "BOT made a valid declaration"
                        return@LaunchedEffect
                    }
                }
                val discard = RummyBot.chooseDiscard(hand, current.wildRank)
                val result = RummyEngine.apply(current, RummyAction.Discard(discard.id))
                if (result is RummyActionResult.Accepted) game = result.state
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(Color(0xFF07100B)).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("‹ LOBBY", color = gold, modifier = Modifier.clickable { onBack() }.padding(8.dp))
            Text("ROYAL RUMMY", color = ivory, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("13 CARDS", color = gold, fontSize = 10.sp)
        }
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier.fillMaxWidth().weight(1f).border(3.dp, Color(0xFF987747), RoundedCornerShape(28.dp))
                .background(felt, RoundedCornerShape(25.dp)).padding(12.dp)
        ) {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("OFFLINE AI OPPONENT", color = gold, fontSize = 10.sp, letterSpacing = 1.sp)
                    Text("BOT", color = ivory, fontWeight = FontWeight.Bold)
                    Text("${game.players[1].hand.size} cards · Hidden hand", color = Color.LightGray, fontSize = 10.sp)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("CLOSED DECK", color = ivory, fontSize = 9.sp)
                        Box(Modifier.size(65.dp, 92.dp).background(Color(0xFF153B2C), RoundedCornerShape(8.dp)).border(2.dp, gold, RoundedCornerShape(8.dp)).clickable {
                            if (!game.finished && game.currentPlayerIndex == 0) {
                                val result = RummyEngine.apply(game, RummyAction.Draw(DrawSource.CLOSED))
                                if (result is RummyActionResult.Accepted) { game = result.state; selectedId = null; feedback = result.state.message }
                                else if (result is RummyActionResult.Rejected) feedback = result.reason
                            }
                        }, contentAlignment = Alignment.Center) { Text("♛", color = gold, fontSize = 27.sp) }
                        Text("${game.closedDeck.size} left", color = Color.LightGray, fontSize = 9.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("WILD RANK", color = ivory, fontSize = 9.sp)
                        Text(rankLabel(game.wildRank), color = gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("DISCARD PILE", color = ivory, fontSize = 9.sp)
                        val top = game.discardPile.lastOrNull()
                        if (top != null) RummyCardView(top, false, Modifier.clickable {
                            if (!game.finished && game.currentPlayerIndex == 0) {
                                val result = RummyEngine.apply(game, RummyAction.Draw(DrawSource.DISCARD))
                                if (result is RummyActionResult.Accepted) { game = result.state; selectedId = null; feedback = result.state.message }
                                else if (result is RummyActionResult.Rejected) feedback = result.reason
                            }
                        }) else Box(Modifier.size(65.dp,92.dp).border(1.dp, gold, RoundedCornerShape(8.dp)))
                        Text("${game.discardPile.size} cards", color = Color.LightGray, fontSize = 9.sp)
                    }
                }
                if (game.finished) {
                    Text(if (game.winnerId == "human") "ROYAL VICTORY!" else "BOT WINS THIS ROUND", color = gold, fontWeight = FontWeight.Black, fontSize = 22.sp)
                    Button(onClick = { audio.play(AudioCue.BUTTON); game = RummyDeck.deal(2); selectedId = null; feedback = "New round"; matchRecorded = false }, colors = ButtonDefaults.buttonColors(containerColor = gold, contentColor = Color.Black)) { Text("NEW ROUND") }
                } else {
                    Text(if (game.currentPlayerIndex == 0) "YOUR TURN" else "BOT THINKING", color = gold, fontWeight = FontWeight.Bold)
                    Text(feedback, color = ivory, fontSize = 11.sp, textAlign = TextAlign.Center)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("YOUR HAND · ${human.hand.size} CARDS", color = gold, fontSize = 10.sp, letterSpacing = 1.sp)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            human.hand.sortedWith(compareBy<RummyCard> { it.suit.ordinal }.thenBy { it.rank }).forEach { card ->
                RummyCardView(card, selectedId == card.id, Modifier.clickable { audio.play(AudioCue.CARD_FLIP); selectedId = card.id })
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val id = selectedId
                    if (id != null) {
                        audio.play(AudioCue.CARD_SLIDE)
                        val result = RummyEngine.apply(game, RummyAction.Discard(id))
                        if (result is RummyActionResult.Accepted) { game = result.state; selectedId = null; feedback = result.state.message }
                        else if (result is RummyActionResult.Rejected) feedback = result.reason
                    } else feedback = "Select a card to discard"
                },
                enabled = !game.finished && game.currentPlayerIndex == 0 && game.hasDrawn && human.hand.size == 14 && selectedId != null,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = gold, contentColor = Color.Black)
            ) { Text("DISCARD") }
            Button(
                onClick = {
                    val id = selectedId
                    if (id != null) {
                        audio.play(AudioCue.SUCCESS)
                        val result = RummyEngine.apply(game, RummyAction.Declare(id))
                        if (result is RummyActionResult.Accepted) { game = result.state; feedback = result.state.message }
                        else if (result is RummyActionResult.Rejected) feedback = result.reason
                    } else feedback = "Select the card to discard for declaration"
                },
                enabled = !game.finished && game.currentPlayerIndex == 0 && game.hasDrawn && human.hand.size == 14 && selectedId != null,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB58B42), contentColor = Color.Black)
            ) { Text("DECLARE") }
        }
        Text("Draw one card, then discard one. Valid declaration: 2 sequences including 1 pure sequence.", color = Color.LightGray, fontSize = 9.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun RummyCardView(card: RummyCard, selected: Boolean, modifier: Modifier = Modifier) {
    val isRed = card.suit == RummySuit.HEARTS || card.suit == RummySuit.DIAMONDS
    val suit = when (card.suit) { RummySuit.CLUBS -> "♣"; RummySuit.DIAMONDS -> "♦"; RummySuit.HEARTS -> "♥"; RummySuit.SPADES -> "♠" }
    Column(
        modifier.width(48.dp).height(72.dp).background(if (selected) Color(0xFFFFE4A3) else ivory, RoundedCornerShape(7.dp))
            .border(if (selected) 2.dp else 1.dp, if (selected) gold else Color(0xFFB7A98D), RoundedCornerShape(7.dp)).padding(4.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(rankLabel(card.rank), color = if (isRed) red else Color(0xFF17231D), fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text(suit, color = if (isRed) red else Color(0xFF17231D), fontSize = 21.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        if (card.printedJoker) Text("JOKER", color = Color(0xFF8A6325), fontSize = 6.sp)
    }
}

private fun rankLabel(rank: Int): String = when (rank) { 1 -> "A"; 11 -> "J"; 12 -> "Q"; 13 -> "K"; else -> rank.toString() }
