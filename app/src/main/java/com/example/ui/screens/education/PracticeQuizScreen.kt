package com.example.ui.screens.education

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PracticeQuiz
import com.example.model.QuizAttemptResult
import com.example.ui.components.GlassCard
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.ErrorCoralBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg

@Composable
fun PracticeQuizScreen(
    quiz: PracticeQuiz,
    onQuizCompleted: (QuizAttemptResult) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var currentQuestionIdx by rememberSaveable { mutableIntStateOf(0) }
    val userAnswers = remember { mutableStateMapOf<Int, Int>() }
    var isSubmitted by rememberSaveable { mutableStateOf(false) }

    val totalQuestions = quiz.questions.size
    val currentQuestion = quiz.questions.getOrNull(currentQuestionIdx)

    // Calculate score
    val correctCount = remember(isSubmitted, userAnswers) {
        if (!isSubmitted) 0
        else quiz.questions.indices.count { idx ->
            val correct = quiz.questions[idx].correctOptionIndex
            userAnswers[idx] == correct
        }
    }
    val percentage = remember(correctCount, totalQuestions) {
        if (totalQuestions == 0) 0
        else (correctCount * 100) / totalQuestions
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MidnightSurfaceElevated)
                            .testTag("quiz_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = quiz.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "${quiz.board} • Class ${quiz.classNum} • Difficulty: ${quiz.difficulty}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OfficialGold
                        )
                    }
                }
            }

            // If Submitted: Show Result Card
            if (isSubmitted) {
                item {
                    GlassCard(
                        borderColor = if (percentage >= 60) VerifiedGreen else OfficialGold,
                        cornerRadius = 22.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (percentage >= 60) Icons.Rounded.CheckCircle else Icons.Rounded.Quiz,
                                contentDescription = null,
                                tint = if (percentage >= 60) VerifiedGreen else OfficialGold,
                                modifier = Modifier.size(54.dp)
                            )
                            Text(
                                text = if (percentage >= 80) "Outstanding Performance!"
                                else if (percentage >= 50) "Good Practice Attempt!"
                                else "Keep Practicing!",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Score: $correctCount / $totalQuestions ($percentage%)",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (percentage >= 60) VerifiedGreen else OfficialGold
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(
                                    onClick = {
                                        userAnswers.clear()
                                        currentQuestionIdx = 0
                                        isSubmitted = false
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ElectricCyan,
                                        contentColor = TextOnAccent
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Retake Quiz")
                                }

                                OutlinedButton(
                                    onClick = onBack,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MidnightBorder)
                                ) {
                                    Text("Back to Practice", color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            } else {
                // Progress Bar
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Question ${currentQuestionIdx + 1} of $totalQuestions",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ElectricCyan
                            )
                            Text(
                                text = "${userAnswers.size} Answered",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ((currentQuestionIdx + 1).toFloat() / totalQuestions.toFloat()) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = ElectricCyan,
                            trackColor = MidnightSurfaceElevated
                        )
                    }
                }

                // Active Question Card
                if (currentQuestion != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MidnightSurfaceElevated,
                            border = BorderStroke(1.dp, MidnightBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = currentQuestion.question,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )

                                val selectedOption = userAnswers[currentQuestionIdx]

                                currentQuestion.options.forEachIndexed { optIdx, optText ->
                                    val isSelected = selectedOption == optIdx
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) ElectricCyanContainer else MidnightSurfaceHigh,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) ElectricCyan else MidnightBorder
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                userAnswers[currentQuestionIdx] = optIdx
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val label = ('A' + optIdx).toString()
                                            Text(
                                                text = "$label. $optText",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                ),
                                                color = if (isSelected) ElectricCyan else TextPrimary
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = MidnightBorder)

                                // Navigation buttons: Prev, Next, Submit
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { if (currentQuestionIdx > 0) currentQuestionIdx-- },
                                        enabled = currentQuestionIdx > 0,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Previous")
                                    }

                                    if (currentQuestionIdx < totalQuestions - 1) {
                                        Button(
                                            onClick = { currentQuestionIdx++ },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ElectricCyan,
                                                contentColor = TextOnAccent
                                            ),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Next", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else {
                                        Button(
                                            onClick = {
                                                isSubmitted = true
                                                val res = QuizAttemptResult(
                                                    quizId = quiz.id,
                                                    quizTitle = quiz.title,
                                                    score = correctCount,
                                                    total = totalQuestions,
                                                    percentage = percentage,
                                                    dateString = "Today"
                                                )
                                                onQuizCompleted(res)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = VerifiedGreen,
                                                contentColor = TextOnAccent
                                            ),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Submit Quiz", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}
