package com.tte.instagramgrowthai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090B12)
private val Panel = Color(0xFF151925)
private val Purple = Color(0xFF9A7BFF)
private val Muted = Color(0xFF9BA3B7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GrowthApp() }
    }
}

@Composable
fun GrowthApp() {
    var tab by remember { mutableStateOf("Ideas") }
    var niche by remember { mutableStateOf("Filmmaking") }
    var language by remember { mutableStateOf("Hindi + English") }
    var topic by remember { mutableStateOf("") }
    var idea by remember { mutableStateOf("Your next reel idea will appear here.") }
    var hook by remember { mutableStateOf("Stop scrolling—this changes everything…") }
    var caption by remember { mutableStateOf("A story worth watching till the end. 🎬") }
    var views by remember { mutableStateOf("") }
    var likes by remember { mutableStateOf("") }
    var comments by remember { mutableStateOf("") }
    var saves by remember { mutableStateOf("") }
    var assistant by remember { mutableStateOf("") }
    var reply by remember { mutableStateOf("Namaste creator! Apna goal batao—main ideas, hooks aur content planning mein help karunga.") }
    val rate = if ((views.toDoubleOrNull() ?: 0.0) > 0) (((likes.toDoubleOrNull() ?: 0.0) + (comments.toDoubleOrNull() ?: 0.0) + (saves.toDoubleOrNull() ?: 0.0)) / (views.toDoubleOrNull()!!)) * 100 else 0.0

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Purple,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Color(0xFF10131D)) {
                listOf("Ideas", "Hooks", "Tracker", "Assistant").forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = { Icon(when(item) {
                            "Ideas" -> Icons.Default.Lightbulb
                            "Hooks" -> Icons.Default.AutoAwesome
                            "Tracker" -> Icons.Default.BarChart
                            else -> Icons.Default.Chat
                        }, contentDescription = item) },
                        label = { Text(item) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, indicatorColor = Color(0xFF29213F), selectedTextColor = Color.White, unselectedTextColor = Muted)
                    )
                }
            }
        }) { pad ->
            Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Brush.linearGradient(listOf(Purple, Color(0xFFEC65B8))), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Movie, contentDescription = null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("CREATOR STUDIO", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                        Text("Instagram Growth AI", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(22.dp))
                Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF292044), Color(0xFF151925))), RoundedCornerShape(24.dp)).padding(20.dp)) {
                    Column {
                        Text("GROW WITH A PLAN", color = Color(0xFFD3C8FF), fontSize = 11.sp, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Make every reel\\ncount. ✨", fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 34.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Ideas, scroll-stopping hooks and simple performance insights—in one creator workspace.", color = Color(0xFFD0CCDE), fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.height(22.dp))
                when(tab) {
                    "Ideas" -> {
                        SectionTitle("AI content ideas", "Personalise an idea for your next post.")
                        FieldLabel("YOUR NICHE")
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Filmmaking", "Comedy", "Lifestyle", "Fitness", "Education").forEach { n ->
                                FilterChip(selected = niche == n, onClick = { niche = n }, label = { Text(n) })
                            }
                        }
                        FieldLabel("TOPIC (OPTIONAL)")
                        OutlinedTextField(value = topic, onValueChange = { topic = it }, placeholder = { Text("e.g. shooting a film alone") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = fieldColors())
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = {
                            val t = topic.ifBlank { "my creator journey" }
                            idea = when(niche) {
                                "Filmmaking" -> "“$t” — open with a striking cinematic shot, show the behind-the-scenes problem, then reveal the final shot in the last 3 seconds."
                                "Comedy" -> "“$t” — set up a relatable problem, escalate it with 2 quick cuts, then end on an unexpected visual punchline."
                                "Lifestyle" -> "“$t” — show the before, 3 small moments from the process, and a satisfying after shot."
                                "Fitness" -> "“$t” — start with your goal, show one honest struggle, then share a simple lesson and progress update."
                                else -> "“$t” — ask a surprising question, explain it in 3 short steps, and finish with one memorable takeaway."
                            }
                        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("✦  Generate an idea") }
                        Spacer(Modifier.height(14.dp))
                        ResultCard("YOUR NEXT REEL", idea)
                        Text("Tip: this starter version generates ideas on-device; it doesn't connect to a live AI service yet.", color = Muted, fontSize = 11.sp)
                    }
                    "Hooks" -> {
                        SectionTitle("Hooks & captions", "Give viewers a reason to stay.")
                        FieldLabel("CONTENT LANGUAGE")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = language == "Hindi + English", onClick = { language = "Hindi + English" }, label = { Text("Hindi + English") })
                            FilterChip(selected = language == "English", onClick = { language = "English" }, label = { Text("English") })
                        }
                        Button(onClick = {
                            val t = topic.ifBlank { "this journey" }
                            if(language == "English") {
                                hook = "I tried $t—and the result surprised me."
                                caption = "Every frame has a story. Here's a little part of mine. 🎬 Save this for inspiration."
                            } else {
                                hook = "Maine $t try kiya… result socha bhi nahi tha!"
                                caption = "Har frame ke peeche ek kahani hai. 🎬 Aapka favourite part kaunsa tha? Comment karo."
                            }
                        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("Generate hook + caption") }
                        ResultCard("SCROLL-STOPPING HOOK", hook)
                        ResultCard("CAPTION", caption)
                        OutlinedButton(onClick = { tab = "Ideas" }, modifier = Modifier.fillMaxWidth()) { Text("Plan another reel") }
                    }
                    "Tracker" -> {
                        SectionTitle("Reel performance", "Enter your numbers to estimate engagement.")
                        MetricField("Views", views) { views = it }
                        MetricField("Likes", likes) { likes = it }
                        MetricField("Comments", comments) { comments = it }
                        MetricField("Saves", saves) { saves = it }
                        Spacer(Modifier.height(14.dp))
                        ResultCard("ENGAGEMENT RATE (EST.)", String.format("%.2f%%", rate) + "\n(Likes + comments + saves) ÷ views × 100")
                        Text("Manual tracker only. Instagram account/API is not connected, so metrics aren't imported automatically.", color = Muted, fontSize = 11.sp)
                    }
                    else -> {
                        SectionTitle("Hindi voice assistant", "Type your question to get a quick creator tip.")
                        ResultCard("ASSISTANT", reply)
                        OutlinedTextField(value = assistant, onValueChange = { assistant = it }, placeholder = { Text("Reel ko viral kaise banau?") }, modifier = Modifier.fillMaxWidth(), minLines = 2, shape = RoundedCornerShape(14.dp), colors = fieldColors())
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = {
                            val q = assistant.lowercase()
                            reply = when {
                                "time" in q || "kab" in q -> "Ek fixed time ko 2 hafton tak test karo. Audience Insights available ho to apne followers ke active hours dekho; timing se zyada retention important hai."
                                "viral" in q || "views" in q -> "Pehle 1–2 seconds mein clear visual hook do, dead pauses hatao, ek hi idea par focus rakho aur ending ko satisfying banao. Viral hone ki guarantee nahi hoti."
                                "caption" in q -> "Caption formula: curiosity line + one useful detail + simple question. 3–5 relevant hashtags se shuru karo; random hashtags mat bharo."
                                "idea" in q || "script" in q -> "Ek relatable problem chuno, uska visual setup banao, beech mein twist lao aur end mein payoff do. Ideas tab mein niche select karke shuru karo."
                                else -> "Hindi tip: ek reel mein ek clear idea rakho. Strong opening, clean audio, readable subtitles aur tight editing par focus karo. Apna niche aur goal detail mein likho."
                            }
                        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("Ask assistant  →") }
                        Text("Text assistant demo: no microphone, speech recognition or external AI connection in this version.", color = Muted, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text("MADE FOR CREATORS  •  VERSION 1.0", color = Color(0xFF60687A), fontSize = 10.sp, letterSpacing = 1.3.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable private fun SectionTitle(title: String, subtitle: String) {
    Text(title, fontSize = 23.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(5.dp))
    Text(subtitle, color = Muted, fontSize = 13.sp)
    Spacer(Modifier.height(18.dp))
}
@Composable private fun FieldLabel(text: String) {
    Spacer(Modifier.height(9.dp))
    Text(text, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
    Spacer(Modifier.height(7.dp))
}
@Composable private fun ResultCard(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp).background(Panel, RoundedCornerShape(18.dp)).padding(16.dp)) {
        Text(title, color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Spacer(Modifier.height(8.dp))
        Text(body, fontSize = 15.sp, lineHeight = 22.sp)
    }
}
@Composable private fun MetricField(label: String, value: String, onValue: (String) -> Unit) {
    FieldLabel(label.uppercase())
    OutlinedTextField(value = value, onValueChange = { onValue(it.filter(Char::isDigit).take(12)) }, placeholder = { Text("0") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors())
}
@Composable private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Purple, unfocusedBorderColor = Color(0xFF34394A),
    focusedLabelColor = Purple, cursorColor = Purple
)
