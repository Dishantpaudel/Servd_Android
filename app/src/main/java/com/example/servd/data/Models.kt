package com.example.servd.data

// Field names MUST match the backend JSON keys exactly (Gson maps by name).

data class Venue(
    val name: String? = null,
    val slug: String? = null,
    val verified: Boolean = false
)

// One row in the rankings list (backend "entries" array).
data class RankEntry(
    val id: String? = null,
    val username: String = "",
    val full_name: String = "",
    val photo_url: String? = null,
    val role: String? = null,
    val city: String? = null,
    val country: String? = null,
    val servd_score: Double? = null,
    val total_reviews: Int? = null,
    val avg_rating: Double? = null,
    val position: Int? = null,
    val movement: Int? = null,
    val venue: Venue? = null
)

// Full response of GET /leaderboard/
data class LeaderboardResponse(
    val scope: String? = null,
    val period: String? = null,
    val total: Int = 0,
    val entries: List<RankEntry> = emptyList()
)
