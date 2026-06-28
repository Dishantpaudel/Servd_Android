package com.example.servd.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.servd.R
import com.example.servd.ui.theme.ServdCard
import com.example.servd.ui.theme.ServdDark
import com.example.servd.ui.theme.ServdGold
import com.example.servd.ui.theme.ServdGoldBorder
import com.example.servd.ui.theme.ServdTextDim

// ════════════════════════════════════════════════════════════════════════════
//  DetailScreen — the homework screen.
//  Two views pinned to the BOTTOM of the screen:
//    View 1 = an image with a location pin + text overlaid on top.
//    View 2 = a card with a circular image, text, and three icon buttons.
// ════════════════════════════════════════════════════════════════════════════
@Composable
fun DetailScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ServdDark)
            .padding(16.dp)
    ) {
        // Spacer pushes both views to the BOTTOM of the screen.
        Spacer(modifier = Modifier.weight(1f))

        ImageWithPinOverlay(location = "Paris, France")

        Spacer(modifier = Modifier.height(12.dp))

        ProfileCard(name = "The Gold Room", role = "Head Sommelier", rating = "4.8")

        Spacer(modifier = Modifier.height(8.dp))
    }
}

// View 1 — image with the location pin + text layered on top of it.
@Composable
private fun ImageWithPinOverlay(location: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.servd),
            contentDescription = "Venue photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        // Dark gradient so the pin text stays readable on any image.
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000)))
                )
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = android.R.drawable.ic_menu_mylocation),
                contentDescription = "Location pin",
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(text = location, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        }
    }
}

// View 2 — card with circular image + text + three icon buttons.
@Composable
private fun ProfileCard(name: String, role: String, rating: String) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ServdCard),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.servd),
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)           // makes the image circular
                            .background(ServdGoldBorder)
                    )
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(text = name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text(text = role, color = ServdTextDim, fontSize = 14.sp)
                    }
                }
                Text(text = "* $rating", color = ServdGold, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconActionButton(iconRes = android.R.drawable.ic_menu_call, label = "Call")
                IconActionButton(iconRes = android.R.drawable.ic_menu_share, label = "Share")
                IconActionButton(iconRes = android.R.drawable.ic_menu_directions, label = "Directions")
            }
        }
    }
}

@Composable
private fun IconActionButton(iconRes: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(ServdGoldBorder)
                .clickable { /* TODO: wire up Call / Share / Directions later */ },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(text = label, color = ServdTextDim, fontSize = 12.sp)
    }
}

// Lets you SEE this screen in Android Studio's preview pane (no need to run).
@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F)
@Composable
private fun DetailScreenPreview() {
    DetailScreen()
}
