package com.kienvo.jettrivia.model

data class Question(
    val response_code: Int,
    val results: List<Result>
)