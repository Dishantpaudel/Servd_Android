package com.example.servd.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.servd.data.RankEntry
import com.example.servd.data.Venue

/**
 * A leaderboard row cached locally. The network model ([RankEntry]) nests a [Venue];
 * Room stores flat columns, so the venue is flattened here and rebuilt on read.
 *
 * [cachedRank] preserves the server's ordering so the offline list looks identical to online.
 */
@Entity(tableName = "leaderboard")
data class StaffEntity(
    @PrimaryKey val username: String,
    val fullName: String,
    val photoUrl: String?,
    val role: String?,
    val city: String?,
    val country: String?,
    val servdScore: Double?,
    val totalReviews: Int?,
    val avgRating: Double?,
    val position: Int?,
    val movement: Int?,
    val venueName: String?,
    val venueVerified: Boolean,
    val cachedRank: Int
)

fun RankEntry.toEntity(rank: Int): StaffEntity = StaffEntity(
    username = username,
    fullName = full_name,
    photoUrl = photo_url,
    role = role,
    city = city,
    country = country,
    servdScore = servd_score,
    totalReviews = total_reviews,
    avgRating = avg_rating,
    position = position,
    movement = movement,
    venueName = venue?.name,
    venueVerified = venue?.verified ?: false,
    cachedRank = rank
)

fun StaffEntity.toRankEntry(): RankEntry = RankEntry(
    username = username,
    full_name = fullName,
    photo_url = photoUrl,
    role = role,
    city = city,
    country = country,
    servd_score = servdScore,
    total_reviews = totalReviews,
    avg_rating = avgRating,
    position = position,
    movement = movement,
    venue = venueName?.let { Venue(name = it, verified = venueVerified) }
)
