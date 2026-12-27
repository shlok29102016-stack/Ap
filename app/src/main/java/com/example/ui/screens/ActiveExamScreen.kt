package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OlympiadQuestionEntity
import com.example.data.PaperAttemptEntity
import com.example.ui.ActiveExamSessionState
import com.example.ui.theme.MathEmerald
import com.example.ui.theme.OlympiadGold
import com.example.ui.theme.ScienceCyan
import java.util.Locale

private fun formatSecondsMmSs(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActiveExamScreen(
    session: ActiveExamSessionState,
    onSelectAnswer: (String, Int) -> Unit,
    onToggleMarkForReview: (String) -> Unit,
    onToggleInstantFeedback: () -> Unit,
    onRevealShortcutHint: (String) -> Unit,
    onToggleBookmark: (OlympiadQuestionEntity) -> Unit,
    onToggleOmrDrawer: (Boolean) -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onPreviousQuestion: () -> Unit,
    onSubmitPaper: () -> Unit,
    onReviewSolutionsAfterResult: () -> Unit,
    onExitExam: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onExitExam()
    }

    val completedAttempt = session.lastCompletedAttempt
    if (completedAttempt != null) {
        ExamResultSummaryScreen(
            attempt = completedAttempt,
            goldCutoff = session.paper.goldCutoffMarks,
            zonalCutoff = session.paper.zonalCutoffMarks,
            onReviewSolutions = onReviewSolutionsAfterResult,
            onBackToDashboard = onExitExam,
            modifier = modifier
        )
        return
    }

    val question = session.currentQuestion ?: return
    val isAchievers = question.marks > 1
    val selectedOption = session.selectedAnswers[question.id]
    val showExplanation = session.isReviewOnlyMode ||
        (session.instantFeedbackMode && selectedOption != null)
    val showHint = showExplanation || session.revealedHintsForQuestions.contains(question.id)

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("active_exam_screen")
    ) {
        // Compact Top Exam Header Bar with 1-Tap Question Number Pills
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onExitExam,
                            modifier = Modifier.testTag("exit_exam_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Exit Exam"
                            )
                        }
                        Column {
                            Text(
                                text = "SOF ${session.paper.subjectCode} • Q${session.currentQuestionIndex + 1}/${session.questions.size}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${question.sectionName} (${question.marks}M)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isAchievers) OlympiadGold else ScienceCyan
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!session.isReviewOnlyMode) {
                            Surface(
                                color = ScienceCyan.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, ScienceCyan)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Timer,
                                        contentDescription = "Remaining Time",
                                        tint = ScienceCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = formatSecondsMmSs(session.remainingSeconds),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { onToggleBookmark(question) },
                            modifier = Modifier.testTag("bookmark_question_button")
                        ) {
                            Icon(
                                imageVector = if (question.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark Question",
                                tint = if (question.isBookmarked) OlympiadGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = { onToggleOmrDrawer(!session.showOmrSheetDrawer) },
                            modifier = Modifier.testTag("toggle_omr_sheet_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.GridView,
                                contentDescription = "Toggle OMR Question Palette",
                                tint = OlympiadGold
                            )
                        }
                    }
                }

                // Always-visible 1-Tap Question Switcher Bar (Q1..Q6) for zero-scroll tablet/iPad navigation
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    session.questions.forEachIndexed { idx, q ->
                        val isCurrent = idx == session.currentQuestionIndex
                        val isAnswered = session.selectedAnswers.containsKey(q.id)
                        val bg = when {
                            isCurrent -> OlympiadGold
                            isAnswered -> MathEmerald.copy(alpha = 0.25f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val fg = when {
                            isCurrent -> Color(0xFF0F172A)
                            isAnswered -> MathEmerald
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Surface(
                            onClick = { onJumpToQuestion(idx) },
                            shape = RoundedCornerShape(8.dp),
                            color = bg,
                            border = BorderStroke(
                                1.dp,
                                if (q.marks > 1) OlympiadGold else Color.Transparent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .testTag("omr_jump_q_${idx + 1}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Q${idx + 1}" + if (q.marks > 1) "★" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Question Body & OMR Options (Compact layout so everything fits without scrolling)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Question Prompt Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 4 OMR Option Bubbles (A, B, C, D)
            val optionLabels = listOf("A", "B", "C", "D")
            question.options.forEachIndexed { idx, optionText ->
                val isSelected = selectedOption == idx
                val isCorrectOption = idx == question.correctOptionIndex

                val borderColor = when {
                    showExplanation && isCorrectOption -> MathEmerald
                    showExplanation && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                    isSelected -> OlympiadGold
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                }

                val containerColor = when {
                    showExplanation && isCorrectOption -> MathEmerald.copy(alpha = 0.16f)
                    showExplanation && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                    isSelected -> OlympiadGold.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surface
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = containerColor,
                    border = BorderStroke(if (isSelected || (showExplanation && isCorrectOption)) 2.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !session.isReviewOnlyMode) {
                            onSelectAnswer(question.id, idx)
                        }
                        .testTag("option_card_$idx")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        showExplanation && isCorrectOption -> MathEmerald
                                        isSelected -> OlympiadGold
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = optionLabels[idx],
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected || (showExplanation && isCorrectOption)) {
                                    Color(0xFF0F172A)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Study Mode Toggle & SOF Shortcut Tip Trigger
            if (!session.isReviewOnlyMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = session.instantFeedbackMode,
                        onClick = onToggleInstantFeedback,
                        label = { Text("Instant Check") },
                        modifier = Modifier.testTag("toggle_instant_check_chip")
                    )

                    OutlinedButton(
                        onClick = { onRevealShortcutHint(question.id) },
                        modifier = Modifier.testTag("reveal_shortcut_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = OlympiadGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SOF Shortcut")
                    }
                }
            }

            // SOF Shortcut Hint Card
            AnimatedVisibility(visible = showHint) {
                Surface(
                    color = OlympiadGold.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OlympiadGold.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sof_shortcut_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "SOF SHORTCUT: ${question.sofShortcutTip}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Step-by-Step Solution Card
            AnimatedVisibility(visible = showExplanation) {
                Surface(
                    color = MathEmerald.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MathEmerald.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("step_by_step_explanation_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "SOLUTION (Option ${optionLabels[question.correctOptionIndex]}): ${question.explanation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Bottom Navigation & Submit OMR Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPreviousQuestion,
                    enabled = session.currentQuestionIndex > 0,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("prev_question_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous Question"
                    )
                }

                val isLastQuestion = session.currentQuestionIndex == session.questions.size - 1
                if (!isLastQuestion) {
                    Button(
                        onClick = onNextQuestion,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("next_question_button")
                    ) {
                        Text("Next")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null
                        )
                    }
                }

                if (!session.isReviewOnlyMode) {
                    Button(
                        onClick = onSubmitPaper,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLastQuestion) OlympiadGold else MathEmerald,
                            contentColor = Color(0xFF0F172A)
                        ),
                        modifier = Modifier
                            .weight(if (isLastQuestion) 1f else 0.9f)
                            .height(48.dp)
                            .testTag("submit_omr_button")
                    ) {
                        Text(
                            text = "Submit OMR",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (isLastQuestion) {
                    Button(
                        onClick = onExitExam,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("finish_review_button")
                    ) {
                        Text("Done")
                    }
                }
            }
        }
    }
}

@Composable
fun ExamResultSummaryScreen(
    attempt: PaperAttemptEntity,
    goldCutoff: Int,
    zonalCutoff: Int,
    onReviewSolutions: () -> Unit,
    onBackToDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("exam_result_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(OlympiadGold.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = "Medal Earned",
                tint = OlympiadGold,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            color = OlympiadGold.copy(alpha = 0.18f),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, OlympiadGold)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = OlympiadGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = attempt.medalEarned.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = OlympiadGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "${attempt.scoreObtained} / ${attempt.totalMarks} Marks",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = attempt.paperTitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "SOF Section & Cutoff Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Correct Questions", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "${attempt.correctCount} / ${attempt.totalQuestions}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MathEmerald
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Achievers Section (3x HOTS)", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "${attempt.achieversScore} / ${attempt.achieversMaxMarks} Marks",
                        style = MaterialTheme.typography.labelLarge,
                        color = OlympiadGold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Gold Medal Cutoff", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "$goldCutoff / ${attempt.totalMarks} Marks",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Zonal Topper Cutoff", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "$zonalCutoff / ${attempt.totalMarks} Marks",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = onReviewSolutions,
            colors = ButtonDefaults.buttonColors(
                containerColor = OlympiadGold,
                contentColor = Color(0xFF1C1300)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("result_review_solutions_button")
        ) {
            Text(
                text = "Review Solutions & HOTS Shortcuts",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onBackToDashboard,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("result_back_home_button")
        ) {
            Text("Back to Olympiad Papers")
        }
    }
}
