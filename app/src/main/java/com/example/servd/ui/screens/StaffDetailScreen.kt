package com.example.servd.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.servd.ui.ServdViewModelProvider
import com.example.servd.ui.components.UnsplashImage
import com.example.servd.ui.staff.StaffUiState
import com.example.servd.ui.staff.StaffViewModel
import com.example.servd.ui.theme.ServdCard
import com.example.servd.ui.theme.ServdDark
import com.example.servd.ui.theme.ServdGold
import com.example.servd.ui.theme.ServdTextDim

@Composable
fun StaffDetailScreen(
    onBack: () -> Unit,
    vm: StaffViewModel = viewModel(factory = ServdViewModelProvider.Factory)
) {
    val state by vm.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ServdDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 8.dp, end = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
        }

        when (state) {
            is StaffUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ServdGold)
                }
            }

            is StaffUiState.Error -> {
                val msg = (state as StaffUiState.Error).message
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Could not load profile", color = Color.White, fontSize = 18.sp)
                        Text(
                            text = msg,
                            color = ServdTextDim,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                        )
                        Button(
                            onClick = { vm.load() },
                            colors = ButtonDefaults.buttonColors(containerColor = ServdGold)
                        ) {
                            Text("Retry", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            is StaffUiState.Success -> {
                val entry = (state as StaffUiState.Success).entry
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Avatar — real Unsplash photo (by role), initial shown while loading
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(ServdCard),
                        contentAlignment = Alignment.Center
                    ) {
                        val initial = (entry.full_name.firstOrNull() ?: entry.username.firstOrNull())
                            ?.uppercase() ?: "?"
                        Text(
                            text = initial,
                            color = ServdGold,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold
                        )
                        UnsplashImage(
                            query = entry.role ?: "hospitality staff portrait",
                            modifier = Modifier.fillMaxSize(),
                            fallback = Color.Transparent
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Text(
                        text = entry.full_name.ifBlank { entry.username },
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )

                    entry.role?.let {
                        Text(
                            text = it,
                            color = ServdTextDim,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    val location = listOfNotNull(entry.venue?.name, entry.city, entry.country)
                        .joinToString(" · ")
                    if (location.isNotBlank()) {
                        Text(
                            text = location,
                            color = ServdTextDim,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 2.dp, bottom = 28.dp)
                        )
                    } else {
                        Spacer(Modifier.height(28.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        entry.servd_score?.let { score ->
                            StatCard(
                                label = "SERVD SCORE",
                                value = "%.1f".format(score),
                                highlight = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        entry.avg_rating?.let { rating ->
                            StatCard(
                                label = "AVG RATING",
                                value = "%.2f".format(rating),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        entry.total_reviews?.let { reviews ->
                            StatCard(
                                label = "REVIEWS",
                                value = reviews.toString(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ServdCard),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = if (highlight) ServdGold else Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                color = ServdTextDim,
                fontSize = 9.sp,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
