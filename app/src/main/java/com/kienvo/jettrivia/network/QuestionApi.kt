package com.kienvo.jettrivia.network

import com.kienvo.jettrivia.model.Question
import retrofit2.http.GET
import javax.inject.Singleton

@Singleton
interface QuestionApi {

    @GET("api.php?amount=50")
    suspend fun getAllQuestions(): Question
}