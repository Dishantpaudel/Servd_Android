package com.example.servd.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.servd.ui.theme.ServdCard
import com.example.servd.ui.theme.ServdDark
import com.example.servd.ui.theme.ServdGold
import com.example.servd.ui.theme.ServdGoldBorder
import com.example.servd.ui.theme.ServdGreen
import com.example.servd.ui.theme.ServdTextDim

// ════════════════════════════════════════════════════════════════════════════
//  Reusable SERVD UI building blocks. Screens compose these instead of repeating
//  styling — same idea as importing shared components in the web app.
// ════════════════════════════════════════════════════════════════════════════

/** Base page: dark background + standard horizontal padding. Set [scrollable] for tall content. */
@Composable
fun ServdScreen(
    modifier: Modifier = Modifier,
    scrollable: Boolean = false,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val base = modifier
        .fillMaxSize()
        .background(ServdDark)
        .let { if (scrollable) it.verticalScroll(rememberScrollState()) else it }
        .padding(horizontal = 16.dp)
    Column(modifier = base, content = content)
}

/** Gold eyebrow label + serif title + optional dim subtitle. Used at the top of every screen. */
@Composable
fun ScreenHeader(label: String, title: String, subtitle: String? = null) {
    Text(
        text = label,
        color = ServdGold,
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 3.sp,
        modifier = Modifier.padding(top = 48.dp, bottom = 6.dp)
    )
    Text(
        text = title,
        color = Color.White,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Serif
    )
    if (subtitle != null) {
        Text(
            text = subtitle,
            color = ServdTextDim,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
    Spacer(Modifier.height(20.dp))
}

/** Gold eyebrow label only (web .section-label). */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = ServdGold,
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 2.sp,
        modifier = modifier
    )
}

/** Gold-bordered card surface (web .card). Optionally clickable. */
@Composable
fun BrandCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Int = 20,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val base = modifier
        .fillMaxWidth()
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }
        .background(ServdCard, RoundedCornerShape(18.dp))
        .border(1.dp, ServdGoldBorder, RoundedCornerShape(18.dp))
        .padding(padding.dp)
    Column(modifier = base, content = content)
}

/** Green "✓ Verified" pill (web verified badge). */
@Composable
fun VerifiedPill(text: String = "✓ Verified") {
    Box(
        modifier = Modifier
            .background(ServdGreen.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, color = ServdGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

/** A single stat (big value + small label), used in profile/detail cards. */
@Composable
fun StatCell(value: String, label: String, gold: Boolean = false, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = if (gold) ServdGold else Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(4.dp))
        Text(label, color = ServdTextDim, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
    }
}

/** Solid gold CTA button. */
@Composable
fun GoldButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = ServdGold),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.height(52.dp)
    ) {
        Text(text, color = Color.Black, fontWeight = FontWeight.ExtraBold)
    }
}

/** Gold outlined button on a card surface. */
@Composable
fun GoldOutlineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ServdGoldBorder),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = ServdCard),
        modifier = modifier.height(52.dp)
    ) {
        Text(text, color = ServdGold, fontWeight = FontWeight.Bold)
    }
}
