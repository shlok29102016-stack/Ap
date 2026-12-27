package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OlympiadPaperEntity
import com.example.data.OlympiadSubject
import com.example.ui.OlympiadDashboardUiState
import com.example.ui.theme.MathEmerald
import com.example.ui.theme.OlympiadGold
import com.example.ui.theme.ScienceCyan
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomePapersScreen(
    state: OlympiadDashboardUiState,
    onSelectSubject: (OlympiadSubject?) -> Unit,
    onSelectClassFilter: (String) -> Unit,
    onStartPaper: (paperId: String, instantStudyMode: Boolean) -> Unit,
    onViewSolutions: (paperId: String) -> Unit,
    onOpenUnlimitedPlan: () -> Unit,
    onSimulateNextDay: () -> Unit,
    onDismissBannerMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val canUnlock = state.quotaState.canUnlockFreePaperToday

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_papers_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Optional status confirmation banner
            item {
                AnimatedVisibility(visible = state.statusBannerMessage != null) {
                    state.statusBannerMessage?.let { msg ->
                        Surface(
                            color = MathEmerald.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MathEmerald.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("status_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MathEmerald,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                IconButton(
                                    onClick = onDismissBannerMessage,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dismiss notification",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ABOVE-THE-FOLD: 1-Tap Quick Launch Grid for All 6 SOF Olympiads (No scrolling needed!)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = BorderStroke(1.5.dp, OlympiadGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_launch_olympiad_grid")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (canUnlock) {
                                        "TAP AN OLYMPIAD TO START TODAY'S FREE PAPER (1/1)"
                                    } else {
                                        "1/1 DAILY FREE PAPER USED • TAP UNLOCKED OR $10/MO PLAN"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (canUnlock) MathEmerald else OlympiadGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Instant 1-Tap Exam Launcher",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (!canUnlock) {
                                OutlinedButton(
                                    onClick = onSimulateNextDay,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("quick_reset_day_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Reset Daily Quota",
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Next Day", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 2 rows of 3 buttons for NSO, IMO, IEO, NCO, IGKO, ISSO
                        val subjects = OlympiadSubject.entries
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            subjects.chunked(3).forEach { rowSubjects ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowSubjects.forEach { subj ->
                                        val matchingPaper = state.allPapers.firstOrNull {
                                            it.subjectCode.equals(subj.code, ignoreCase = true)
                                        }
                                        val isUnlocked = matchingPaper?.isUnlocked == true
                                        val accent = subjectAccentColor(subj.code)

                                        Surface(
                                            onClick = {
                                                if (matchingPaper != null) {
                                                    onStartPaper(matchingPaper.id, false)
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isUnlocked) {
                                                MathEmerald.copy(alpha = 0.18f)
                                            } else {
                                                MaterialTheme.colorScheme.surface
                                            },
                                            border = BorderStroke(
                                                1.5.dp,
                                                if (isUnlocked) MathEmerald else accent.copy(alpha = 0.6f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("quick_start_${subj.code.lowercase()}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Icon(
                                                    imageVector = subjectIcon(subj.code),
                                                    contentDescription = subj.fullName,
                                                    tint = if (isUnlocked) MathEmerald else accent,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "SOF ${subj.code}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = when {
                                                        isUnlocked -> "OPEN FREE"
                                                        canUnlock -> "1 FREE TODAY"
                                                        else -> "LOCKED"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = when {
                                                        isUnlocked -> MathEmerald
                                                        canUnlock -> OlympiadGold
                                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Coming Soon Unlimited Plan ($10/month) bar right inside the top card
                        Surface(
                            onClick = onOpenUnlimitedPlan,
                            color = OlympiadGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, OlympiadGold.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("top_unlimited_plan_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = OlympiadGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Coming Soon: Unlimited Papers Plan",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    color = OlympiadGold,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "$10 / month",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF0F172A),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Wrap-grid Subject Filter (No horizontal drag needed)
            item {
                Column {
                    Text(
                        text = "All SOF Mock Papers (${state.filteredPapers.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = state.selectedSubject == null,
                            onClick = { onSelectSubject(null) },
                            label = { Text("All (8)") },
                            modifier = Modifier.testTag("filter_subject_all")
                        )
                        OlympiadSubject.entries.forEach { subject ->
                            val isSelected = state.selectedSubject == subject
                            val accent = subjectAccentColor(subject.code)
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectSubject(subject) },
                                label = { Text(subject.code, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent,
                                    selectedLabelColor = Color(0xFF0F172A)
                                ),
                                modifier = Modifier.testTag("filter_subject_${subject.code.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Paper Cards
            items(
                items = state.filteredPapers,
                key = { it.id }
            ) { paper ->
                OlympiadPaperCard(
                    paper = paper,
                    canUnlockFreeToday = state.quotaState.canUnlockFreePaperToday,
                    onStartTimedExam = { onStartPaper(paper.id, false) },
                    onStartPracticeMode = { onStartPaper(paper.id, true) },
                    onViewSolutions = { onViewSolutions(paper.id) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(64.dp))
            }
        }

        // Single-Tap Up/Down Scroll Buttons for iPad / Tablet Browser Convenience
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SmallFloatingActionButton(
                onClick = {
                    coroutineScope.launch {
                        val prev = (listState.firstVisibleItemIndex - 2).coerceAtLeast(0)
                        listState.animateScrollToItem(prev)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("tap_scroll_up_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "Scroll Up"
                )
            }

            SmallFloatingActionButton(
                onClick = {
                    coroutineScope.launch {
                        val next = (listState.firstVisibleItemIndex + 2)
                            .coerceAtMost((state.filteredPapers.size + 2).coerceAtLeast(0))
                        listState.animateScrollToItem(next)
                    }
                },
                containerColor = OlympiadGold,
                contentColor = Color(0xFF0F172A),
                modifier = Modifier.testTag("tap_scroll_down_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDownward,
                    contentDescription = "Scroll Down"
                )
            }
        }
    }
}

@Composable
fun OlympiadPaperCard(
    paper: OlympiadPaperEntity,
    canUnlockFreeToday: Boolean,
    onStartTimedExam: () -> Unit,
    onStartPracticeMode: () -> Unit,
    onViewSolutions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subject = OlympiadSubject.fromCode(paper.subjectCode)
    val accent = subjectAccentColor(paper.subjectCode)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("paper_card_${paper.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (paper.isUnlocked) MathEmerald.copy(alpha = 0.5f) else accent.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = subjectIcon(paper.subjectCode),
                            contentDescription = subject.fullName,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "SOF ${paper.subjectCode}",
                                style = MaterialTheme.typography.labelLarge,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = paper.classRange,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = paper.paperSet,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val (statusLabel, statusColor, statusIcon) = when {
                    paper.isUnlocked -> Triple("UNLOCKED", MathEmerald, Icons.Default.LockOpen)
                    canUnlockFreeToday -> Triple("1 FREE TODAY", OlympiadGold, Icons.Default.LockOpen)
                    else -> Triple("DAILY LIMIT", Color(0xFF94A3B8), Icons.Default.Lock)
                }

                Surface(
                    color = statusColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = statusLabel,
                            tint = statusColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = paper.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Assignment,
                        contentDescription = "Interactive Questions",
                        tint = ScienceCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "6 MCQs • ${paper.durationMinutes}m Exam",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Gold Cutoff",
                        tint = OlympiadGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${paper.totalMarks} Marks (Gold ≥ ${paper.goldCutoffMarks})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onStartTimedExam,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (paper.isUnlocked || canUnlockFreeToday) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = if (paper.isUnlocked || canUnlockFreeToday) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("start_paper_${paper.id}")
                ) {
                    Icon(
                        imageVector = if (paper.isUnlocked || canUnlockFreeToday) {
                            Icons.Default.EditNote
                        } else {
                            Icons.Default.Lock
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            paper.isUnlocked -> "Take Test"
                            canUnlockFreeToday -> "Unlock Free"
                            else -> "1/Day Used"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onStartPracticeMode,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("study_mode_${paper.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = "Guided Study Mode",
                        tint = OlympiadGold,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Practice",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                if (paper.isUnlocked) {
                    OutlinedButton(
                        onClick = onViewSolutions,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("solutions_${paper.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "View Solutions",
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}
