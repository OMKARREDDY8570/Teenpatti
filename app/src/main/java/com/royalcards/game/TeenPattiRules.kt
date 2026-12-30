package com.royalcards.game
enum class HandType(val strength:Int,val title:String){HIGH_CARD(1,"High Card"),PAIR(2,"Pair"),COLOR(3,"Color"),SEQUENCE(4,"Sequence"),PURE_SEQUENCE(5,"Pure Sequence"),TRAIL(6,"Trail")}
data class HandValue(val type:HandType,val tieBreak:List<Int>):Comparable<HandValue>{
 override fun compareTo(other:HandValue):Int{
  if(type.strength!=other.type.strength)return type.strength.compareTo(other.type.strength)
  for(i in 0 until maxOf(tieBreak.size,other.tieBreak.size)){val a=tieBreak.getOrElse(i){0};val b=other.tieBreak.getOrElse(i){0};if(a!=b)return a.compareTo(b)}
  return 0
 }
}
object TeenPattiRules{
 fun evaluate(cards:List<Card>):HandValue{
  require(cards.size==3)
  val values=cards.map{it.rank.value}.sortedDescending()
  val groups=values.groupingBy{it}.eachCount()
  val flush=cards.map{it.suit}.distinct().size==1
  val straight=when{values==listOf(14,3,2)->13;values[0]==14&&values[1]==13&&values[2]==12->14;values[0]-1==values[1]&&values[1]-1==values[2]->values[0]-1;else->null}
  val triple=groups.values.any{it==3}
  val pairRank=groups.entries.firstOrNull{it.value==2}?.key
  return when{
   triple->HandValue(HandType.TRAIL,listOf(values[0]))
   flush&&straight!=null->HandValue(HandType.PURE_SEQUENCE,listOf(straight))
   straight!=null->HandValue(HandType.SEQUENCE,listOf(straight))
   flush->HandValue(HandType.COLOR,values)
   pairRank!=null->HandValue(HandType.PAIR,listOf(pairRank,values.first{it!=pairRank}))
   else->HandValue(HandType.HIGH_CARD,values)
  }
 }
 fun winner(hands:Map<String,List<Card>>):String=hands.maxByOrNull{evaluate(it.value)}?.key?:error("No hands")
}
