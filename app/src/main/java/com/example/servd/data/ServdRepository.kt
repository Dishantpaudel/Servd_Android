package com.example.servd.data

import com.example.servd.data.local.StaffDao
import com.example.servd.data.local.toEntity
import com.example.servd.data.local.toRankEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Single source of truth for staff/leaderboard data. The interface lets ViewModels and tests
 * depend on an abstraction instead of concrete network/database classes.
 */
interface ServdRepository {
    /** Offline-first: emits the locally cached leaderboard (survives restarts / no network). */
    fun observeLeaderboard(): Flow<List<RankEntry>>

    /** Pull the latest leaderboard from the network and replace the local cache. */
    suspend fun refreshLeaderboard(scope: String = "global", limit: Int = 50)

    /** Fetch one staff profile; falls back to the local cache when the network is unavailable. */
    suspend fun getStaff(username: String): RankEntry
}

class DefaultServdRepository(
    private val api: ServdApi = RetrofitClient.api,
    private val dao: StaffDao
) : ServdRepository {

    override fun observeLeaderboard(): Flow<List<RankEntry>> =
        dao.observeLeaderboard().map { rows -> rows.map { it.toRankEntry() } }

    override suspend fun refreshLeaderboard(scope: String, limit: Int) {
        // Try the network first; if it's down or empty, fall back to the sample roster so the
        // app always has content to show (offline demo without the FastAPI backend running).
        val fromNetwork = try {
            api.getLeaderboard(scope, limit).entries
        } catch (e: Exception) {
            emptyList()
        }
        val toCache = fromNetwork.ifEmpty { SampleData.staff }
        dao.replaceAll(toCache.mapIndexed { index, entry -> entry.toEntity(rank = index + 1) })
    }

    override suspend fun getStaff(username: String): RankEntry =
        try {
            api.getStaff(username)
        } catch (e: Exception) {
            dao.findByUsername(username)?.toRankEntry()
                ?: SampleData.staff.firstOrNull { it.username == username }
                ?: throw e
        }
}
