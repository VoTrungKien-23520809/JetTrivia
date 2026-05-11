package com.kienvo.jettrivia.screens

import app.cash.turbine.test
import com.kienvo.jettrivia.domain.usecase.GetGameStateUseCase
import com.kienvo.jettrivia.domain.usecase.GetQuestionsUseCase
import com.kienvo.jettrivia.domain.usecase.SaveGameStateUseCase
import com.kienvo.jettrivia.model.Question
import com.kienvo.jettrivia.util.Result
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuestionViewModelTest {

    private lateinit var getQuestionsUseCase: GetQuestionsUseCase
    private lateinit var getGameStateUseCase: GetGameStateUseCase
    private lateinit var saveGameStateUseCase: SaveGameStateUseCase
    private lateinit var viewModel: QuestionViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getQuestionsUseCase = mockk()
        getGameStateUseCase = mockk()
        saveGameStateUseCase = mockk()
        
        coEvery { getGameStateUseCase() } returns flowOf(null) // Mock default state
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init should load questions and update state to Success`() = runTest {
        // Arrange
        val mockQuestion = Question(response_code = 0, results = emptyList())
        coEvery { getQuestionsUseCase() } returns Result.Success(mockQuestion)

        // Act
        viewModel = QuestionViewModel(getQuestionsUseCase, getGameStateUseCase, saveGameStateUseCase)

        // Assert
        viewModel.uiState.test {
            val loadingState = awaitItem()
            assertEquals(true, loadingState.isLoading)

            val successState = awaitItem()
            assertEquals(false, successState.isLoading)
            assertEquals(mockQuestion, successState.questions)
            assertEquals(null, successState.error)
        }
    }

    @Test
    fun `init should load questions and update state to Error`() = runTest {
        // Arrange
        val errorMessage = "Lỗi mạng"
        coEvery { getQuestionsUseCase() } returns Result.Error(Exception(errorMessage))

        // Act
        viewModel = QuestionViewModel(getQuestionsUseCase, getGameStateUseCase, saveGameStateUseCase)

        // Assert
        viewModel.uiState.test {
            val loadingState = awaitItem()
            assertEquals(true, loadingState.isLoading)

            val errorState = awaitItem()
            assertEquals(false, errorState.isLoading)
            assertEquals(null, errorState.questions)
            assertEquals(errorMessage, errorState.error)
        }
    }
}
