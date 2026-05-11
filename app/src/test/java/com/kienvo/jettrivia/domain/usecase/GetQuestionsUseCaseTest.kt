package com.kienvo.jettrivia.domain.usecase

import com.kienvo.jettrivia.model.Question
import com.kienvo.jettrivia.repository.QuestionRepository
import com.kienvo.jettrivia.util.Result
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetQuestionsUseCaseTest {

    private lateinit var repository: QuestionRepository
    private lateinit var useCase: GetQuestionsUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetQuestionsUseCase(repository)
    }

    @Test
    fun `invoke should return Success when repository returns data`() = runTest {
        // Arrange
        val mockQuestion = Question(response_code = 0, results = emptyList())
        val expectedResult = Result.Success(mockQuestion)
        coEvery { repository.getAllQuestions() } returns expectedResult

        // Act
        val result = useCase()

        // Assert
        assertEquals(expectedResult, result)
    }

    @Test
    fun `invoke should return Error when repository returns error`() = runTest {
        // Arrange
        val expectedError = Result.Error(Exception("Network Error"))
        coEvery { repository.getAllQuestions() } returns expectedError

        // Act
        val result = useCase()

        // Assert
        assertEquals(expectedError, result)
    }
}
