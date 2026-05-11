package com.kienvo.jettrivia.repository

import com.kienvo.jettrivia.data.local.GameStateDao
import com.kienvo.jettrivia.data.local.GameStateEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GameStateRepository @Inject constructor(
    private val dao: GameStateDao
) {
    fun getGameState(userId: Int): Flow<GameStateEntity?> {
        return dao.getGameState(userId)
    }

    suspend fun saveGameState(userId: Int, questionIndex: Int, score: Int, answersHistory: String) {
        dao.insertOrUpdate(
            GameStateEntity(
                userId = userId,
                questionIndex = questionIndex,
                score = score,
                answersHistory = answersHistory
            )
        )
    }
}
