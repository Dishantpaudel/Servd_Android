package com.example.servd.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.servd.data.UnsplashClient
import com.example.servd.ui.theme.ServdCard

// Process-level cache: query → resolved image URL.
// Unsplash demo keys are capped at 50 requests/hour, so each query is fetched
// ONCE per app session. Coil then caches the bytes by URL across recompositions.
private val urlCache = mutableMapOf<String, String>()

/**
 * Loads a random Unsplash photo for [query] and crops it to fill.
 * Falls back to a flat [ServdCard] color while loading or if the API fails.
 */
@Composable
fun UnsplashImage(
    query: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallback: Color = ServdCard
) {
    var url by remember(query) { mutableStateOf(urlCache[query]) }

    LaunchedEffect(query) {
        if (url != null) return@LaunchedEffect
        runCatching {
            UnsplashClient.service.randomPhoto(query = query).urls.small
        }.onSuccess {
            urlCache[query] = it
            url = it
        }
    }

    Box(modifier.background(if (url == null) fallback else Color.Transparent)) {
        url?.let {
            AsyncImage(
                model = it,
                contentDescription = query,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
