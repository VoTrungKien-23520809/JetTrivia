package com.kienvo.jettrivia.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kienvo.jettrivia.domain.usecase.GetQuestionsUseCase
import com.kienvo.jettrivia.model.Question
import com.kienvo.jettrivia.util.Result
import com.kienvo.jettrivia.util.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuestionsUiState(
    val isLoading: Boolean = true,
    val questions: Question? = null,
    val error: String? = null,
    val questionIndex: Int = 0,
    val score: Int = 0,
    val selectedAnswers: Map<Int, String> = emptyMap() // questionIndex -> selectedAnswerText
)

@HiltViewModel
class QuestionViewModel @Inject constructor(
    private val getQuestionsUseCase: GetQuestionsUseCase,
    private val getGameStateUseCase: com.kienvo.jettrivia.domain.usecase.GetGameStateUseCase,
    private val saveGameStateUseCase: com.kienvo.jettrivia.domain.usecase.SaveGameStateUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuestionsUiState())
    val uiState: StateFlow<QuestionsUiState> = _uiState.asStateFlow()
    
    private var currentUserId: Int = -1

    init {
        currentUserId = sessionManager.getUserId()
        fetchQuestions()
        if (currentUserId != -1) {
            observeGameState()
        }
    }

    private fun observeGameState() {
        viewModelScope.launch {
            getGameStateUseCase(currentUserId).collectLatest { gameState ->
                if (gameState != null) {
                    val historyMap = parseHistory(gameState.answersHistory)
                    _uiState.value = _uiState.value.copy(
                        questionIndex = gameState.questionIndex,
                        score = gameState.score,
                        selectedAnswers = historyMap
                    )
                }
            }
        }
    }

    fun onNextQuestion(selectedAnswerText: String?) {
        viewModelScope.launch {
            if (currentUserId == -1) return@launch
            
            val currentState = _uiState.value
            val currentIndex = currentState.questionIndex
            val questions = currentState.questions?.results ?: return@launch
            
            val updatedHistory = currentState.selectedAnswers.toMutableMap()
            if (selectedAnswerText != null) {
                updatedHistory[currentIndex] = selectedAnswerText
            }

            val newIndex = currentIndex + 1
            
            val newScore = calculateScore(updatedHistory, questions)
            val historyStr = serializeHistory(updatedHistory)
            
            saveGameStateUseCase(currentUserId, newIndex, newScore, historyStr)
        }
    }

    fun onPreviousQuestion() {
        viewModelScope.launch {
            if (currentUserId == -1) return@launch
            
            val currentState = _uiState.value
            val currentIndex = currentState.questionIndex
            if (currentIndex > 0) {
                val newIndex = currentIndex - 1
                val historyStr = serializeHistory(currentState.selectedAnswers)
                saveGameStateUseCase(currentUserId, newIndex, currentState.score, historyStr)
            }
        }
    }

    private fun calculateScore(history: Map<Int, String>, questions: List<com.kienvo.jettrivia.model.Result>): Int {
        var score = 0
        history.forEach { (qIndex, ansText) ->
            val q = questions.getOrNull(qIndex)
            if (q != null && q.correct_answer == ansText) {
                score++
            }
        }
        return score
    }

    private fun parseHistory(historyStr: String): Map<Int, String> {
        if (historyStr.isBlank()) return emptyMap()
        return try {
            historyStr.split("|").associate { 
                val parts = it.split("::")
                parts[0].toInt() to parts[1]
            }
        } catch (e: Exception) {
            emptyMap()
        }
    }

    private fun serializeHistory(history: Map<Int, String>): String {
        return history.entries.joinToString("|") { "${it.key}::${it.value}" }
    }

    private fun fetchQuestions() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            when (val result = getQuestionsUseCase()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        questions = result.data
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.exception.localizedMessage ?: "Unknown Error"
                    )
                }
                is Result.Loading -> Unit
            }
        }
    }
}