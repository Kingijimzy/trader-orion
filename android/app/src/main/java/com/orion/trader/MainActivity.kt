package com.orion.trader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.orion.trader.data.HttpOrionRepository
import com.orion.trader.data.OrionApiException
import com.orion.trader.ui.BackendStatusCard
import com.orion.trader.ui.ConnectionState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Black = Color(0xFF070707)
private val Surface = Color(0xFF121212)
private val Surface2 = Color(0xFF202020)
private val Line = Color(0xFF303030)
private val White = Color(0xFFF3F3F3)
private val Soft = Color(0xFFBDBDBD)
private val Muted = Color(0xFF898989)
private val Dim = Color(0xFF696969)

private enum class Screen(val title: String, val icon: String) {
    Chat("Orion Chat", "chat"), Desk("Trading desk", "chart"), Strategies("Strategies", "sliders"),
    Options("Options lab", "options"), Wallet("Orion wallet", "wallet"), Research("Research", "search"), Settings("Settings & risk", "settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { OrionTheme { OrionApp() } }
    }
}

@Composable private fun OrionTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = androidx.compose.material3.darkColorScheme(
        primary = White, onPrimary = Black, background = Black, onBackground = White,
        surface = Surface, onSurface = White, secondary = Soft, outline = Line
    ), content = content)
}

@Composable private fun OrionApp() {
    var screen by remember { mutableStateOf(Screen.Chat) }
    var connection by remember { mutableStateOf(ConnectionState.Idle) }
    var connectionError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val repository = remember { HttpOrionRepository(BuildConfig.ORION_API_BASE_URL) }
    fun checkBackend() {
        connection = ConnectionState.Loading
        connectionError = null
        scope.launch {
            try {
                withContext(Dispatchers.IO) { repository.health() }
                connection = ConnectionState.Connected
            } catch (e: Exception) {
                connection = ConnectionState.Error
                connectionError = when (e) {
                    is OrionApiException -> "Backend unavailable or API error. No market data loaded."
                    else -> "Cannot reach Orion backend. Check server/network."
                }
            }
        }
    }
    LaunchedEffect(Unit) { checkBackend() }
    var menuOpen by remember { mutableStateOf(false) }
    var walletNotice by remember { mutableStateOf(false) }
    val reduceMotion = android.os.Build.VERSION.SDK_INT >= 26 && !android.animation.ValueAnimator.areAnimatorsEnabled()
    BoxWithConstraints(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Black, Color(0xFF090909), Color(0xFF151515))))) {
        val tablet = maxWidth >= 700.dp
        Row(Modifier.fillMaxSize().padding(WindowInsets.statusBars.asPaddingValues()).padding(WindowInsets.navigationBars.asPaddingValues())) {
            if (tablet) NavigationRail(screen, onSelect = { screen = it })
            Box(Modifier.fillMaxSize().weight(1f)) {
                Column(Modifier.fillMaxSize()) {
                    TopBar(onMenu = { menuOpen = true }, onNewChat = { screen = Screen.Chat }, onMode = {})
                    AnimatedContent(
                        targetState = screen,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        transitionSpec = {
                            if (reduceMotion) (fadeIn(tween(1)) togetherWith fadeOut(tween(1)))
                            else (fadeIn(tween(220)) + slideInVertically(tween(260, easing = FastOutSlowInEasing)) { it / 35 }) togetherWith
                                (fadeOut(tween(140)) + slideOutVertically(tween(180)) { -it / 45 })
                        }, label = "orion-page"
                    ) { page ->
                        when (page) {
                            Screen.Chat -> ChatScreen(tablet, onNavigate = { screen = it }, connection = connection, connectionError = connectionError, onRetry = ::checkBackend)
                            Screen.Desk -> DeskScreen()
                            Screen.Strategies -> StrategiesScreen()
                            Screen.Options -> OptionsScreen()
                            Screen.Wallet -> WalletScreen(onCreate = { walletNotice = true })
                            Screen.Research -> ResearchScreen()
                            Screen.Settings -> SettingsScreen()
                        }
                    }
                }
                if (!tablet && screen != Screen.Chat) {
                    Surface(color = Surface2, shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Line), modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp).clickable { menuOpen = true }) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            OrionIcon("menu", Modifier.size(16.dp), Soft); Spacer(Modifier.width(8.dp)); Text("Navigate", color = White, fontSize = 11.sp)
                        }
                    }
                }
                if (menuOpen) NavigationDrawer(screen, onClose = { menuOpen = false }, onSelect = { screen = it; menuOpen = false })
            }
        }
    }
    if (walletNotice) AlertDialog(
        onDismissRequest = { walletNotice = false }, containerColor = Surface, titleContentColor = White, textContentColor = Soft,
        title = { Text("Self-custody, device-secured") },
        text = { Text("Prototype only: no wallet is generated. In the real app, key generation and signing must stay on-device, isolated from Orion chat and the server. Never share a recovery phrase. Every transaction needs a full preview and explicit device approval.") },
        confirmButton = { TextButton(onClick = { walletNotice = false }) { Text("Understood", color = White) } }
    )
}

@Composable private fun TopBar(onMenu: () -> Unit, onNewChat: () -> Unit, onMode: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(62.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        IconButtonCircle("menu", onMenu)
        Surface(color = Color(0xFF1B1B1B), shape = CircleShape, border = BorderStroke(1.dp, Line), modifier = Modifier.clickable { onMode() }) {
            Row(Modifier.padding(horizontal = 19.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) { Text("Smart Mode", fontSize = 12.sp, color = White); Text("  ⌄", color = Muted, fontSize = 12.sp) }
        }
        IconButtonCircle("edit", onNewChat)
    }
}

@Composable private fun IconButtonCircle(icon: String, onClick: () -> Unit) {
    val label = when(icon) { "menu" -> "Open menu"; "edit" -> "New conversation"; "plus" -> "Attach content"; "mic" -> "Voice input"; "close" -> "Close"; else -> icon }
    Surface(color = Surface2, shape = CircleShape, border = BorderStroke(1.dp, Line), modifier = Modifier.size(42.dp).semantics { contentDescription = label }.clickable(onClick = onClick)) {
        Box(contentAlignment = Alignment.Center) { OrionIcon(icon, Modifier.size(19.dp), White) }
    }
}

@Composable private fun OrionIcon(name: String, modifier: Modifier = Modifier, color: Color = White) {
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width; val h = size.height
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, sw: Float = 1.8f) = drawLine(color, Offset(x1*w,y1*h), Offset(x2*w,y2*h), sw)
        when(name) {
            "menu" -> { line(.15f,.25f,.85f,.25f); line(.15f,.5f,.85f,.5f); line(.15f,.75f,.85f,.75f) }
            "edit" -> { line(.25f,.75f,.78f,.22f,2.2f); line(.2f,.82f,.43f,.77f); line(.18f,.9f,.83f,.9f,1.5f) }
            "chat" -> { drawRoundRect(color, Offset(w*.12f,h*.16f), androidx.compose.ui.geometry.Size(w*.76f,h*.62f), androidx.compose.ui.geometry.CornerRadius(w*.16f), style=Stroke(1.7f)); line(.25f,.78f,.17f,.91f); line(.17f,.91f,.42f,.79f) }
            "chart" -> { line(.15f,.12f,.15f,.86f); line(.15f,.86f,.9f,.86f); val p=Path().apply{moveTo(w*.22f,h*.69f);lineTo(w*.42f,h*.48f);lineTo(w*.58f,h*.58f);lineTo(w*.83f,h*.25f)};drawPath(p,color,style=Stroke(2f)) }
            "sliders" -> { line(.2f,.25f,.8f,.25f);line(.2f,.5f,.8f,.5f);line(.2f,.75f,.8f,.75f);drawCircle(color,w*.09f,Offset(w*.42f,h*.25f));drawCircle(color,w*.09f,Offset(w*.66f,h*.5f));drawCircle(color,w*.09f,Offset(w*.34f,h*.75f)) }
            "options" -> { line(.22f,.8f,.46f,.18f);line(.35f,.55f,.66f,.55f);line(.6f,.24f,.82f,.24f);line(.72f,.14f,.82f,.24f);line(.82f,.24f,.72f,.34f);line(.6f,.75f,.82f,.75f);line(.72f,.65f,.82f,.75f);line(.82f,.75f,.72f,.85f) }
            "wallet" -> { val p=Path().apply{moveTo(w*.5f,h*.1f);lineTo(w*.86f,h*.3f);lineTo(w*.86f,h*.7f);lineTo(w*.5f,h*.9f);lineTo(w*.14f,h*.7f);lineTo(w*.14f,h*.3f);close()};drawPath(p,color,style=Stroke(1.7f));line(.15f,.3f,.5f,.5f);line(.85f,.3f,.5f,.5f);line(.5f,.5f,.5f,.9f) }
            "search" -> { drawCircle(color,w*.28f,Offset(w*.43f,h*.42f),style=Stroke(1.7f));line(.63f,.63f,.88f,.88f);line(.31f,.4f,.54f,.4f,1.3f) }
            "settings" -> { drawCircle(color,w*.27f,Offset(w*.5f,h*.5f),style=Stroke(1.8f));drawCircle(color,w*.08f,Offset(w*.5f,h*.5f));for(i in 0..7){val a=i*0.7854f;val x=.5f+ kotlin.math.cos(a)*.39f;val y=.5f+kotlin.math.sin(a)*.39f; val x2=.5f+kotlin.math.cos(a)*.49f;val y2=.5f+kotlin.math.sin(a)*.49f;line(x,y,x2,y2)} }
            "plus" -> { line(.5f,.16f,.5f,.84f,2.1f);line(.16f,.5f,.84f,.5f,2.1f) }
            "mic" -> { drawRoundRect(color,Offset(w*.38f,h*.13f),androidx.compose.ui.geometry.Size(w*.24f,h*.48f),androidx.compose.ui.geometry.CornerRadius(w*.12f),style=Stroke(1.7f));drawArc(color,180f,180f,false,Offset(w*.23f,h*.34f),androidx.compose.ui.geometry.Size(w*.54f,h*.46f),style=Stroke(1.7f));line(.5f,.8f,.5f,.94f);line(.36f,.94f,.64f,.94f) }
            "wave" -> { for(i in 0..4){val x=.18f+i*.16f;val hh=if(i==2).65f else if(i%2==0).33f else .48f;line(x,.5f-hh/2,x,.5f+hh/2,2f)} }
            "close" -> {line(.25f,.25f,.75f,.75f);line(.75f,.25f,.25f,.75f)}
            else -> { drawCircle(color,w*.32f,Offset(w*.5f,h*.5f),style=Stroke(1.7f)); drawCircle(color,w*.07f,Offset(w*.5f,h*.5f)) }
        }
    }
}

@Composable private fun NavigationRail(selected: Screen, onSelect: (Screen)->Unit) {
    Column(Modifier.width(66.dp).fillMaxHeight().background(Color(0xFF0C0C0C)).border(BorderStroke(0.dp, Black)), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(13.dp)); Box(Modifier.size(38.dp).clip(CircleShape).border(1.dp, Muted, CircleShape), contentAlignment=Alignment.Center){ Text("✳",color=White,fontSize=20.sp) }; Spacer(Modifier.height(18.dp))
        Screen.values().forEach { s -> Column(Modifier.fillMaxWidth().padding(vertical=4.dp).clickable{onSelect(s)},horizontalAlignment=Alignment.CenterHorizontally){Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(if(s==selected) Color(0xFF292929) else Color.Transparent),contentAlignment=Alignment.Center){OrionIcon(s.icon,Modifier.size(19.dp),if(s==selected) White else Muted)};Text(s.title.substringBefore(' '),fontSize=8.sp,color=if(s==selected) White else Dim,maxLines=1)} }
        Spacer(Modifier.weight(1f)); Text("PAPER",fontSize=8.sp,color=Muted,modifier=Modifier.padding(bottom=14.dp))
    }
}

@Composable private fun NavigationDrawer(selected: Screen, onClose: ()->Unit, onSelect:(Screen)->Unit) {
    Row(Modifier.fillMaxSize().background(Color.Black.copy(alpha=.55f))) {
        Column(Modifier.widthIn(max=310.dp).fillMaxHeight().weight(1f).background(Color(0xFF101010)).padding(16.dp)) {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text("ORION  /  WORKSPACE",fontSize=12.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp);IconButtonCircle("close",onClose)}
            Spacer(Modifier.height(20.dp));Text("CONVERSATION",fontSize=9.sp,color=Dim,letterSpacing=1.2.sp)
            NavigationItem(Screen.Chat,selected,onSelect);Divider(color=Line,modifier=Modifier.padding(vertical=10.dp));Text("TRADING SPACES",fontSize=9.sp,color=Dim,letterSpacing=1.2.sp)
            listOf(Screen.Desk,Screen.Strategies,Screen.Options,Screen.Wallet,Screen.Research,Screen.Settings).forEach{NavigationItem(it,selected,onSelect)}
            Spacer(Modifier.weight(1f));Surface(color=Surface2,shape=RoundedCornerShape(10.dp),border=BorderStroke(1.dp,Line)){Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically){Text("Paper mode active",fontSize=11.sp);Spacer(Modifier.weight(1f));Text("LIVE OFF",fontSize=9.sp,color=Muted)}}
        }
        Spacer(Modifier.weight(1f).fillMaxHeight().clickable(onClick=onClose))
    }
}
@Composable private fun NavigationItem(screen: Screen, selected: Screen, onSelect:(Screen)->Unit) {
    Row(Modifier.fillMaxWidth().padding(top=3.dp).clip(RoundedCornerShape(9.dp)).background(if(screen==selected) Color(0xFF292929) else Color.Transparent).clickable{onSelect(screen)}.padding(horizontal=10.dp,vertical=11.dp),verticalAlignment=Alignment.CenterVertically){OrionIcon(screen.icon,Modifier.size(18.dp),if(screen==selected) White else Muted);Spacer(Modifier.width(12.dp));Text(screen.title,fontSize=11.sp,color=if(screen==selected) White else Soft)}
}

@Composable private fun ChatScreen(tablet:Boolean,onNavigate:(Screen)->Unit,connection:ConnectionState,connectionError:String?,onRetry:()->Unit) {
    var prompt by remember{mutableStateOf("")};val keyboard= LocalSoftwareKeyboardController.current
    Column(Modifier.fillMaxSize().imePadding().padding(horizontal=if(tablet) 36.dp else 13.dp, vertical=6.dp),horizontalAlignment=Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(1f));Column(Modifier.widthIn(max=640.dp).fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){AnimatedOrb();Text("Hello, Trader",fontSize=13.sp,color=Muted,modifier=Modifier.padding(bottom=12.dp));Text("How can I help\nyou trade smarter?",fontSize=if(tablet) 45.sp else 35.sp,lineHeight=if(tablet) 53.sp else 41.sp,fontWeight=FontWeight.SemiBold,letterSpacing=(-1).sp,textAlign=TextAlign.Center,color=White);Text("Ask about the market, a chart setup, options risk or your Orion wallet. I’ll explain my thinking and keep actions in your hands.",fontSize=12.sp,lineHeight=19.sp,color=Muted,textAlign=TextAlign.Center,modifier=Modifier.widthIn(max=360.dp).padding(top=12.dp))}
        Spacer(Modifier.weight(1f));BackendStatusCard(connection,connectionError,onRetry);Spacer(Modifier.height(9.dp));Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom=9.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("Market briefing","Options exposure","Review a chart","Wallet check-in").forEach{Suggestion(it){prompt=when(it){"Market briefing"->"Give me a market briefing for BTC and ETH";"Options exposure"->"Explain my options exposure and max loss";"Review a chart"->"Review this chart setup";else->"Check my wallet activity"}}}}
        Row(Modifier.widthIn(max=760.dp).fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) {
            IconButtonCircle("plus"){ }; Surface(color=Color(0xFF202020),shape=CircleShape,border=BorderStroke(1.dp,Color(0xFF414141)),modifier=Modifier.weight(1f).height(54.dp)) {Row(Modifier.fillMaxSize().padding(start=17.dp,end=5.dp),verticalAlignment=Alignment.CenterVertically){BasicTextField(prompt,{prompt=it},Modifier.weight(1f),singleLine=true,textStyle=MaterialTheme.typography.bodyMedium.copy(color=White,fontSize=13.sp),decorationBox={inner->Box{if(prompt.isEmpty())Text("Ask Orion anything…",fontSize=13.sp,color=Muted);inner()}});Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF333333)).clickable{keyboard?.hide()},contentAlignment=Alignment.Center){OrionIcon("wave",Modifier.size(18.dp),White)}} }
            IconButtonCircle("mic"){ }
        }
        Text("Orion can be wrong. Analysis is not a guarantee. Paper mode · live actions disabled.",fontSize=9.sp,color=Dim,textAlign=TextAlign.Center,modifier=Modifier.padding(top=9.dp,bottom=4.dp))
    }
}
@Composable private fun AnimatedOrb(){val t= rememberInfiniteTransition(label="orb");val bob by t.animateFloat(-5f,5f,infiniteRepeatable(tween(2800,easing=FastOutSlowInEasing),RepeatMode.Reverse),label="bob");val spin by t.animateFloat(-12f,12f,infiniteRepeatable(tween(6500,easing=FastOutSlowInEasing),RepeatMode.Reverse),label="spin");Box(Modifier.padding(bottom=25.dp).size(128.dp).scale(1.0f).rotate(spin).background(Brush.radialGradient(listOf(Color(0xFFBDBDBD),Color(0xFF555555),Color(0xFF121212),Black)),CircleShape).border(1.dp,Color(0xFF777777),CircleShape),contentAlignment=Alignment.Center){Box(Modifier.fillMaxSize().padding(12.dp).border(1.dp,Color(0xFFAAAAAA).copy(alpha=.55f),CircleShape));Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(16.dp),modifier=Modifier.offset(y=bob.dp)){Box(Modifier.size(9.dp,18.dp).clip(CircleShape).background(Color.White.copy(alpha=.9f)));Box(Modifier.size(9.dp,18.dp).clip(CircleShape).background(Color.White.copy(alpha=.9f)))}}
}
@Composable private fun Suggestion(text:String,onClick:()->Unit){Surface(color=Color(0xFF1D1D1D),shape=CircleShape,border=BorderStroke(1.dp,Line),modifier=Modifier.clickable(onClick=onClick)){Text(text,fontSize=10.sp,color=Soft,modifier=Modifier.padding(horizontal=13.dp,vertical=10.dp))}}

@Composable private fun PageFrame(kicker:String,title:String,subtitle:String,content:@Composable ColumnScope.()->Unit){LazyColumn(Modifier.fillMaxSize().padding(horizontal=if(androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp>=700) 34.dp else 15.dp),contentPadding= androidx.compose.foundation.layout.PaddingValues(top=18.dp,bottom=35.dp),verticalArrangement=Arrangement.spacedBy(11.dp),horizontalAlignment=Alignment.CenterHorizontally){item{Column(Modifier.padding(bottom=7.dp)){Text(kicker.uppercase(),fontSize=9.sp,color=Muted,letterSpacing=1.5.sp);Text(title,fontSize=25.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(top=6.dp));Text(subtitle,fontSize=11.sp,color=Muted,modifier=Modifier.padding(top=4.dp))}};item{Column(Modifier.widthIn(max=1050.dp),verticalArrangement=Arrangement.spacedBy(11.dp),content=content)}}}
@Composable private fun StatCard(label:String,value:String,sub:String){Surface(color=Surface,shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,Line)){Column(Modifier.fillMaxWidth().padding(13.dp)){Text(label.uppercase(),fontSize=9.sp,color=Muted,letterSpacing=.8.sp);Text(value,fontSize=22.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(top=9.dp,bottom=3.dp));Text(sub,fontSize=9.sp,color=Muted)}}}
@Composable private fun StatGrid(items:List<Triple<String,String,String>>){val tablet=androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp>=700;val columns=if(tablet)3 else 2;items.chunked(columns).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)){row.forEach{Column(Modifier.weight(1f)){StatCard(it.first,it.second,it.third)}};repeat(columns-row.size){Spacer(Modifier.weight(1f))}}}}
@Composable private fun Panel(title:String,content:@Composable ColumnScope.()->Unit){Surface(color=Surface,shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,Line)){Column(Modifier.fillMaxWidth().padding(14.dp)){Text(title,fontSize=12.sp,fontWeight=FontWeight.SemiBold);Spacer(Modifier.height(10.dp));content()}}}
@Composable private fun DataRow(left:String,right:String,detail:String?=null){Row(Modifier.fillMaxWidth().padding(vertical=9.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(left,fontSize=10.sp,color=Soft);if(detail!=null)Text(detail,fontSize=9.sp,color=Muted,modifier=Modifier.padding(top=3.dp))};Text(right,fontSize=10.sp,color=White,fontWeight=FontWeight.Medium)};Divider(color=Color(0xFF272727))}
@Composable private fun DeskScreen()=PageFrame("Performance / outcomes","Trading desk","Clear view of decisions, exposure and results · illustrative sample data.") { StatGrid(listOf(Triple("Paper return","+3.2%","30 days · after fees"),Triple("Win rate","56%","10 winners · 18 trades"),Triple("Max drawdown","−2.1%","Within sample cap"),Triple("Risk / trade","0.5%","Daily loss guard active")));Panel("Equity curve · simulated") { MiniChart();DataRow("Strategy version","Trend-follow v0.1") };Panel("Risk snapshot · paper mode"){DataRow("Open paper positions","3 / 5");DataRow("Daily loss used","12%");DataRow("Options exposure","Low");DataRow("Live orders","Disabled")};Panel("Decision journal · sample"){DataRow("BTC/USDT · breakout watch","Waited for volume","Not entered · 09:42");DataRow("ETH/USDT · trend pullback","Paper long","+0.8R · yesterday");DataRow("BTC call · 27 Nov","Skipped · IV elevated","No position · 07 Nov")} }
@Composable private fun StrategiesScreen()=PageFrame("Rules / tests / versions","Strategy studio","Orion can suggest edits; you review and approve every strategy change.") {Panel("Your strategies · paper only"){DataRow("Trend-follow · v0.1","PAPER TESTING","BTC, ETH · 4H · EMA + volume");DataRow("Range reversal · draft","NOT RUNNING","BTC · 1H · waiting for review")};Panel("Rule preview · trend-follow v0.1"){DataRow("1 · Identify trend above 50 EMA","Required");DataRow("2 · Wait for pullback to 20 EMA","Required");DataRow("3 · Confirm candle close + volume","Required");DataRow("4 · Maximum risk per position","0.5%")};Panel("Learning loop"){DataRow("Chart examples","You confirm Orion’s labels");DataRow("Outcome review","Include fees and market regime");DataRow("Strategy updates","Versioned · approval required")} }
@Composable private fun OptionsScreen()=PageFrame("Bybit / derivatives","Options lab","Volatility, payoff and risk exploration · values are illustrative.") {StatGrid(listOf(Triple("BTC 30d IV","48.2%","+1.4 vol pts · sample"),Triple("Contract","70k Call","27 Nov 2026"),Triple("Delta / gamma","0.41","0.00012"),Triple("Theta / vega","−$18 / $42","Per contract · sample")));Panel("Payoff preview · long call"){MiniChart();DataRow("Maximum loss","Premium paid + fees");DataRow("Maximum gain","Uncapped above strike");DataRow("Time decay","Negative · accelerates");Text("Break-even depends on strike, premium, fees and venue rules. Not a trade recommendation.",fontSize=9.sp,color=Muted,modifier=Modifier.padding(top=8.dp))};Panel("Market context"){DataRow("Underlying","BTC · $68,420");DataRow("Mark / implied vol","$1,284 · 48.2%");DataRow("Max loss reminder","Premium at risk: 100% + fees")} }
@Composable private fun WalletScreen(onCreate:()->Unit)=PageFrame("On-chain / self-custody","Orion wallet","Track public addresses. Keep signing keys protected on your device.") {Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)){Button(onClick=onCreate,colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFEAEAEA),contentColor=Black)){Text("Create wallet",fontSize=11.sp)};TextButton(onClick=onCreate){Text("Track address",color=Soft,fontSize=11.sp)}};Panel("Wallet overview · demo"){Text("$8,460.21",fontSize=25.sp,fontWeight=FontWeight.SemiBold);Text("Ethereum · sample balance · not connected",fontSize=9.sp,color=Muted,modifier=Modifier.padding(top=4.dp));Text("0x71C7 9A20 4F3D 8E… 3b2A",fontSize=10.sp,color=Soft,modifier=Modifier.padding(top=13.dp));DataRow("Network","Ethereum · testnet concept");DataRow("Signing","Disabled")};Panel("Assets · illustrative"){DataRow("ETH","1.82 · $5,624.80");DataRow("USDC","2,100 · $2,100.00");DataRow("WETH","0.19 · $587.30");DataRow("Other","$148.11")};Panel("Safety boundary"){DataRow("Private keys","Device-side only");DataRow("Recovery phrase","Never paste into chat");DataRow("Transactions","Preview + explicit approval")} }
@Composable private fun ResearchScreen()=PageFrame("Market context / sources","Research & signals","Evidence first: source, timestamp and uncertainty should always be visible.") {Panel("Orion market brief · sample"){DataRow("BTC · price structure","Constructive, unconfirmed","4H · volume below weekly mean");DataRow("Options · volatility","IV marked higher","Compare against realised vol");DataRow("Risk note","Spreads may widen","Stale data blocks proposals")};Panel("Signal log · proposals only"){DataRow("BTC/USDT · 4H","Momentum up · volume weak","Moderate · watch only");DataRow("ETH/USDT · 1D","Range-bound","Low · no setup");DataRow("BTC options","IV elevated vs range","Research only")};Panel("Coverage health"){DataRow("Bybit market data","Sample feed");DataRow("Wallet scan","Not connected");DataRow("External news","Not connected")} }
@Composable private fun SettingsScreen()=PageFrame("Preferences / permissions","Settings & risk","Safety controls stay independent of strategies and can veto proposals.") {Panel("Paper trading limits"){DataRow("Mode","PAPER · live orders off");DataRow("Maximum risk per trade","0.5%");DataRow("Daily loss stop","2.0%");DataRow("Maximum open positions","5");DataRow("Leverage","1× · simulation")};Panel("Hard stops · risk veto"){DataRow("Block if data stale","ON");DataRow("Require order preview","ON");DataRow("Approval for every action","ON");DataRow("Emergency stop","Available in live app")};Panel("Connections"){DataRow("Bybit","Not connected · read-only first");DataRow("On-chain address","Public tracking only")};Panel("Interface"){DataRow("Theme","Black / grey");DataRow("Motion","Respect system reduced-motion setting");DataRow("Chat language","English")} }
@Composable private fun MiniChart(){val transition= rememberInfiniteTransition(label="chart");val progress by transition.animateFloat(0f,1f,infiniteRepeatable(tween(2600,easing=FastOutSlowInEasing),RepeatMode.Restart),label="draw");androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(118.dp).clip(RoundedCornerShape(9.dp)).background(Color(0xFF171717)).padding(8.dp)){for(i in 1..3){val y=size.height*i/4;drawLine(Color.White.copy(alpha=.06f),Offset(0f,y),Offset(size.width,y),1f)};val pts=listOf(.82f,.72f,.76f,.59f,.64f,.48f,.55f,.37f,.42f,.24f,.31f,.14f);val p=Path();pts.forEachIndexed{idx,v->val x=size.width*idx/(pts.size-1);val y=size.height*v;if(idx==0)p.moveTo(x,y) else p.lineTo(x,y)};val visible=Path();val count=(pts.size*progress).toInt().coerceIn(1,pts.size);for(i in 0 until count){val x=size.width*i/(pts.size-1);val y=size.height*pts[i];if(i==0)visible.moveTo(x,y) else visible.lineTo(x,y)};drawPath(visible,Color(0xFFD0D0D0),style=Stroke(2.dp.toPx()))}}
