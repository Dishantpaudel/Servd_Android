package com.example.servd.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.servd.data.RankEntry
import com.example.servd.ui.ServdViewModelProvider
import com.example.servd.ui.components.GoldButton
import com.example.servd.ui.components.ScreenHeader
import com.example.servd.ui.components.ServdScreen
import com.example.servd.ui.rankings.RankingsUiState
import com.example.servd.ui.rankings.RankingsViewModel
import com.example.servd.ui.theme.RankBronze
import com.example.servd.ui.theme.RankGold
import com.example.servd.ui.theme.RankSilver
import com.example.servd.ui.theme.ServdCard
import com.example.servd.ui.theme.ServdGold
import com.example.servd.ui.theme.ServdGoldBorder
import com.example.servd.ui.theme.ServdGreen
import com.example.servd.ui.theme.ServdRed
import com.example.servd.ui.theme.ServdTextDim

@Composable
fun RankingsScreen(
    onNavigateToStaff: (String) -> Unit = {},
    vm: RankingsViewModel = viewModel(factory = ServdViewModelProvider.Factory)
) {
    val state by vm.uiState.collectAsState()

    ServdScreen {
        ScreenHeader(
            label = "LIVE RANKINGS",
            title = "Global Leaderboard",
            subtitle = "City → country → world. Every review moves you."
        )

        when (state) {
            is RankingsUiState.Loading ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ServdGold)
                }

            is RankingsUiState.Error -> {
                val msg = (state as RankingsUiState.Error).message
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Could not load rankings", color = Color.White, fontSize = 18.sp)
                        Text(msg, color = ServdTextDim, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp, bottom = 24.dp))
                        GoldButton("Retry", onClick = { vm.load() })
                    }
                }
            }

            is RankingsUiState.Success -> {
                val entries = (state as RankingsUiState.Success).entries
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(entries) { index, entry ->
                        RankCard(
                            position = index + 1,
                            entry = entry,
                            onClick = { onNavigateToStaff(entry.username) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RankCard(position: Int, entry: RankEntry, onClick: () -> Unit) {
    val medal = when (position) {
        1 -> RankGold
        2 -> RankSilver
        3 -> RankBronze
        else -> null
    }
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ServdCard),
        border = BorderStroke(1.dp, ServdGoldBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(medal ?: ServdGoldBorder),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$position",
                    color = if (medal != null) Color.Black else ServdGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.full_name.ifBlank { entry.username },
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                val sub = listOfNotNull(entry.role, entry.venue?.name, entry.city).joinToString(" · ")
                if (sub.isNotBlank()) {
                    Text(sub, color = ServdTextDim, fontSize = 13.sp)
                }
                entry.avg_rating?.let {
                    Text("★ %.2f".format(it), color = ServdGold, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                entry.servd_score?.let {
                    Text("%.1f".format(it), color = ServdGold, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text("SERVD SCORE", color = ServdTextDim, fontSize = 9.sp, letterSpacing = 1.sp)
                }
                entry.movement?.let { m ->
                    if (m != 0) {
                        Text(
                            text = if (m > 0) "↑ $m" else "↓ ${-m}",
                            color = if (m > 0) ServdGreen else ServdRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
