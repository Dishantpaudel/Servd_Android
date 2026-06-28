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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.servd.ui.components.ScreenHeader
import com.example.servd.ui.components.ServdScreen
import com.example.servd.ui.rankings.RankingsUiState
import com.example.servd.ui.rankings.RankingsViewModel
import com.example.servd.ui.theme.ServdCard
import com.example.servd.ui.theme.ServdGold
import com.example.servd.ui.theme.ServdGoldBorder
import com.example.servd.ui.theme.ServdTextDim

/**
 * Filters the loaded leaderboard by name, role, venue, or city. Reuses [RankingsViewModel] so the
 * same offline-first cache backs both the rankings list and search.
 */
@Composable
fun SearchScreen(
    onNavigateToStaff: (String) -> Unit = {},
    vm: RankingsViewModel = viewModel(factory = ServdViewModelProvider.Factory)
) {
    val state by vm.uiState.collectAsState()
    var query by remember { mutableStateOf("") }

    val allEntries = (state as? RankingsUiState.Success)?.entries ?: emptyList()
    val results = remember(query, allEntries) {
        if (query.isBlank()) allEntries else allEntries.filter { it.matches(query) }
    }

    ServdScreen {
        ScreenHeader(label = "SEARCH", title = "Find a professional")

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Name, role, venue or city", color = ServdTextDim) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ServdGold,
                unfocusedBorderColor = ServdGoldBorder,
                focusedContainerColor = ServdCard,
                unfocusedContainerColor = ServdCard,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = ServdGold
            )
        )

        Spacer(Modifier.height(16.dp))

        when {
            state is RankingsUiState.Loading -> CenterHint("Loading staff…")
            results.isEmpty() ->
                CenterHint(if (query.isBlank()) "No staff loaded yet" else "No matches for \"$query\"")
            else -> {
                Text(
                    text = "${results.size} ${if (results.size == 1) "result" else "results"}",
                    color = ServdTextDim,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(results, key = { it.username }) { entry ->
                        SearchRow(entry = entry, onClick = { onNavigateToStaff(entry.username) })
                    }
                }
            }
        }
    }
}

private fun RankEntry.matches(query: String): Boolean {
    val q = query.trim().lowercase()
    return full_name.lowercase().contains(q) ||
        username.lowercase().contains(q) ||
        (role?.lowercase()?.contains(q) == true) ||
        (city?.lowercase()?.contains(q) == true) ||
        (venue?.name?.lowercase()?.contains(q) == true)
}

@Composable
private fun CenterHint(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, color = ServdTextDim, fontSize = 14.sp)
    }
}

@Composable
private fun SearchRow(entry: RankEntry, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ServdCard),
        border = BorderStroke(1.dp, ServdGoldBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(ServdGoldBorder),
                contentAlignment = Alignment.Center
            ) {
                val initial = (entry.full_name.firstOrNull() ?: entry.username.firstOrNull())
                    ?.uppercase() ?: "?"
                Text(initial, color = ServdGold, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.full_name.ifBlank { entry.username },
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                val sub = listOfNotNull(entry.role, entry.venue?.name, entry.city).joinToString(" · ")
                if (sub.isNotBlank()) {
                    Text(sub, color = ServdTextDim, fontSize = 12.sp)
                }
            }
            entry.servd_score?.let {
                Text("%.1f".format(it), color = ServdGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
