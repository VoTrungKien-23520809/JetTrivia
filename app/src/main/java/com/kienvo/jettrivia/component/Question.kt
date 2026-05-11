package com.kienvo.jettrivia.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kienvo.jettrivia.model.Result
import com.kienvo.jettrivia.screens.QuestionsUiState
import com.kienvo.jettrivia.ui.theme.*

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun Questions(
    uiState: QuestionsUiState,
    onNextQuestion: (String?) -> Unit,
    onPreviousQuestion: () -> Unit,
    onQuit: () -> Unit,
    onSkip: () -> Unit
) {
    val questions = uiState.questions?.results
    val isLoading = uiState.isLoading
    val questionIndex = uiState.questionIndex
    val score = uiState.score

    if (isLoading == true) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PrimaryNeon)
        }
    } else if (questions != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // Top Bar with Quit button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onQuit) {
                    Text("Quit Game", color = AccentPink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            
            ShowProgress(score = score, total = questions.size)
            Spacer(modifier = Modifier.height(16.dp))
            QuestionTracker(counter = questionIndex + 1, outOf = questions.size)
            Spacer(modifier = Modifier.height(24.dp))

            val question = try {
                questions[questionIndex]
            } catch (e: Exception) {
                null
            }

            if (question != null) {
                AnimatedContent(
                    targetState = questionIndex,
                    transitionSpec = {
                        val slideDirection = if (targetState > initialState) 1 else -1
                        (slideInHorizontally { width -> width * slideDirection } + fadeIn()).togetherWith(
                            slideOutHorizontally { width -> -width * slideDirection } + fadeOut())
                    },
                    label = "QuestionAnimation"
                ) { targetIndex ->
                    val targetQuestion = questions[targetIndex]
                    val previouslySelectedText = uiState.selectedAnswers[targetIndex]
                    QuestionDisplay(
                        questionItem = targetQuestion,
                        previouslySelectedText = previouslySelectedText,
                        showPrevious = targetIndex > 0,
                        onNextClicked = { selectedText ->
                            onNextQuestion(selectedText)
                        },
                        onPreviousClicked = onPreviousQuestion,
                        onSkipClicked = onSkip
                    )
                }
            }
        }
    }
}

@Composable
fun QuestionTracker(counter: Int, outOf: Int) {
    Text(
        text = buildAnnotatedString {
            withStyle(
                style = SpanStyle(
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp
                )
            ) {
                append("Question $counter")
            }
            withStyle(
                style = SpanStyle(
                    color = TextGray,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp
                )
            ) {
                append("/$outOf")
            }
        }
    )
}

@Composable
fun ShowProgress(score: Int, total: Int) {
    val progressFactor by animateFloatAsState(
        targetValue = if (total > 0) score.toFloat() / total.toFloat() else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "ProgressAnimation"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(50))
            .background(SurfaceDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction = progressFactor)
                .background(
                    brush = Brush.horizontalGradient(GlowingGradient1)
                )
        )
    }
}

@Composable
fun QuestionDisplay(
    questionItem: Result,
    previouslySelectedText: String?,
    showPrevious: Boolean,
    onNextClicked: (String) -> Unit,
    onPreviousClicked: () -> Unit,
    onSkipClicked: () -> Unit
) {
    val choicesState = remember(questionItem) {
        questionItem.incorrect_answers.plus(questionItem.correct_answer).shuffled()
    }
    
    // We store the selected answer text instead of index
    val answerState = remember(questionItem, previouslySelectedText) { 
        mutableStateOf(previouslySelectedText) 
    }
    
    val correctAnswerState = remember(questionItem, previouslySelectedText) { 
        mutableStateOf<Boolean?>(
            if (previouslySelectedText != null) previouslySelectedText == questionItem.correct_answer else null
        ) 
    }
    
    // Convert HTML entities (like &quot;) in the question string if necessary
    val decodedQuestion = android.text.Html.fromHtml(questionItem.question, android.text.Html.FROM_HTML_MODE_LEGACY).toString()

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = decodedQuestion,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 30.sp,
            color = TextWhite,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        choicesState.forEachIndexed { index, answerText ->
            val decodedAnswer = android.text.Html.fromHtml(answerText, android.text.Html.FROM_HTML_MODE_LEGACY).toString()
            
            val isSelected = answerState.value == decodedAnswer
            val isCorrect = correctAnswerState.value == true && isSelected
            val isIncorrect = correctAnswerState.value == false && isSelected
            val isActualAnswer = choicesState[index] == questionItem.correct_answer && answerState.value != null

            val backgroundColor by animateColorAsState(
                targetValue = when {
                    isCorrect -> CorrectGreen.copy(alpha = 0.2f)
                    isIncorrect -> IncorrectRed.copy(alpha = 0.2f)
                    isActualAnswer -> CorrectGreen.copy(alpha = 0.2f) // Highlight correct answer if wrong one selected
                    isSelected -> PrimaryNeon.copy(alpha = 0.2f)
                    else -> SurfaceDark
                }, label = "BgColor"
            )

            val borderColor by animateColorAsState(
                targetValue = when {
                    isCorrect -> CorrectGreen
                    isIncorrect -> IncorrectRed
                    isActualAnswer -> CorrectGreen
                    isSelected -> PrimaryNeon
                    else -> Color.Transparent
                }, label = "BorderColor"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(backgroundColor)
                    .border(2.dp, borderColor, RoundedCornerShape(16.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = answerState.value == null
                    ) {
                        answerState.value = decodedAnswer
                        correctAnswerState.value = choicesState[index] == questionItem.correct_answer
                    }
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = decodedAnswer,
                        color = TextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (showPrevious) {
                OutlinedButton(
                    onClick = onPreviousClicked,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryNeon.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = PrimaryNeon
                    )
                ) {
                    Text(
                        text = "Previous",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (answerState.value != null) {
                Button(
                    onClick = { onNextClicked(answerState.value!!) },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    ),
                    contentPadding = PaddingValues()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(GlowingGradient2),
                                shape = RoundedCornerShape(28.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Next",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onSkipClicked,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TextGray.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = TextGray
                    )
                ) {
                    Text(
                        text = "Skip",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}