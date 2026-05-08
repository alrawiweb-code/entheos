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

@Dao
interface SessionDao {
    @Insert
    suspend fun insertSession(session: SessionHistory)

    @Query("SELECT * FROM session_history ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<SessionHistory>>
}
