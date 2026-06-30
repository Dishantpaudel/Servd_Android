package com.example.servd.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.servd.ui.ServdViewModelProvider
import com.example.servd.ui.auth.AuthViewModel
import com.example.servd.ui.profile.ProfileUiState
import com.example.servd.ui.profile.ProfileViewModel
import com.example.servd.ui.components.BrandCard
import com.example.servd.ui.components.GoldOutlineButton
import com.example.servd.ui.components.QrImage
import com.example.servd.ui.components.ScreenHeader
import com.example.servd.ui.components.SectionLabel
import com.example.servd.ui.components.ServdScreen
import com.example.servd.ui.components.StatCell
import com.example.servd.ui.components.VerifiedPill
import com.example.servd.ui.theme.ServdGold
import com.example.servd.ui.theme.ServdGoldLight
import com.example.servd.ui.theme.ServdTextDim

@Composable
fun ProfileScreen(
    onSignOut: () -> Unit = {},
    vm: AuthViewModel = viewModel(factory = ServdViewModelProvider.Factory),
    profileVm: ProfileViewModel = viewModel(factory = ServdViewModelProvider.Factory)
) {
    val email = vm.currentEmail ?: "Signed in"
    val handle = email.substringBefore("@").lowercase()
    val initial = email.firstOrNull()?.uppercase() ?: "?"
    val reviewUrl = "https://servd.app/u/$handle"

    val profileState by profileVm.uiState.collectAsState()
    val ranked = profileState as? ProfileUiState.Ranked

    // Real leaderboard data when matched, otherwise a clean "new pro" fallback.
    val displayName = ranked?.entry?.full_name?.takeIf { it.isNotBlank() }
        ?: handle.replaceFirstChar { it.uppercase() }
    val scoreText = ranked?.entry?.servd_score?.let { "%.1f".format(it) } ?: "—"
    val ratingText = ranked?.entry?.avg_rating?.let { "%.2f".format(it) } ?: "—"
    val rankText = ranked?.let { "#${it.rank}" } ?: "New"

    ServdScreen(scrollable = true) {
        ScreenHeader(label = "PROFILE", title = "Your reputation")

        // ── Account card ──
        BrandCard(padding = 24) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(ServdGold, ServdGoldLight))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(initial, color = Color.Black, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.size(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(displayName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(email, color = ServdTextDim, fontSize = 12.sp)
                }
                VerifiedPill()
            }

            Spacer(Modifier.height(20.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.06f)))
            Spacer(Modifier.height(20.dp))

            Row(Modifier.fillMaxWidth()) {
                StatCell(scoreText, "SERVD SCORE", gold = true, modifier = Modifier.weight(1f))
                Box(Modifier.size(width = 1.dp, height = 44.dp).background(Color.White.copy(alpha = 0.06f)))
                StatCell(ratingText, "AVG RATING", modifier = Modifier.weight(1f))
                Box(Modifier.size(width = 1.dp, height = 44.dp).background(Color.White.copy(alpha = 0.06f)))
                StatCell(rankText, "GLOBAL RANK", modifier = Modifier.weight(1f))
            }

            if (ranked == null) {
                Spacer(Modifier.height(14.dp))
                Text(
                    "You're not ranked yet — collect verified reviews to appear on the leaderboard.",
                    color = ServdTextDim,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Review QR card (customers scan to review you) ──
        BrandCard(padding = 24) {
            SectionLabel("YOUR REVIEW QR", modifier = Modifier.padding(bottom = 16.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                QrImage(content = reviewUrl)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = reviewUrl,
                color = ServdTextDim,
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Show this at the end of service — customers scan to leave a verified review.",
                color = ServdTextDim,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(24.dp))

        GoldOutlineButton(
            text = "Sign Out",
            onClick = { vm.signOut(); onSignOut() },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))
    }
}
