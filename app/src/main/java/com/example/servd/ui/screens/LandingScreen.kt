package com.example.servd.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.servd.ui.theme.MichelinRed
import com.example.servd.ui.theme.RankBronze
import com.example.servd.ui.theme.RankGold
import com.example.servd.ui.theme.RankSilver
import com.example.servd.ui.theme.ServdCard
import com.example.servd.ui.theme.ServdDark
import com.example.servd.ui.theme.ServdDarkAlt
import com.example.servd.ui.theme.ServdGold
import com.example.servd.ui.theme.ServdGoldBorder
import com.example.servd.ui.theme.ServdGoldLight
import com.example.servd.ui.theme.ServdGreen
import com.example.servd.ui.theme.ServdRed
import com.example.servd.ui.theme.ServdText
import com.example.servd.ui.theme.ServdTextDim
import kotlinx.coroutines.delay

// ── Content data (mirrors data.ts) ───────────────────────────────────────────
private data class Stat(val to: Int, val suffix: String, val label: String, val sub: String)
private data class Step(val num: Int, val title: String, val desc: String)
private data class Feature(val title: String, val tag: String, val desc: String)
private data class LBEntry(val rank: Int, val name: String, val role: String, val city: String, val score: String, val rating: String, val trend: String)
private data class Testimonial(val initials: String, val name: String, val role: String, val city: String, val quote: String, val score: String)

private val STATS = listOf(
    Stat(4200,  "+", "Professionals",    "Across 12 cities in 3 countries"),
    Stat(38000, "+", "Verified Reviews", "From real customers, AI-moderated"),
    Stat(847,   "",  "Partner Venues",   "Hotels, restaurants, bars"),
    Stat(60,    "s", "To Leave a Review","No customer app required")
)
private val STEPS_STAFF = listOf(
    Step(1, "Create Profile",   "Takes 2 minutes. Add photo, role, and venue."),
    Step(2, "Share Your QR",    "Customers scan at the table or bar — no app needed."),
    Step(3, "Collect Reviews",  "Verified in 60 seconds. Your score updates live.")
)
private val STEPS_RESTAURANT = listOf(
    Step(1, "Claim Your Venue", "Verify ownership in under 5 minutes."),
    Step(2, "Verify Staff",     "One click confirms employment — boosts review credibility."),
    Step(3, "See Performance",  "Real-time leaderboard of your entire team's ratings.")
)
private val FEATURES = listOf(
    Feature("Global Leaderboard",  "LIVE",      "City → country → world rankings, updated after every review."),
    Feature("Portable Reputation", "PERMANENT", "Your score follows you to every new job, forever."),
    Feature("Direct Digital Tips", "INSTANT",   "Cashless customers tip you directly via Stripe."),
    Feature("SERVD Score",         "VERIFIED",  "Anti-gaming formula — real data, impossible to fabricate."),
    Feature("Verified Employment", "TRUSTED",   "Past employers confirm your work history in one click."),
    Feature("AI Moderation",       "AI",        "Claude AI filters fake and abusive reviews automatically.")
)
private val LEADERBOARD = listOf(
    LBEntry(1, "Marc Solà",   "Head Waiter", "Barcelona", "94.2", "4.91", "↑"),
    LBEntry(2, "Sofia Reyes", "Bartender",   "Barcelona", "91.7", "4.88", "↑"),
    LBEntry(3, "Luca Ferri",  "Sommelier",   "Milan",     "89.4", "4.82", "→"),
    LBEntry(4, "Andrei P.",   "Sommelier",   "Barcelona", "88.1", "4.79", "↑"),
    LBEntry(5, "James K.",    "Bartender",   "London",    "86.3", "4.74", "↓")
)
private val TESTIMONIALS = listOf(
    Testimonial("M", "Miguel R.",  "Waiter",    "Barcelona", "My SERVD score got me hired without a single phone call. The venue could see 213 real reviews.", "92.1"),
    Testimonial("S", "Sofia V.",   "Bartender", "London",    "I received €340 in digital tips last month from customers who had no cash on them. Life-changing.", "89.4"),
    Testimonial("A", "Andrei P.",  "Sommelier", "Barcelona", "SERVD is the LinkedIn for hospitality — but with real proof. Anyone can claim experience; not everyone can prove it.", "91.0")
)
private val AVATAR_GRADIENTS = listOf(
    listOf(ServdGreen, Color(0xFF4A90E2)),
    listOf(ServdGold, ServdRed),
    listOf(Color(0xFF9B7FCF), Color(0xFF4A90E2))
)

// ══════════════════════════════════════════════════════════════════════════════
//  LANDING SCREEN
//  Uses LazyColumn — each section composable fires LaunchedEffect when it first
//  enters the viewport, giving scroll-triggered fade-up (same as whileInView).
// ══════════════════════════════════════════════════════════════════════════════
@Composable
fun LandingScreen(onEnter: () -> Unit) {
    val activity = LocalActivity.current
    // Hardware back on the entry screen → exit app
    BackHandler { activity?.finish() }

    Box(modifier = Modifier.fillMaxSize().background(ServdDark)) {
        AuroraGlow()   // animated drifting blobs — fixed behind all content
        GoldGrid()     // subtle gold crosshatch

        // Top radial gold vignette
        Box(Modifier.fillMaxSize().background(
            Brush.radialGradient(listOf(Color(0x12D4AF37), Color.Transparent), radius = 900f)
        ))

        LazyColumn(Modifier.fillMaxSize()) {
            item { HeroSection(onEnter) }
            item { CityMarqueeSection() }
            item { StatsSection() }
            item { HowItWorksSection() }
            item { FeaturesSection() }
            item { LeaderboardPreviewSection() }
            item { TestimonialsSection() }
            item { FinalCtaSection(onEnter = onEnter, onExit = { activity?.finish() }) }
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

// ── Shared helpers ─────────────────────────────────────────────────────────────

// FadeIn triggers when the composable is first rendered.
// Inside LazyColumn each item renders on scroll-into-view → natural whileInView.
@Composable
private fun FadeIn(delayMs: Int = 0, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { if (delayMs > 0) delay(delayMs.toLong()); visible = true }
    AnimatedVisibility(visible, modifier = modifier, enter = fadeIn(tween(550)) + slideInVertically(tween(550)) { it / 4 }) {
        content()
    }
}

@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, color = ServdGold, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold,
        letterSpacing = 2.sp, modifier = modifier.padding(bottom = 12.dp))
}

// Ease-out count-up: 0 → to over 1.6 s
@Composable
private fun countUp(to: Int): Int {
    var n by remember { mutableIntStateOf(0) }
    LaunchedEffect(to) {
        val frames = 100L
        for (i in 0..frames) {
            val p = i.toFloat() / frames
            n = (to * (1f - (1f - p) * (1f - p))).toInt()
            delay(16L)
        }
        n = to
    }
    return n
}

// ── Aurora background ─────────────────────────────────────────────────────────
@Composable
private fun AuroraGlow() {
    // Static gold/violet glow. Previously two infinite tweens redrew this full-screen Canvas every
    // frame, which janked the whole Home tab — the motion wasn't worth the cost, so it's now fixed.
    Canvas(Modifier.fillMaxSize()) {
        fun blob(cx: Float, cy: Float, r: Float, color: Color, alpha: Float) = drawCircle(
            brush = Brush.radialGradient(listOf(color.copy(alpha), Color.Transparent), Offset(cx, cy), r),
            radius = r, center = Offset(cx, cy)
        )
        blob(size.width * 0.25f, size.height * 0.15f, size.width * 0.65f, Color(0xFFD4AF37), 0.18f)
        blob(size.width * 0.50f, size.height * 0.45f, size.width * 0.75f, Color(0xFF9B7FCF), 0.07f)
        blob(size.width * 0.80f, size.height * 0.85f, size.width * 0.55f, Color(0xFFD4AF37), 0.12f)
    }
}

// ── Gold grid ──────────────────────────────────────────────────────────────────
@Composable
private fun GoldGrid() {
    Canvas(Modifier.fillMaxSize()) {
        val g = 56.dp.toPx(); val c = Color(0xFFD4AF37).copy(0.025f)
        var x = 0f; while (x <= size.width)  { drawLine(c, Offset(x, 0f), Offset(x, size.height)); x += g }
        var y = 0f; while (y <= size.height) { drawLine(c, Offset(0f, y), Offset(size.width, y));  y += g }
    }
}

// ── SERVD logo mark ───────────────────────────────────────────────────────────
@Composable
private fun ServdLogo() {
    val goldBrush = Brush.linearGradient(listOf(ServdGold, ServdGoldLight, ServdGold))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Brush.linearGradient(listOf(ServdGold, ServdGoldLight))),
            Alignment.Center
        ) {
            Text("S", color = Color.Black, fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp, fontFamily = FontFamily.Serif)
        }
        Spacer(Modifier.width(10.dp))
        Text("SERVD", style = TextStyle(brush = goldBrush, fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold, letterSpacing = 5.sp))
    }
}

// ════════════════════════════════════════════════════════════════════════════════
//  SECTION 1 — HERO
// ════════════════════════════════════════════════════════════════════════════════
@Composable
private fun HeroSection(onEnter: () -> Unit) {
    val pulse = rememberInfiniteTransition("dot")
    val dotA by pulse.animateFloat(1f, 0.3f, infiniteRepeatable(tween(1000), RepeatMode.Reverse), "da")
    val goldBrush = Brush.linearGradient(listOf(Color.White, Color(0xFFE8C84A), ServdGoldLight, ServdGold, Color.White))

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(56.dp))

        // Logo
        ServdLogo()

        Spacer(Modifier.height(28.dp))

        // Live status pill
        FadeIn {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(ServdGold.copy(0.08f))
                    .border(1.dp, ServdGold.copy(0.22f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(ServdGreen.copy(dotA)))
                Text("Live in Barcelona, Madrid & London · 4,200+ professionals",
                    color = ServdGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp)
            }
        }

        Spacer(Modifier.height(32.dp))

        // Headline — line 1 white, line 2 Michelin red, line 3 gold gradient
        FadeIn(100) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Every restaurant has a", color = ServdText, fontSize = 34.sp,
                    fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif,
                    lineHeight = 42.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Text("Michelin star.", color = MichelinRed, fontSize = 34.sp,
                    fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif,
                    lineHeight = 42.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Text("Now you do too.", modifier = Modifier.fillMaxWidth(),
                    style = TextStyle(brush = goldBrush, fontSize = 34.sp, fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif, lineHeight = 42.sp, textAlign = TextAlign.Center))
            }
        }

        Spacer(Modifier.height(32.dp))

        // CTAs
        FadeIn(250) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onEnter, colors = ButtonDefaults.buttonColors(containerColor = ServdGold),
                    shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().height(54.dp)) {
                    Text("Build Your Reputation Free →", color = Color.Black,
                        fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
                OutlinedButton(onClick = {}, border = BorderStroke(1.dp, Color.White.copy(0.18f)),
                    shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().height(54.dp)) {
                    Text("Add Your Venue", color = ServdText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Trust badges
        FadeIn(380) {
            Row(Modifier.fillMaxWidth(), Arrangement.Center) {
                listOf("Free forever", "No app", "2 min setup", "GDPR").forEachIndexed { i, b ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("✓", color = ServdGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(b, color = ServdTextDim, fontSize = 11.sp)
                    }
                    if (i < 3) Spacer(Modifier.width(12.dp))
                }
            }
        }

        Spacer(Modifier.height(52.dp))

        // Sofia Reyes preview card
        FadeIn(480) { HeroProfileCard() }
        Spacer(Modifier.height(72.dp))
    }
}

@Composable
private fun HeroProfileCard() {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(ServdCard)
        .border(1.dp, ServdGoldBorder, RoundedCornerShape(20.dp)).padding(24.dp)) {
        Column {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFF22D3A0), Color(0xFF4A90E2)))),
                    Alignment.Center) {
                    Text("S", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Sofia Reyes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Bartender · Barcelona", color = ServdTextDim, fontSize = 12.sp)
                }
                Box(Modifier.clip(RoundedCornerShape(20.dp)).background(ServdGreen.copy(0.12f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("✓ Verified", color = ServdGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(20.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(0.06f)))
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth()) {
                listOf(Triple("91.7","SERVD Score",true), Triple("4.88","Avg Rating",false), Triple("#2","Barcelona",false))
                    .forEachIndexed { i, (v, l, gold) ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(v, color = if (gold) ServdGold else Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(4.dp))
                            Text(l, color = ServdTextDim, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp, textAlign = TextAlign.Center)
                        }
                        if (i < 2) Box(Modifier.width(1.dp).height(44.dp).background(Color.White.copy(0.06f)))
                    }
            }
        }
    }
}

// ── City marquee (auto-scroll, left → right) ──────────────────────────────────
@Composable
private fun CityMarqueeSection() {
    val cities = "  Barcelona  ·  Madrid  ·  London  ·  Milan  ·  Paris  ·  New York  ·  Dubai  ·  Tokyo  ·  Sydney  ·  Singapore  ·  Amsterdam  ·  Berlin  ·  Lisbon  ·  Rome  ·  Athens  ·  Vienna  "
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(ServdGoldBorder.copy(0.4f)))
        Box(
            Modifier.fillMaxWidth()
                .background(ServdCard.copy(0.6f))
                .padding(vertical = 14.dp)
        ) {
            Text(
                text = cities,
                color = ServdTextDim,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp,
                modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE, velocity = 60.dp)
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(ServdGoldBorder.copy(0.4f)))
    }
}

// ════════════════════════════════════════════════════════════════════════════════
//  SECTION 2 — STATS
// ════════════════════════════════════════════════════════════════════════════════
@Composable
private fun StatsSection() {
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(0.05f)))
        Box(Modifier.fillMaxWidth().background(ServdDarkAlt.copy(0.9f))) {
            FadeIn {
                Column(Modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = 24.dp)) {
                    STATS.chunked(2).forEach { pair ->
                        Row(Modifier.fillMaxWidth()) {
                            pair.forEach { stat ->
                                val n = countUp(stat.to)
                                Column(modifier = Modifier.weight(1f).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$n${stat.suffix}", color = ServdGold, fontSize = 44.sp,
                                        fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                                    Spacer(Modifier.height(6.dp))
                                    Text(stat.label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                                        textAlign = TextAlign.Center)
                                    Spacer(Modifier.height(4.dp))
                                    Text(stat.sub, color = ServdTextDim, fontSize = 12.sp,
                                        textAlign = TextAlign.Center, lineHeight = 18.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(0.05f)))
    }
}

// ════════════════════════════════════════════════════════════════════════════════
//  SECTION 3 — HOW IT WORKS
// ════════════════════════════════════════════════════════════════════════════════
@Composable
private fun HowItWorksSection() {
    var activeTab by remember { mutableStateOf("staff") }
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 72.dp)) {
        FadeIn {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                SectionLabel("HOW IT WORKS")
                Text("Three steps. Zero friction.", color = Color.White, fontSize = 28.sp,
                    fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 28.dp))
                // Tab toggle
                Row(
                    Modifier.clip(RoundedCornerShape(12.dp)).background(ServdCard)
                        .border(1.dp, ServdGoldBorder, RoundedCornerShape(12.dp)).padding(4.dp)
                ) {
                    listOf("staff" to "For Staff", "restaurant" to "For Restaurants").forEach { (tab, label) ->
                        Box(
                            Modifier.clip(RoundedCornerShape(8.dp))
                                .background(if (activeTab == tab) ServdGold else Color.Transparent)
                                .clickable { activeTab = tab }
                                .padding(horizontal = 20.dp, vertical = 9.dp),
                            Alignment.Center
                        ) {
                            Text(label, color = if (activeTab == tab) Color.Black else ServdTextDim,
                                fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        AnimatedContent(
            targetState = if (activeTab == "staff") STEPS_STAFF else STEPS_RESTAURANT,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(150)) },
            label = "steps"
        ) { steps ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                steps.forEachIndexed { i, step -> FadeIn(i * 80) { StepCard(step) } }
            }
        }
    }
}

@Composable
private fun StepCard(step: Step) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(ServdCard)
        .border(1.dp, ServdGoldBorder, RoundedCornerShape(18.dp))) {
        Column {
            Box(Modifier.fillMaxWidth().height(2.dp).background(
                Brush.horizontalGradient(listOf(Color.Transparent, ServdGold, Color.Transparent))
            ))
            Column(Modifier.padding(24.dp)) {
                Text("STEP ${step.num}", color = ServdGold.copy(0.5f), fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 2.5.sp)
                Spacer(Modifier.height(8.dp))
                Text(step.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Text(step.desc, color = ServdTextDim, fontSize = 13.sp, lineHeight = 20.sp)
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════════
//  SECTION 4 — FEATURES GRID
// ════════════════════════════════════════════════════════════════════════════════
@Composable
private fun FeaturesSection() {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 72.dp)) {
        FadeIn {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                SectionLabel("EVERYTHING INCLUDED")
                Text("Six features. One reputation.", color = Color.White, fontSize = 28.sp,
                    fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                Text("Every tool you need to build a career that outlasts any single employer. Free.",
                    color = ServdTextDim, fontSize = 14.sp, textAlign = TextAlign.Center,
                    lineHeight = 22.sp, modifier = Modifier.padding(bottom = 28.dp))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FEATURES.chunked(2).forEachIndexed { row, pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEachIndexed { col, f ->
                        FadeIn((row * 2 + col) * 60, Modifier.weight(1f)) { FeatureCard(f) }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(f: Feature) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ServdCard)
            .border(1.dp, ServdGoldBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        // Gold top accent line
        Box(Modifier.fillMaxWidth().height(2.dp).background(
            Brush.horizontalGradient(listOf(ServdGold.copy(0.6f), ServdGoldLight.copy(0.3f), Color.Transparent))
        ))
        Spacer(Modifier.height(14.dp))
        Box(
            Modifier.clip(RoundedCornerShape(20.dp))
                .background(ServdGold.copy(0.12f))
                .border(1.dp, ServdGold.copy(0.25f), RoundedCornerShape(20.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(f.tag, color = ServdGold, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text(f.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp)
        Spacer(Modifier.height(8.dp))
        Text(f.desc, color = ServdTextDim, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

// ════════════════════════════════════════════════════════════════════════════════
//  SECTION 5 — LEADERBOARD PREVIEW
// ════════════════════════════════════════════════════════════════════════════════
@Composable
private fun LeaderboardPreviewSection() {
    Column(Modifier.fillMaxWidth().background(ServdDarkAlt.copy(0.85f))
        .padding(horizontal = 24.dp, vertical = 72.dp)) {
        FadeIn {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                SectionLabel("LIVE RANKINGS")
                Text("The competition is real.", color = Color.White, fontSize = 28.sp,
                    fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                Text("Real-time rankings across city, country, and globally. Every review moves you.",
                    color = ServdTextDim, fontSize = 14.sp, textAlign = TextAlign.Center,
                    lineHeight = 22.sp, modifier = Modifier.padding(bottom = 28.dp))
            }
        }
        FadeIn(100) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(ServdCard)
                .border(1.dp, ServdGoldBorder, RoundedCornerShape(20.dp))) {
                // Header
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
                    Text("#", color = ServdTextDim, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp, modifier = Modifier.width(36.dp))
                    Text("PROFESSIONAL", color = ServdTextDim, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp, modifier = Modifier.weight(1f))
                    Text("SCORE", color = ServdTextDim, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp, modifier = Modifier.width(52.dp))
                    Text("TREND", color = ServdTextDim, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp, textAlign = TextAlign.Center, modifier = Modifier.width(40.dp))
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(ServdGoldBorder))
                LEADERBOARD.forEachIndexed { i, entry ->
                    LBRow(entry)
                    if (i < LEADERBOARD.lastIndex)
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(0.04f)))
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(ServdGoldBorder))
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                    Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Showing Barcelona · Updated live", color = ServdTextDim, fontSize = 12.sp)
                    Text("View full rankings →", color = ServdGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LBRow(e: LBEntry) {
    val rankColor = when (e.rank) { 1 -> RankGold; 2 -> RankSilver; 3 -> RankBronze; else -> ServdTextDim }
    val trendColor = when (e.trend) { "↑" -> ServdGreen; "↓" -> ServdRed; else -> ServdTextDim }
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(e.rank.toString(), color = rankColor, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.width(36.dp))
        Column(Modifier.weight(1f)) {
            Text(e.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text("${e.role} · ${e.city}", color = ServdTextDim, fontSize = 11.sp)
        }
        Text(e.score, color = ServdGold, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.width(52.dp))
        Text(e.trend, color = trendColor, fontSize = 16.sp, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center, modifier = Modifier.width(40.dp))
    }
}

// ════════════════════════════════════════════════════════════════════════════════
//  SECTION 6 — TESTIMONIALS
// ════════════════════════════════════════════════════════════════════════════════
@Composable
private fun TestimonialsSection() {
    val pagerState = rememberPagerState(pageCount = { TESTIMONIALS.size })
    Column(Modifier.fillMaxWidth().padding(vertical = 72.dp)) {
        FadeIn {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                SectionLabel("REAL PEOPLE")
                Text("Words from the people who use it.", color = Color.White, fontSize = 28.sp,
                    fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp))
            }
        }
        FadeIn(100) {
            Column {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    pageSpacing = 12.dp
                ) { page ->
                    TestimonialCard(TESTIMONIALS[page], page)
                }
                Spacer(Modifier.height(20.dp))
                // Dot indicators
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(TESTIMONIALS.size) { i ->
                        val selected = pagerState.currentPage == i
                        Box(
                            Modifier
                                .padding(horizontal = 4.dp)
                                .size(if (selected) 8.dp else 5.dp)
                                .clip(CircleShape)
                                .background(if (selected) ServdGold else ServdTextDim.copy(0.35f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TestimonialCard(t: Testimonial, index: Int) {
    val grad = AVATAR_GRADIENTS[index % AVATAR_GRADIENTS.size]
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(ServdCard)
            .border(1.dp, ServdGoldBorder, RoundedCornerShape(18.dp)).padding(24.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) { repeat(5) { Text("★", color = ServdGold, fontSize = 13.sp) } }
        Spacer(Modifier.height(12.dp))
        Text("\"", color = ServdGold.copy(0.6f), fontSize = 48.sp, fontFamily = FontFamily.Serif, lineHeight = 40.sp)
        Text(t.quote, color = ServdText, fontSize = 13.sp, lineHeight = 22.sp,
            fontStyle = FontStyle.Italic, modifier = Modifier.padding(bottom = 20.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(0.05f)))
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(Brush.linearGradient(grad)), Alignment.Center) {
                Text(t.initials, color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(t.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("${t.role} · ${t.city}", color = ServdTextDim, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(t.score, color = ServdGold, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Text("SCORE", color = ServdTextDim, fontSize = 9.sp, letterSpacing = 1.sp)
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════════
//  SECTION 7 — FINAL CTA + EXIT
// ════════════════════════════════════════════════════════════════════════════════
@Composable
private fun FinalCtaSection(onEnter: () -> Unit, onExit: () -> Unit) {
    val ctaBrush = Brush.linearGradient(listOf(Color.White, ServdGold, ServdGoldLight))

    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        FadeIn {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color(0xFF101016))
                .border(1.dp, ServdGoldBorder, RoundedCornerShape(24.dp))) {
                // Radial glow inside card
                Box(Modifier.matchParentSize().background(
                    Brush.radialGradient(listOf(Color(0x18D4AF37), Color.Transparent), radius = 600f)
                ))
                Column(Modifier.fillMaxWidth()) {
                    // Gold top hairline
                    Box(Modifier.fillMaxWidth().height(3.dp).background(
                        Brush.horizontalGradient(listOf(Color.Transparent, ServdGold, ServdGoldLight, Color.Transparent))
                    ))
                    Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        // Live pill
                        Row(
                            Modifier.clip(RoundedCornerShape(999.dp)).background(ServdGold.copy(0.08f))
                                .border(1.dp, ServdGold.copy(0.22f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 16.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(ServdGreen))
                            Text("Join 4,200+ professionals in Barcelona, Madrid & London",
                                color = ServdGold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(24.dp))
                        SectionLabel("YOUR REPUTATION STARTS NOW")
                        Text("Build the reputation that\nfollows you everywhere.",
                            style = TextStyle(brush = ctaBrush, fontSize = 32.sp, fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif, lineHeight = 40.sp, textAlign = TextAlign.Center),
                            modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(16.dp))
                        Text("Free to join. No app to download. Your QR code goes live in under 2 minutes. Your reputation lasts a career.",
                            color = ServdTextDim, fontSize = 14.sp, textAlign = TextAlign.Center,
                            lineHeight = 22.sp, modifier = Modifier.padding(bottom = 32.dp))
                        Button(onClick = onEnter, colors = ButtonDefaults.buttonColors(containerColor = ServdGold),
                            shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().height(56.dp)) {
                            Text("Get Your SERVD Profile →", color = Color.Black,
                                fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(onClick = {}, border = BorderStroke(1.dp, Color.White.copy(0.15f)),
                            shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().height(52.dp)) {
                            Text("Join as a Venue", color = ServdText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                        Spacer(Modifier.height(24.dp))
                        Row(Modifier.fillMaxWidth(), Arrangement.Center) {
                            listOf("Free forever", "No app", "2 min setup", "GDPR").forEachIndexed { i, b ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("✓", color = ServdGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(b, color = ServdTextDim, fontSize = 11.sp)
                                }
                                if (i < 3) Spacer(Modifier.width(10.dp))
                            }
                        }
                        Spacer(Modifier.height(32.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(0.05f)))
                        Spacer(Modifier.height(24.dp))
                        // Trust badges
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
                            listOf("Stripe" to "Payments & tips", "GDPR" to "EU compliant",
                                "Claude AI" to "Review moderation", "ISO 27001" to "Data security")
                                .forEach { (label, sub) ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(label, color = Color.White.copy(0.5f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(sub, color = ServdTextDim, fontSize = 10.sp, textAlign = TextAlign.Center)
                                    }
                                }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Android exit button ───────────────────────────────────────────────
        // Visible control for users who want to close the app from the landing page.
        // Hardware back button also exits (BackHandler at top of LandingScreen).
        TextButton(onClick = onExit, modifier = Modifier.fillMaxWidth()) {
            Text("Exit App", color = ServdTextDim, fontSize = 13.sp)
        }
    }
}
