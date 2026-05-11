package com.kienvo.jettrivia.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kienvo.jettrivia.component.Questions
import com.kienvo.jettrivia.ui.theme.BackgroundDark
import com.kienvo.jettrivia.ui.theme.SurfaceDark

@Composable
fun TriviaHome(
    onQuit: () -> Unit,
    viewModel: QuestionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    // Premium Gradient Background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BackgroundDark, SurfaceDark)
                )
            )
    ) {
        Questions(
            uiState = uiState,
            onNextQuestion = { selectedAnswerText -> viewModel.onNextQuestion(selectedAnswerText) },
            onPreviousQuestion = { viewModel.onPreviousQuestion() },
            onQuit = onQuit,
            onSkip = { viewModel.onNextQuestion(null) }
        )
    }
}