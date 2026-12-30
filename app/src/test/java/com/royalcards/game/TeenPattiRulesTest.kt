package com.royalcards.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TeenPattiRulesTest {
 private fun c(s:Suit,r:Rank)=Card(s,r)
 @Test fun trailBeatsPureSequence(){
  val trail=listOf(c(Suit.CLUBS,Rank.ACE),c(Suit.HEARTS,Rank.ACE),c(Suit.SPADES,Rank.ACE))
  val pure=listOf(c(Suit.HEARTS,Rank.TWO),c(Suit.HEARTS,Rank.THREE),c(Suit.HEARTS,Rank.FOUR))
  assertEquals(HandType.TRAIL,TeenPattiRules.evaluate(trail).type)
  assertTrue(TeenPattiRules.evaluate(trail)>TeenPattiRules.evaluate(pure))
 }
 @Test fun aceTwoThreeIsSequence(){
  val hand=listOf(c(Suit.CLUBS,Rank.ACE),c(Suit.HEARTS,Rank.TWO),c(Suit.SPADES,Rank.THREE))
  assertEquals(HandType.SEQUENCE,TeenPattiRules.evaluate(hand).type)
 }
 @Test fun pairBeatsHighCard(){
  val pair=listOf(c(Suit.CLUBS,Rank.KING),c(Suit.HEARTS,Rank.KING),c(Suit.SPADES,Rank.TWO))
  val high=listOf(c(Suit.CLUBS,Rank.ACE),c(Suit.HEARTS,Rank.NINE),c(Suit.SPADES,Rank.FOUR))
  assertTrue(TeenPattiRules.evaluate(pair)>TeenPattiRules.evaluate(high))
 }
 @Test fun deckHas52UniqueCards(){assertEquals(52,Deck.shuffled().toSet().size)}
}
