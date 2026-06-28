package com.example.servd.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface StaffDao {

    /** Observe the cached leaderboard, kept in the server's order. */
    @Query("SELECT * FROM leaderboard ORDER BY cachedRank ASC")
    fun observeLeaderboard(): Flow<List<StaffEntity>>

    @Query("SELECT * FROM leaderboard WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): StaffEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<StaffEntity>)

    @Query("DELETE FROM leaderboard")
    suspend fun clear()

    /** Replace the whole cache atomically so a refresh never leaves stale rows behind. */
    @Transaction
    suspend fun replaceAll(entities: List<StaffEntity>) {
        clear()
        insertAll(entities)
    }
}
