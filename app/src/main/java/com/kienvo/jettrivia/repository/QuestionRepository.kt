package com.kienvo.jettrivia.repository

import android.util.Log
import com.kienvo.jettrivia.model.Question
import com.kienvo.jettrivia.network.QuestionApi
import com.kienvo.jettrivia.util.Result
import javax.inject.Inject

class QuestionRepository @Inject constructor(
    private val api: QuestionApi
) {
    suspend fun getAllQuestions(): Result<Question> {
        return try {
            val response = api.getAllQuestions()
            if (response.results.isNotEmpty()) {
                Result.Success(response)
            } else {
                Result.Error(Exception("API trả về danh sách rỗng"))
            }
        } catch (e: Exception) {
            Log.e("NetworkExc", "getAllQuestions: ${e.localizedMessage}")
            Result.Error(e)
        }
    }
}