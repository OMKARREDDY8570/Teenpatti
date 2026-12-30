package com.royalcards
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.royalcards.game.*
import com.royalcards.presentation.rummy.RummyScreen
import com.royalcards.presentation.teenpatti.TeenPattiScreen
import com.royalcards.presentation.RoyalCardsViewModel
import com.royalcards.presentation.settings.SettingsScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.royalcards.audio.GameAudioEngine
import com.royalcards.audio.AudioCue
import com.royalcards.audio.MusicTheme

private val gold=Color(0xFFE8C477);private val cream=Color(0xFFFFF8E8);private val ink=Color(0xFF080D0B);private val felt=Color(0xFF0B513B)
class MainActivity:ComponentActivity(){
 private lateinit var audio:GameAudioEngine
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  audio=GameAudioEngine(this)
  window.statusBarColor=android.graphics.Color.rgb(8,13,11)
  window.navigationBarColor=android.graphics.Color.rgb(8,13,11)
  setContent{App(audio)}
 }
 override fun onResume(){super.onResume();if(::audio.isInitialized)audio.startMusic(MusicTheme.MENU)}
 override fun onPause(){if(::audio.isInitialized)audio.stopMusic();super.onPause()}
 override fun onDestroy(){if(::audio.isInitialized)audio.release();super.onDestroy()}
}
@Composable fun App(audio:GameAudioEngine){
 val vm:RoyalCardsViewModel = viewModel()
 val profile by vm.profile.collectAsState()
 val settings by vm.settings.collectAsState()
 var screen by remember{mutableStateOf("home")}
 LaunchedEffect(settings){audio.setMusicVolume(settings.musicVolume);audio.setSfxVolume(settings.sfxVolume)}
 LaunchedEffect(screen){audio.startMusic(if(screen=="table")MusicTheme.TEEN_PATTI else if(screen=="rummy")MusicTheme.RUMMY else MusicTheme.MENU)}
 MaterialTheme(colorScheme=darkColorScheme(primary=gold,background=ink,surface=Color(0xFF142019),onBackground=cream,onSurface=cream)){
  Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF14251B),ink)))){
   when(screen){
    "home" -> Home(
      name=profile?.displayName ?: "PLAYER",
      level=profile?.level ?: 1,
      chips=profile?.virtualChips ?: 5000L,
      wins=profile?.wins ?: 0,
      losses=profile?.losses ?: 0,
      play={audio.play(AudioCue.BUTTON);screen="table"},
      rummy={audio.play(AudioCue.BUTTON);screen="rummy"},
      settings={audio.play(AudioCue.BUTTON);screen="settings"}
    )
    "table" -> TeenPattiScreen(
      audio=audio,
      onBack={audio.play(AudioCue.BUTTON);screen="home"},
      onMatchComplete={won,pot->vm.recordMatch("TEEN_PATTI",won,if(won)100L else -10L,if(won)120L else 35L)}
    )
    "rummy" -> RummyScreen(
      audio=audio,
      onBack={audio.play(AudioCue.BUTTON);screen="home"},
      onMatchComplete={won->vm.recordMatch("INDIAN_RUMMY",won,if(won)100L else -10L,if(won)140L else 40L)}
    )
    else -> SettingsScreen(settings=settings,onUpdate={next->vm.updateSettings{next}},onBack={screen="home"})
   }
  }
 }
}
@Composable fun Home(name:String,level:Int,chips:Long,wins:Int,losses:Int,play:()->Unit,rummy:()->Unit,settings:()->Unit){
 Column(Modifier.fillMaxSize().padding(22.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
  Text("♛",fontSize=48.sp,color=gold);Text("ROYAL",fontSize=39.sp,fontWeight=FontWeight.Black,color=cream,letterSpacing=7.sp);Text("C A R D S",color=gold,letterSpacing=5.sp)
  Spacer(Modifier.height(14.dp));Text(name.uppercase()+"  ·  LEVEL "+level,color=cream,fontSize=12.sp,fontWeight=FontWeight.Bold);Text("◉ "+chips+"   W "+wins+" / L "+losses,color=gold,fontSize=11.sp)
  Spacer(Modifier.height(40.dp));Tile("♠  TEEN PATTI","Classic table · Play against offline AI",play);Spacer(Modifier.height(14.dp));Tile("♦  INDIAN RUMMY","13-card offline Rummy · Play against AI",rummy)
  Spacer(Modifier.height(24.dp));Text("OFFLINE PLAY  •  VIRTUAL POINTS ONLY",fontSize=9.sp,color=Color.LightGray,letterSpacing=1.sp);Spacer(Modifier.height(14.dp));Text("⚙  SETTINGS",color=gold,modifier=Modifier.clickable{settings()}.padding(10.dp))
 }
}
@Composable fun Tile(title:String,sub:String,click:()->Unit){
 Column(Modifier.fillMaxWidth().border(1.dp,Color(0xFF927747),RoundedCornerShape(18.dp)).background(Color(0xFF183B2B),RoundedCornerShape(18.dp)).clickable{click()}.padding(20.dp)){Text(title,color=gold,fontSize=19.sp,fontWeight=FontWeight.Bold);Text(sub,color=cream,fontSize=12.sp)}
}
@Composable fun Table(g:TeenPattiGame,act:(PlayerAction)->Unit,again:()->Unit,home:()->Unit){
 Column(Modifier.fillMaxSize().padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally){
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("‹ LOBBY",color=gold,modifier=Modifier.clickable{home()}.padding(8.dp));Text("ROYAL TABLE",color=cream,modifier=Modifier.padding(8.dp))}
  Box(Modifier.fillMaxWidth().weight(1f).border(5.dp,Color(0xFF967A45),RoundedCornerShape(100.dp)).padding(5.dp).background(Brush.radialGradient(listOf(Color(0xFF19764F),felt,Color(0xFF052D20))),RoundedCornerShape(95.dp))){
   Column(Modifier.fillMaxSize().padding(14.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.SpaceBetween){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){Seat(g.players[1]);Seat(g.players[2])}
    Column(horizontalAlignment=Alignment.CenterHorizontally){Text("TABLE POT",color=cream,fontSize=10.sp,letterSpacing=2.sp);Text("◉ ${g.pot}",color=gold,fontSize=28.sp,fontWeight=FontWeight.Bold);Text(g.status,color=cream,fontSize=10.sp)}
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){Seat(g.players[3]);Seat(g.players[4])}
    if(g.finished){Text(g.result,color=gold,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center);Button(onClick=again){Text("DEAL AGAIN")}}
   }
  }
  Spacer(Modifier.height(10.dp));Text("YOUR CARDS",color=gold,fontSize=10.sp,letterSpacing=2.sp)
  Row(horizontalArrangement=Arrangement.spacedBy(9.dp),modifier=Modifier.padding(9.dp)){g.playerCards.forEach{CardView(it)}}
  if(!g.finished){
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
    Act("BLIND",Modifier.weight(1f),!g.playerSeen){act(PlayerAction.Blind)}
    Act("SEE",Modifier.weight(1f)){act(PlayerAction.See)}
    Act("CHAAL",Modifier.weight(1f)){act(PlayerAction.Chaal)}
    Act("PACK",Modifier.weight(1f)){act(PlayerAction.Pack)}
   }
   Spacer(Modifier.height(5.dp));Act("SHOW",Modifier.fillMaxWidth()){act(PlayerAction.Show)}
  }else Text("Round complete · Entertainment points only",color=Color.LightGray,fontSize=10.sp)
 }
}
@Composable fun Seat(p:GamePlayer){Column(horizontalAlignment=Alignment.CenterHorizontally){Box(Modifier.size(38.dp).background(Color(0xFF17251C),CircleShape).border(1.dp,gold,CircleShape),contentAlignment=Alignment.Center){Text(p.name.take(1),color=gold,fontWeight=FontWeight.Bold)};Text(p.name,color=cream,fontSize=10.sp);Text(if(p.folded)"PACKED" else "IN PLAY",color=gold,fontSize=8.sp)}}
@Composable fun CardView(c:Card){
 val red=c.suit==Suit.HEARTS||c.suit==Suit.DIAMONDS
 val color=if(red)Color(0xFFB52B35)else Color(0xFF17231D)
 Column(Modifier.width(76.dp).height(108.dp).background(cream,RoundedCornerShape(9.dp)).border(1.dp,Color(0xFFD4C8AE),RoundedCornerShape(9.dp)).padding(7.dp),verticalArrangement=Arrangement.SpaceBetween){Text(c.rank.label,color=color,fontWeight=FontWeight.Bold,fontSize=17.sp);Text(c.suit.symbol,color=color,fontSize=31.sp,modifier=Modifier.align(Alignment.CenterHorizontally));Text(c.rank.label,color=color,modifier=Modifier.align(Alignment.End))}
}
@Composable fun Act(label:String,modifier:Modifier=Modifier,enabled:Boolean=true,click:()->Unit){
 Button(onClick=click,enabled=enabled,modifier=modifier.height(43.dp),shape=RoundedCornerShape(9.dp),colors=ButtonDefaults.buttonColors(containerColor=gold,contentColor=ink,disabledContainerColor=Color.DarkGray)){Text(label,fontSize=10.sp,fontWeight=FontWeight.Bold)}
}
