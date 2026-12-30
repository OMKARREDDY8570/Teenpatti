package com.royalcards.presentation.teenpatti

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royalcards.audio.AudioCue
import com.royalcards.audio.GameAudioEngine
import com.royalcards.domain.ai.*
import com.royalcards.domain.teenpatti.*
import com.royalcards.game.Card
import com.royalcards.game.Suit
import com.royalcards.game.TeenPattiRules
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.SecureRandom

private val tpGold = Color(0xFFE8C477)
private val tpIvory = Color(0xFFFFF8E8)
private val tpFelt = Color(0xFF0B513B)
private val tpInk = Color(0xFF07100B)
private val botNames = listOf("MAYA", "ARJUN", "ROHAN", "ZARA", "KABIR", "TARA", "DEV", "ISHA")
private val botAvatars = listOf("✦", "♜", "♞", "❖", "♛", "✧", "♠", "♦")

@Composable
fun TeenPattiScreen(audio: GameAudioEngine, onBack: () -> Unit, onMatchComplete: (Boolean, Int) -> Unit) {
    var table by remember { mutableStateOf(TeenPattiTableEngine.newTable(listOf("YOU", "MAYA", "ARJUN", "ROHAN", "ZARA"))) }
    var feedback by remember { mutableStateOf("Your move") }
    var difficulty by remember { mutableStateOf(Difficulty.NORMAL) }
    var matchRecorded by remember { mutableStateOf(false) }
    LaunchedEffect(table.phase, table.winnerIds) {
        if (table.phase == TablePhase.COMPLETE && !matchRecorded) {
            onMatchComplete(table.winnerIds.contains("human"), table.pot)
            matchRecorded = true
        }
    }
    val profiles = remember {
        BotPersonality.entries.mapIndexed { i, personality ->
            BotProfile("bot_profile_$i", botNames[i], personality, Difficulty.NORMAL, botAvatars[i])
        }
    }

    LaunchedEffect(table.currentPlayer, table.phase) {
        if (table.phase == TablePhase.BETTING && table.players[table.currentPlayer].id != "human") {
            val player = table.players[table.currentPlayer]
            val profile = profiles[(table.players.indexOf(player) - 1).coerceIn(0, profiles.lastIndex)]
            delay(450L + SecureRandom().nextInt(750))
            val observation = TeenPattiBotObservation(
                ownCards = player.cards,
                chips = player.chips,
                ownSeen = player.seen,
                pot = table.pot,
                activeOpponents = table.players.count { !it.folded && it.id != player.id },
                blindStake = table.highestBlindStake,
                canSideshow = player.seen && table.players.any { it.id != player.id && it.seen && !it.folded },
                publicActionHistory = table.message.takeLast(120).split(" · ")
            )
            val action = withContext(Dispatchers.Default) { TeenPattiBot.decide(observation, profile.personality, difficulty) }
            val result = TeenPattiTableEngine.apply(table, action)
            if (result is TableActionResult.Accepted) {
                table = result.state
                feedback = result.state.message
                audio.play(if (result.state.phase == TablePhase.COMPLETE) AudioCue.VICTORY else AudioCue.CHIP)
            } else if (result is TableActionResult.Rejected) {
                val fallback = TeenPattiTableEngine.apply(table, TeenPattiAction.PACK)
                if (fallback is TableActionResult.Accepted) table = fallback.state
                feedback = result.reason
            }
        }
    }

    val human = table.players.first()
    val activeCount = table.players.count { !it.folded }
    val isHumanTurn = table.phase == TablePhase.BETTING && table.players[table.currentPlayer].id == "human"

    Column(Modifier.fillMaxSize().background(tpInk).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("‹ LOBBY", color = tpGold, modifier = Modifier.clickable { onBack() }.padding(8.dp))
            Text("ROYAL TEEN PATTI", color = tpIvory, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("CLASSIC", color = tpGold, fontSize = 9.sp)
        }
        Box(
            Modifier.fillMaxWidth().weight(1f).border(4.dp, Color(0xFF987747), RoundedCornerShape(90.dp))
                .background(Brush.radialGradient(listOf(Color(0xFF1A7650), tpFelt, Color(0xFF05291D))), RoundedCornerShape(88.dp))
                .padding(12.dp)
        ) {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    table.players.drop(1).take(2).forEach { player -> OpponentSeat(player, table.currentPlayer == table.players.indexOf(player)) }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TABLE POT", color = tpIvory, fontSize = 9.sp, letterSpacing = 2.sp)
                    Text("◉  ${table.pot}", color = tpGold, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    Text("BOOT ${table.boot}  ·  ${activeCount} PLAYERS", color = tpIvory, fontSize = 9.sp)
                    Text(feedback, color = tpIvory, fontSize = 10.sp, textAlign = TextAlign.Center)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    table.players.drop(3).forEach { player -> OpponentSeat(player, table.currentPlayer == table.players.indexOf(player)) }
                }
                AnimatedVisibility(table.phase == TablePhase.COMPLETE) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (table.winnerIds.contains("human")) "YOU WIN!" else "ROUND COMPLETE", color = tpGold, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        Text("Winners: " + table.players.filter { it.id in table.winnerIds }.joinToString { it.name }, color = tpIvory, fontSize = 11.sp)
                        Button(onClick = { table = TeenPattiTableEngine.newTable(listOf("YOU", "MAYA", "ARJUN", "ROHAN", "ZARA")); feedback = "New hand"; matchRecorded = false }, colors = ButtonDefaults.buttonColors(containerColor = tpGold, contentColor = tpInk)) { Text("DEAL AGAIN") }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("YOUR STACK  ${human.chips}", color = tpGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(if (human.seen) "SEEN" else "BLIND", color = tpIvory, fontSize = 10.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            human.cards.forEach { card -> TeenPattiCard(card) }
        }
        if (table.phase == TablePhase.BETTING) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                TpAction("BLIND", Modifier.weight(1f), isHumanTurn && !human.seen) { send(table, TeenPattiAction.BLIND, audio) { table = it; feedback = it.message } }
                TpAction("SEE", Modifier.weight(1f), isHumanTurn && !human.seen) { send(table, TeenPattiAction.SEE, audio) { table = it; feedback = it.message } }
                TpAction("CHAAL", Modifier.weight(1f), isHumanTurn) { send(table, TeenPattiAction.CHAAL, audio) { table = it; feedback = it.message } }
                TpAction("PACK", Modifier.weight(1f), isHumanTurn) { send(table, TeenPattiAction.PACK, audio) { table = it; feedback = it.message } }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TpAction("SIDESHOW", Modifier.weight(1f), isHumanTurn && human.seen && table.players.any { it.id != human.id && it.seen && !it.folded }) { send(table, TeenPattiAction.SIDESHOW, audio) { table = it; feedback = it.message } }
                TpAction("SHOW", Modifier.weight(1f), isHumanTurn && human.seen && activeCount == 2) { send(table, TeenPattiAction.SHOW, audio) { table = it; feedback = it.message } }
            }
        } else {
            Text("Entertainment points only · Offline AI opponents", color = Color.LightGray, fontSize = 10.sp)
        }
    }
}

private fun send(state: TeenPattiTableState, action: TeenPattiAction, audio: GameAudioEngine, update: (TeenPattiTableState) -> Unit) {
    audio.play(AudioCue.CHIP)
    when (val result = TeenPattiTableEngine.apply(state, action)) {
        is TableActionResult.Accepted -> update(result.state)
        is TableActionResult.Rejected -> audio.play(AudioCue.ERROR)
    }
}

@Composable
private fun OpponentSeat(player: TablePlayer, active: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.widthIn(min = 58.dp)) {
        Box(
            Modifier.size(39.dp).background(Color(0xFF13261B), CircleShape)
                .border(if (active) 2.dp else 1.dp, if (active) tpGold else Color(0xFF826B42), CircleShape),
            contentAlignment = Alignment.Center
        ) { Text(if (player.folded) "×" else botAvatars[(player.id.removePrefix("bot_").toIntOrNull() ?: 0) % botAvatars.size], color = tpGold, fontSize = 18.sp) }
        Text(player.name, color = tpIvory, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(if (player.folded) "PACKED" else if (player.seen) "SEEN" else "BLIND", color = if (player.folded) Color.LightGray else tpGold, fontSize = 8.sp)
        Text("${player.chips}", color = tpIvory, fontSize = 8.sp)
    }
}

@Composable
private fun TeenPattiCard(card: Card) {
    val redSuit = card.suit == Suit.HEARTS || card.suit == Suit.DIAMONDS
    val suit = card.suit.symbol
    Column(
        Modifier.width(82.dp).height(116.dp).background(tpIvory, RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFFCBBE9F), RoundedCornerShape(10.dp)).padding(7.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(card.rank.label, color = if (redSuit) Color(0xFFB52B35) else Color(0xFF17231D), fontWeight = FontWeight.Black, fontSize = 18.sp)
        Text(suit, color = if (redSuit) Color(0xFFB52B35) else Color(0xFF17231D), fontSize = 35.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text(card.rank.label, color = if (redSuit) Color(0xFFB52B35) else Color(0xFF17231D), modifier = Modifier.align(Alignment.End))
    }
}

@Composable
private fun TpAction(label: String, modifier: Modifier = Modifier, enabled: Boolean = true, click: () -> Unit) {
    Button(onClick = click, enabled = enabled, modifier = modifier.height(42.dp), shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = tpGold, contentColor = tpInk, disabledContainerColor = Color(0xFF3A403A))) {
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}
