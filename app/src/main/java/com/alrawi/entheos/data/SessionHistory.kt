package com.alrawi.entheos.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "session_history")
data class SessionHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val traditionName: String,
    val practiceId: String,
    val durationMinutes: Int,
    val timestamp: Long = System.currentTimeMillis()
)

/** Lightweight projection for tradition-level aggregation. */
data class TraditionStat(
    val traditionName: String,
    val sessionCount: Int,
    val totalMinutes: Int,
)

@Dao
interface SessionDao {
    @Insert
    suspend fun insertSession(session: SessionHistory)

    @Query("SELECT * FROM session_history ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<SessionHistory>>

    // ── Analytics queries ──

    @Query("""
        SELECT traditionName,
               COUNT(*) AS sessionCount,
               SUM(durationMinutes) AS totalMinutes
        FROM session_history
        GROUP BY traditionName
        ORDER BY sessionCount DESC
    """)
    fun getTraditionStats(): Flow<List<TraditionStat>>

    @Query("SELECT COUNT(*) FROM session_history")
    fun getTotalSessionCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(durationMinutes), 0) FROM session_history")
    fun getTotalMinutes(): Flow<Int>

    @Query("""
        SELECT * FROM session_history
        WHERE timestamp >= :startMillis AND timestamp <= :endMillis
        ORDER BY timestamp ASC
    """)
    fun getSessionsInRange(startMillis: Long, endMillis: Long): Flow<List<SessionHistory>>

    @Query("""
        SELECT DISTINCT timestamp / 86400000 AS dayEpoch
        FROM session_history
        ORDER BY dayEpoch DESC
    """)
    fun getDistinctDays(): Flow<List<Long>>
}
