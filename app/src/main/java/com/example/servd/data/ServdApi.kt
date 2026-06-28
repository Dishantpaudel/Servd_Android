package com.example.servd.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ServdApi {

    // Rankings list. Public — no auth needed.
    @GET("leaderboard/")
    suspend fun getLeaderboard(
        @Query("scope") scope: String = "global",
        @Query("limit") limit: Int = 50
    ): LeaderboardResponse

    // A single staff profile by username. Public.
    @GET("staff/{username}")
    suspend fun getStaff(@Path("username") username: String): RankEntry
}
