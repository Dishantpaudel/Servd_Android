package com.example.servd.ui.theme

import androidx.compose.ui.graphics.Color

// ════════════════════════════════════════════════════════════════════════════
//  SERVD brand tokens — the single source of truth for color (like CSS :root vars).
//  Mirrors the website globals.css. Define here once; every screen/component
//  imports these instead of hardcoding hex values.
// ════════════════════════════════════════════════════════════════════════════

// Surfaces
val ServdDark = Color(0xFF0A0A0F)        // app background
val ServdDarkAlt = Color(0xFF0E0E14)     // alternate section background
val ServdCard = Color(0xFF16161F)        // cards / surfaces

// Gold accent family
val ServdGold = Color(0xFFD4AF37)        // primary accent / CTAs
val ServdGoldLight = Color(0xFFF5E27A)   // gradient highlight
val ServdGoldBorder = Color(0x33D4AF37)  // ~20% gold for borders

// Text
val ServdText = Color(0xFFE8E8F0)        // primary body text
val ServdTextDim = Color(0xFF9A9AA5)     // secondary / muted text

// Status + semantic
val ServdGreen = Color(0xFF22D3A0)       // verified / positive / trend up
val ServdRed = Color(0xFFE85D5D)         // trend down / errors
val MichelinRed = Color(0xFFE4002B)      // headline accent

// Leaderboard medals
val RankGold = Color(0xFFFFD700)
val RankSilver = Color(0xFFC0C0C0)
val RankBronze = Color(0xFFCD7F32)
