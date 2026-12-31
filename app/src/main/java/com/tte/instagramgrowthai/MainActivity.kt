package com.tte.instagramgrowthai

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private val Bg = Color(0xFF080A12)
private val Panel = Color(0xFF131725)
private val Panel2 = Color(0xFF1B2031)
private val Purple = Color(0xFF9B7BFF)
private val Pink = Color(0xFFFF6DB5)
private val Muted = Color(0xFF9AA3B8)
private val White = Color(0xFFF7F7FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GrowthApp() }
    }
}

@Composable
fun GrowthApp() {
    var tab by remember { mutableStateOf("Home") }
    var niche by remember { mutableStateOf("Filmmaking") }
    var topic by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("Hinglish") }
    var idea by remember { mutableStateOf("Your next breakthrough reel starts with one strong idea.") }
    var hook by remember { mutableStateOf("Ruko… iska ending tumne expect nahi kiya hoga.") }
    var caption by remember { mutableStateOf("Har frame ke peeche ek kahani hai. 🎬 Tumhara favourite moment kaunsa tha?") }
    var imagePrompt by remember { mutableStateOf("cinematic portrait of a young Indian filmmaker on a film set, moody lighting, teal and amber, premium editorial photography") }
    var imageQuality by remember { mutableStateOf("Fast") }
    var imageUrl by remember { mutableStateOf("") }
    var imageLoading by remember { mutableStateOf(false) }
    var views by remember { mutableStateOf("") }
    var likes by remember { mutableStateOf("") }
    var comments by remember { mutableStateOf("") }
    var saves by remember { mutableStateOf("") }
    var assistantQuestion by remember { mutableStateOf("") }
    var aiBusy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var assistantReply by remember { mutableStateOf("Namaste creator! Apna goal batao. Main ideas, scripts, hooks aur content strategy plan karne mein help karunga.") }

    val v = views.toDoubleOrNull() ?: 0.0
    val engagement = if (v > 0) (((likes.toDoubleOrNull() ?: 0.0) + (comments.toDoubleOrNull() ?: 0.0) + (saves.toDoubleOrNull() ?: 0.0)) / v) * 100 else 0.0

    MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Panel, primary = Purple, onBackground = White, onSurface = White)) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF10131E), tonalElevation = 0.dp) {
                    listOf("Home", "Create", "Image", "Insights", "AI Coach").forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = {
                                Icon(when (item) {
                                    "Home" -> Icons.Default.Home
                                    "Create" -> Icons.Default.AutoAwesome
                                    "Image" -> Icons.Default.Image
                                    "Insights" -> Icons.Default.BarChart
                                    else -> Icons.Default.Chat
                                }, contentDescription = item)
                            },
                            label = { Text(item, fontSize = 10.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Purple,
                                selectedTextColor = White,
                                indicatorColor = Color(0xFF30254B),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { pad ->
            Column(
                Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
            ) {
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(46.dp).clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(Purple, Pink))),
                        contentAlignment = Alignment.Center
                    ) { androidx.compose.foundation.Image(painter = painterResource(id = R.drawable.ic_growth_logo), contentDescription = "Instagram Growth AI logo", modifier = Modifier.fillMaxSize()) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("CREATOR OS  /  BETA", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                        Text("Growth AI Studio", color = White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Box(Modifier.clip(CircleShape).background(Color(0xFF182A25)).padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text("FREE", color = Color(0xFF83E0B2), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(20.dp))

                when (tab) {
                    "Home" -> {
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFF32245A), Color(0xFF171A2A), Color(0xFF24172D))))
                                .padding(22.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFE2D8FF), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(7.dp))
                                    Text("YOUR CREATOR ADVANTAGE", color = Color(0xFFE2D8FF), fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(12.dp))
                                Text("Create smarter.\nGrow with intention.", fontSize = 31.sp, lineHeight = 35.sp, fontWeight = FontWeight.ExtraBold, color = White)
                                Spacer(Modifier.height(10.dp))
                                Text("Your ideas, visual concepts and reel strategy—all in one creative workspace.", color = Color(0xFFD2CEE2), fontSize = 13.sp, lineHeight = 20.sp)
                                Spacer(Modifier.height(18.dp))
                                Button(onClick = { tab = "Create" }, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                                    Text("Build my next reel", color = Color.White, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard("5", "CREATOR TOOLS", Modifier.weight(1f), "✦")
                            StatCard("AI", "IMAGE STUDIO", Modifier.weight(1f), "◈")
                            StatCard("0₹", "STARTING COST", Modifier.weight(1f), "↗")
                        }
                        Spacer(Modifier.height(24.dp))
                        SectionTitle("Your creative toolkit", "Pick a tool and start building.")
                        ToolCard("✦", "Idea & Hook Lab", "Reel concepts, hooks, captions and script structure", "Open creator tools") { tab = "Create" }
                        ToolCard("▧", "AI Image Studio", "Generate visual concepts, posters and thumbnail ideas", "Create an image") { tab = "Image" }
                        ToolCard("↗", "Performance insights", "Estimate engagement from your reel numbers", "Open analytics") { tab = "Insights" }
                        ToolCard("✺", "Hindi AI Coach", "Content strategy, storytelling and creator advice", "Ask a question") { tab = "AI Coach" }
                        Spacer(Modifier.height(10.dp))
                        Text("Note: real Instagram analytics are not connected. Image generation needs internet and depends on the free provider's availability.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                    "Create" -> {
                        SectionTitle("Idea & Hook Lab", "Turn a topic into a reel plan.")
                        FieldLabel("YOUR CONTENT NICHE")
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Filmmaking", "Comedy", "Lifestyle", "Fitness", "Education", "Travel").forEach { n ->
                                FilterChip(selected = niche == n, onClick = { niche = n }, label = { Text(n) })
                            }
                        }
                        FieldLabel("WHAT IS YOUR REEL ABOUT?")
                        OutlinedTextField(value = topic, onValueChange = { topic = it }, placeholder = { Text("e.g. making a short film alone") }, modifier = Modifier.fillMaxWidth(), minLines = 2, shape = RoundedCornerShape(16.dp), colors = fieldColors())
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = {
                            val t = topic.ifBlank { "my creator journey" }
                            idea = when (niche) {
                                "Filmmaking" -> "REEL CONCEPT: “$t”\n\nOPEN (0–2s): Show the most cinematic final shot first.\nBUILD (2–10s): Reveal the setup, gear limitation or mistake.\nPAYOFF (10–20s): Match-cut into the final shot.\nCTA: “Which shot should I try next?”"
                                "Comedy" -> "REEL CONCEPT: “$t”\n\nHOOK: Start with a painfully relatable problem.\nESCALATION: Make each attempt worse with quick cuts.\nTWIST: Reveal an unexpected visual punchline.\nCTA: Tag the friend who does this."
                                "Fitness" -> "REEL CONCEPT: “$t”\n\nHOOK: Show the goal or a progress comparison.\nPROCESS: 3 quick honest moments.\nVALUE: One lesson you learned.\nCTA: Ask viewers about their own progress."
                                "Travel" -> "REEL CONCEPT: “$t”\n\nHOOK: Lead with the best view.\nJOURNEY: 3 short sensory moments.\nREVEAL: A hidden spot, cost or surprise.\nCTA: Save this for your next trip."
                                else -> "REEL CONCEPT: “$t”\n\nHOOK: Ask a surprising question.\nVALUE: Explain one useful point in 3 steps.\nPAYOFF: End with a memorable example.\nCTA: Ask viewers what they want next."
                            }
                            hook = if (language == "English") "I tried $t. The ending changed everything." else "Maine $t try kiya… lekin ending ne sab badal diya!"
                            caption = if (language == "English") "Small ideas. Big stories. 🎬 What would you try next? Save this for later." else "Chhote ideas, badi kahaniyan. 🎬 Tum kya try karoge? Save kar lo aur apna idea comment karo."
                            scope.launch {
                                aiBusy = true
                                try {
                                    val prompt = "You are a brilliant Instagram Reels creative director. Create a detailed, original, practical reel blueprint for niche=$niche, topic=$t, language=$language. Include a 0-2 second visual hook, beat-by-beat timeline, shot list, edit/sound design, emotional payoff, CTA, 3 alternative hooks, caption and 8 relevant hashtags. Be specific, not generic. Keep it creator-friendly and affordable. Format cleanly."
                                    val result = askFreeAi(prompt)
                                    idea = result
                                    hook = result.substringAfter("HOOK:", result).take(220)
                                    caption = result.substringAfter("CAPTION:", "Use the caption and CTA suggested in the blueprint above.")
                                } catch (e: Exception) {
                                    idea += "\\n\\nCloud AI unavailable right now. The offline starter plan is still usable; try again later."
                                } finally { aiBusy = false }
                            }
                        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Generate reel plan")
                        }
                        Spacer(Modifier.height(18.dp))
                        ResultCard("REEL BLUEPRINT", idea)
                        FieldLabel("OUTPUT LANGUAGE")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = language == "Hinglish", onClick = { language = "Hinglish" }, label = { Text("Hindi + English") })
                            FilterChip(selected = language == "English", onClick = { language = "English" }, label = { Text("English") })
                        }
                        ResultCard("OPENING HOOK", hook)
                        ResultCard("CAPTION + CTA", caption)
                        OutlinedButton(onClick = { tab = "Image"; imagePrompt = "cinematic Instagram reel cover about " + topic.ifBlank { "a creator's journey" } + ", dramatic lighting, premium film poster, no text" }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Default.Image, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Make a matching visual")
                        }
                    }
                    "Image" -> {
                        SectionTitle("AI Image Studio", "Create visual concepts for posters, covers and thumbnails.")
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Panel2).padding(16.dp)) {
                            Column {
                                Text("PROMPT", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = imagePrompt, onValueChange = { imagePrompt = it }, modifier = Modifier.fillMaxWidth(), minLines = 4, placeholder = { Text("Describe the image you want…") }, shape = RoundedCornerShape(14.dp), colors = fieldColors())
                                Spacer(Modifier.height(12.dp))
                                Text("GENERATION SPEED", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = imageQuality == "Fast", onClick = { imageQuality = "Fast" }, label = { Text("Fast · 768px") })
                                    FilterChip(selected = imageQuality == "HD", onClick = { imageQuality = "HD" }, label = { Text("HD · 1024px") })
                                }
                                Spacer(Modifier.height(10.dp))
                                Text("STYLE PRESETS", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                                Spacer(Modifier.height(8.dp))
                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Cinematic", "Anime", "Photoreal", "Film poster", "Dark mystery").forEach { style ->
                                        AssistChip(onClick = {
                                            imagePrompt = when (style) {
                                                "Cinematic" -> "cinematic composition, anamorphic lens, atmospheric lighting, " + imagePrompt
                                                "Anime" -> "high quality anime illustration, expressive composition, " + imagePrompt
                                                "Photoreal" -> "photorealistic photography, natural skin texture, " + imagePrompt
                                                "Film poster" -> "premium cinematic film poster composition, dramatic key art, no text, " + imagePrompt
                                                else -> "dark mystery atmosphere, deep shadows, volumetric light, " + imagePrompt
                                            }
                                        }, label = { Text(style) })
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        val p = imagePrompt.trim()
                                        if (p.isNotBlank()) {
                                            imageLoading = true
                                            val width = if (imageQuality == "HD") 1024 else 768
                                            val height = 1024
                                            val enhancedPrompt = p + ", professional image composition, coherent anatomy, detailed textures, cinematic lighting, high quality, no watermark"
                                            imageUrl = "https://image.pollinations.ai/prompt/" + Uri.encode(enhancedPrompt) + "?width=" + width + "&height=" + height + "&model=flux&nologo=true&seed=" + System.currentTimeMillis().toString().takeLast(6)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(15.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Purple)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Generate image · Free provider")
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        if (imageUrl.isNotBlank()) {
                            Text("YOUR GENERATION", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = "AI generated image",
                                modifier = Modifier.fillMaxWidth().heightIn(min = 260.dp, max = 500.dp).clip(RoundedCornerShape(22.dp)),
                                onLoading = { imageLoading = true },
                                onSuccess = { imageLoading = false },
                                onError = { imageLoading = false }
                            )
                            if (imageLoading) {
                                Spacer(Modifier.height(12.dp))
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Purple)
                                Text("Generating/loading image… free service can take a little while.", color = Muted, fontSize = 12.sp)
                            } else {
                                Spacer(Modifier.height(10.dp))
                                Text("If the image fails to load, try again or shorten the prompt. Provider availability may vary.", color = Muted, fontSize = 11.sp)
                                OutlinedButton(onClick = { imageUrl = ""; imageLoading = false }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                    Icon(Icons.Default.Refresh, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Clear and create another")
                                }
                            }
                        } else {
                            Box(Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xFF24203B), Panel))), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Image, contentDescription = null, tint = Purple, modifier = Modifier.size(42.dp))
                                    Spacer(Modifier.height(10.dp))
                                    Text("Your next visual starts here", fontWeight = FontWeight.Bold)
                                    Text("Describe it above and generate", color = Muted, fontSize = 12.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Free online image endpoint; requires internet. No unlimited quota or uptime guarantee. Avoid entering private or sensitive information in prompts.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                    "Image" -> {
                        SectionTitle("AI Image Studio", "Create poster concepts, reel thumbnails and cinematic visuals.")
                        Text("Describe the image", color = Muted, fontSize = 12.sp)
                        OutlinedTextField(
                            value = imagePrompt,
                            onValueChange = { imagePrompt = it },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            placeholder = { Text("Describe the image you want…") },
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors()
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("GENERATION SPEED", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = imageQuality == "Fast", onClick = { imageQuality = "Fast" }, label = { Text("Fast · 768px") })
                            FilterChip(selected = imageQuality == "HD", onClick = { imageQuality = "HD" }, label = { Text("HD · 1024px") })
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val prompt = imagePrompt.trim()
                                if (prompt.isNotBlank()) {
                                    imageLoading = true
                                    val dimension = if (imageQuality == "HD") 1024 else 768
                                    val enhancedPrompt = prompt + ", premium cinematic composition, detailed lighting, realistic textures, coherent anatomy, high quality, no text, no watermark"
                                    imageUrl = "https://image.pollinations.ai/prompt/" + Uri.encode(enhancedPrompt) + "?width=" + dimension + "&height=" + dimension + "&model=flux&nologo=true&seed=" + System.currentTimeMillis()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = imagePrompt.isNotBlank(),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Purple)
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Generate image")
                        }
                        Spacer(Modifier.height(16.dp))
                        if (imageUrl.isNotBlank()) {
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = "AI generated image",
                                modifier = Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(22.dp)),
                                onLoading = { imageLoading = true },
                                onSuccess = { imageLoading = false },
                                onError = { imageLoading = false }
                            )
                            if (imageLoading) {
                                Spacer(Modifier.height(10.dp))
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Purple)
                                Text("Generating/loading image…", color = Muted, fontSize = 12.sp)
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(onClick = { tab = "Create"; topic = "Create a reel inspired by this visual: " + imagePrompt }) {
                                Text("Build a reel around this visual")
                            }
                        } else {
                            ResultCard("IMAGE PROMPT TIP", "For stronger visuals, describe subject + location + lighting + camera angle + mood + aspect ratio. Example: cinematic psychological thriller poster, lone silhouette on a bed, stark white room, deep shadows, minimalist composition.")
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Free third-party image endpoint; availability, speed and usage limits may change. Generated images require internet. Avoid including private information in prompts.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                    "Insights" -> {
                        SectionTitle("Reel insights", "Enter your metrics for a quick engagement estimate.")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricMini("VIEWS", views.ifBlank { "—" }, Modifier.weight(1f))
                            MetricMini("LIKES", likes.ifBlank { "—" }, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(10.dp))
                        MetricField("Views", views) { views = it }
                        MetricField("Likes", likes) { likes = it }
                        MetricField("Comments", comments) { comments = it }
                        MetricField("Saves", saves) { saves = it }
                        Spacer(Modifier.height(14.dp))
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xFF30234D), Panel))).padding(20.dp)) {
                            Column {
                                Text("ESTIMATED ENGAGEMENT RATE", color = Color(0xFFD5C8FF), fontSize = 10.sp, letterSpacing = 1.3.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text(String.format("%.2f%%", engagement), fontSize = 38.sp, fontWeight = FontWeight.ExtraBold)
                                Text("(Likes + comments + saves) ÷ views × 100", color = Muted, fontSize = 12.sp)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        ResultCard("NEXT STEP", when {
                            v <= 0 -> "Enter your reel's views and interactions to calculate the rate."
                            engagement < 2 -> "Test a clearer opening, tighter edit and a more specific audience question. Compare several reels before judging."
                            engagement < 5 -> "Look for the moment viewers respond to most. Try a stronger opening and give people a reason to save or share."
                            else -> "Promising interaction on this sample. Repeat the topic/style in a new way and compare watch time too."
                        })
                        Text("Manual estimates only. Instagram account connection, watch time and reach data are not integrated.", color = Muted, fontSize = 11.sp)
                    }
                    else -> {
                        SectionTitle("Hindi AI Coach", "A creator companion for ideas, storytelling and growth.")
                        ResultCard("COACH SAYS", assistantReply)
                        OutlinedTextField(value = assistantQuestion, onValueChange = { assistantQuestion = it }, placeholder = { Text("e.g. meri reel ke first 3 seconds improve karo") }, modifier = Modifier.fillMaxWidth(), minLines = 3, shape = RoundedCornerShape(16.dp), colors = fieldColors())
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = {
                            val question = assistantQuestion.trim()
                            if (question.isNotBlank()) scope.launch {
                                aiBusy = true
                                try {
                                    assistantReply = askFreeAi("You are Instagram Growth AI, a high-quality Hindi/Hinglish creator strategist, short-film writer and reel analyst. Answer in practical Hinglish unless asked otherwise. Give tailored, immediately usable steps, strong examples, hook options, shot/edit suggestions and a short action plan. Avoid generic filler, explain assumptions, never promise virality, and keep answers easy to scan. User asks: " + question)
                                } catch (e: Exception) {
                                    assistantReply = "Free cloud AI is temporarily unavailable. Check your internet and try again. Tip: start with a clear goal, a strong first 2 seconds, a visible payoff, and a relevant CTA."
                                } finally { aiBusy = false }
                            }
                        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                            Icon(Icons.Default.Chat, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (aiBusy) "Thinking…" else "Ask powerful AI coach")
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("Cloud AI uses a free third-party endpoint when available. It may be slow, change limits or go offline; this is not unlimited guaranteed service. Voice input/output is not included yet.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text("GROW WITH CREATIVITY  •  CREATOR STUDIO", color = Color(0xFF636C81), fontSize = 10.sp, letterSpacing = 1.2.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable private fun SectionTitle(title: String, subtitle: String) {
    Text(title, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = White)
    Spacer(Modifier.height(5.dp))
    Text(subtitle, color = Muted, fontSize = 13.sp, lineHeight = 18.sp)
    Spacer(Modifier.height(18.dp))
}
@Composable private fun FieldLabel(text: String) {
    Spacer(Modifier.height(8.dp))
    Text(text, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
    Spacer(Modifier.height(7.dp))
}
@Composable private fun ResultCard(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = 13.dp).clip(RoundedCornerShape(18.dp)).background(Panel).padding(16.dp)) {
        Text(title, color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        Spacer(Modifier.height(8.dp))
        Text(body, fontSize = 14.sp, lineHeight = 21.sp, color = White)
    }
}
@Composable private fun ToolCard(symbol: String, title: String, description: String, action: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp), shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF28213F)), contentAlignment = Alignment.Center) {
                Text(symbol, color = Purple, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Text(description, color = Muted, fontSize = 11.sp, lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(7.dp))
                Text(action + "  →", color = Color(0xFFC9B9FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
@Composable private fun StatCard(value: String, label: String, modifier: Modifier, symbol: String) {
    Column(modifier.clip(RoundedCornerShape(17.dp)).background(Panel).padding(12.dp)) {
        Text(symbol, color = Purple, fontSize = 14.sp)
        Spacer(Modifier.height(7.dp))
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(3.dp))
        Text(label, color = Muted, fontSize = 8.sp, letterSpacing = 0.5.sp)
    }
}
@Composable private fun MetricMini(label: String, value: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(Panel).padding(14.dp)) {
        Text(label, color = Muted, fontSize = 10.sp, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(5.dp))
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold)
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

private suspend fun askFreeAi(prompt: String): String = withContext(Dispatchers.IO) {
    val url = URL("https://text.pollinations.ai/" + Uri.encode(prompt) + "?model=openai&seed=42")
    val connection = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 15000
        readTimeout = 60000
        setRequestProperty("Accept", "text/plain")
        setRequestProperty("User-Agent", "InstagramGrowthAI/1.1 Android")
    }
    try {
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty().trim()
        if (code !in 200..299 || body.isBlank()) throw IllegalStateException("Free AI provider returned HTTP $code")
        body.take(12000)
    } finally { connection.disconnect() }
}
