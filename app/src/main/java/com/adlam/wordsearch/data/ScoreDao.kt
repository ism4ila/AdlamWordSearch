package com.adlam.wordsearch.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.adlam.wordsearch.model.ScoreEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScoreDao {

    @Insert
    suspend fun insertScore(entity: ScoreEntity): Long

    @Query("UPDATE scores SET playerName = :name WHERE id = :id")
    suspend fun updatePlayerName(id: Long, name: String)

    @Query(
        """
        SELECT * FROM scores
        WHERE difficulty = :difficulty
        ORDER BY score DESC, timeSeconds ASC, date DESC
        LIMIT 10
        """
    )
    fun getTopScores(difficulty: String): Flow<List<ScoreEntity>>

    @Query("SELECT * FROM scores ORDER BY score DESC LIMIT 1")
    suspend fun getBestScore(): ScoreEntity?

    @Query("SELECT COALESCE(MAX(score), 0) FROM scores")
    fun getBestScoreFlow(): Flow<Int>

    @Query("DELETE FROM scores")
    suspend fun clearAll()
}
