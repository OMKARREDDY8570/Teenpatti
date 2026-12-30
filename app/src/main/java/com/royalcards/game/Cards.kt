package com.royalcards.game
enum class Suit(val symbol:String){CLUBS("♣"),DIAMONDS("♦"),HEARTS("♥"),SPADES("♠")}
enum class Rank(val value:Int,val label:String){TWO(2,"2"),THREE(3,"3"),FOUR(4,"4"),FIVE(5,"5"),SIX(6,"6"),SEVEN(7,"7"),EIGHT(8,"8"),NINE(9,"9"),TEN(10,"10"),JACK(11,"J"),QUEEN(12,"Q"),KING(13,"K"),ACE(14,"A")}
data class Card(val suit:Suit,val rank:Rank)
object Deck {
 fun shuffled():MutableList<Card>{
  val cards=Suit.entries.flatMap{s->Rank.entries.map{r->Card(s,r)}}.toMutableList()
  val random=java.security.SecureRandom()
  for(i in cards.lastIndex downTo 1){val j=random.nextInt(i+1);val t=cards[i];cards[i]=cards[j];cards[j]=t}
  return cards
 }
}
