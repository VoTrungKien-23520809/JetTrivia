package com.kienvo.jettrivia.domain.usecase

import com.kienvo.jettrivia.data.local.GameStateEntity
import com.kienvo.jettrivia.repository.GameStateRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetGameStateUseCase @Inject constructor(
    private val repository: GameStateRepository
) {
    operator fun invoke(userId: Int): Flow<GameStateEntity?> {
        return repository.getGameState(userId)
    }
}

class SaveGameStateUseCase @Inject constructor(
    private val repository: GameStateRepository
) {
    suspend operator fun invoke(userId: Int, questionIndex: Int, score: Int, answersHistory: String) {
        repository.saveGameState(userId, questionIndex, score, answersHistory)
    }
}
