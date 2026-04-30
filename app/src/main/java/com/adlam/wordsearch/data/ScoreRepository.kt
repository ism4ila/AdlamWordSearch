package com.adlam.wordsearch.data

import android.content.Context
import com.adlam.wordsearch.model.ScoreEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ScoreRepository(context: Context) {

    private val dao = WordDatabase.getInstance(context).scoreDao()

    suspend fun insertScore(entity: ScoreEntity): Long = withContext(Dispatchers.IO) {
        dao.insertScore(entity)
    }

    suspend fun updatePlayerName(id: Long, name: String) = withContext(Dispatchers.IO) {
        dao.updatePlayerName(id, name)
    }

    fun getTopScores(difficulty: String): Flow<List<ScoreEntity>> =
        dao.getTopScores(difficulty)

    suspend fun getBestScore(): ScoreEntity? = withContext(Dispatchers.IO) {
        dao.getBestScore()
    }

    fun getBestGlobalScoreFlow(): Flow<Int> = dao.getBestScoreFlow()

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        dao.clearAll()
    }
}
