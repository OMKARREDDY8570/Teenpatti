package com.royalcards.game
enum class PlayerAction{Blind,See,Chaal,Pack,Show}
data class GamePlayer(val id:Int,val name:String,val cards:List<Card>,val folded:Boolean=false)
data class TeenPattiGame(val players:List<GamePlayer>,val playerSeen:Boolean=false,val pot:Int=40,val finished:Boolean=false,val result:String="",val status:String="YOUR TURN"){
 val playerCards get()=players.first().cards
 fun act(action:PlayerAction):TeenPattiGame{
  if(finished)return this
  if(action==PlayerAction.See)return copy(playerSeen=true,status="CARDS SEEN")
  if(action==PlayerAction.Pack){
   val left=players.mapIndexed{i,p->if(i==0)p.copy(folded=true)else p}
   val winner=left.firstOrNull{!it.folded}
   return copy(players=left,finished=true,result="${winner?.name?: "Nobody"} wins the pot",status="ROUND COMPLETE")
  }
  val added=if(playerSeen)20 else 10
  var next=copy(pot=pot+added,status="OPPONENTS PLAYED")
  val updated=next.players.toMutableList()
  val random=java.security.SecureRandom()
  for(i in 1 until updated.size){
   val p=updated[i];if(p.folded)continue
   val strength=TeenPattiRules.evaluate(p.cards).type.strength
   val base=when(strength){6->0.02;5->0.04;4->0.12;3->0.23;2->0.37;else->0.52}
   val personality=listOf(0.8,1.0,1.2,0.95)[i-1]
   if(random.nextDouble()<(base*personality).coerceIn(0.01,0.75))updated[i]=p.copy(folded=true)
   else next=next.copy(pot=next.pot+10)
  }
  next=next.copy(players=updated)
  if(action==PlayerAction.Show||updated.count{!it.folded}<=1){
   val winner=updated.filterNot{it.folded}.maxByOrNull{TeenPattiRules.evaluate(it.cards)}
   return next.copy(finished=true,result="${winner?.name?: "Nobody"} wins · ${winner?.let{TeenPattiRules.evaluate(it.cards).type.title}?: ""}",status="ROUND COMPLETE")
  }
  return next
 }
 companion object{
  fun newGame():TeenPattiGame{
   val deck=Deck.shuffled();val names=listOf("YOU","MAYA","ARJUN","ROHAN","ZARA")
   return TeenPattiGame(names.mapIndexed{i,n->GamePlayer(i,n,deck.subList(i*3,i*3+3).toList())})
  }
 }
}
