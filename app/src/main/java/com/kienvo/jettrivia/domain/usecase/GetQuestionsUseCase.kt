package com.kienvo.jettrivia.domain.usecase

import com.kienvo.jettrivia.model.Question
import com.kienvo.jettrivia.repository.QuestionRepository
import com.kienvo.jettrivia.util.Result
import javax.inject.Inject

class GetQuestionsUseCase @Inject constructor(
    private val repository: QuestionRepository
) {
    suspend operator fun invoke(): Result<Question> {
        return repository.getAllQuestions()
    }
}