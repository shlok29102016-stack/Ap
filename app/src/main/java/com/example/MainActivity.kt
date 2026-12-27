package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainTab
import com.example.ui.OlympiadViewModel
import com.example.ui.screens.ActiveExamScreen
import com.example.ui.screens.AnalyticsHistoryScreen
import com.example.ui.screens.DailyQuotaLimitDialog
import com.example.ui.screens.HomePapersScreen
import com.example.ui.screens.StudyRevisionScreen
import com.example.ui.screens.UnlimitedPlanScreen
import com.example.ui.theme.MathEmerald
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OlympiadGold

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                SofOlympiadApp()
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NAV_DESTINATIONS = listOf(
    NavDestination(
        tab = MainTab.PAPERS,
        label = "Papers",
        selectedIcon = Icons.Filled.Description,
        unselectedIcon = Icons.Outlined.Description,
        testTag = "nav_tab_papers"
    ),
    NavDestination(
        tab = MainTab.REVISION,
        label = "Revision",
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_tab_revision"
    ),
    NavDestination(
        tab = MainTab.ANALYTICS,
        label = "Analytics",
        selectedIcon = Icons.Filled.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        testTag = "nav_tab_analytics"
    ),
    NavDestination(
        tab = MainTab.UNLIMITED,
        label = "$10/mo Plan",
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_tab_unlimited"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SofOlympiadApp(
    viewModel: OlympiadViewModel = viewModel()
) {
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeExamSession by viewModel.activeExamSession.collectAsStateWithLifecycle()
    val quotaLimitModal by viewModel.quotaLimitModal.collectAsStateWithLifecycle()

    // Daily 1-Paper Limit Reached Modal Dialog
    if (quotaLimitModal.isVisible && quotaLimitModal.requestedPaper != null && quotaLimitModal.quotaState != null) {
        DailyQuotaLimitDialog(
            requestedPaper = quotaLimitModal.requestedPaper!!,
            quotaState = quotaLimitModal.quotaState!!,
            onDismiss = viewModel::dismissQuotaLimitModal,
            onViewUnlimitedPlan = viewModel::navigateToUnlimitedPlanFromModal,
            onSimulateNextDay = viewModel::simulateNextDayQuotaReset
        )
    }

    // If an exam session or result screen is active, show full-screen exam interface
    val session = activeExamSession
    if (session != null) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            ActiveExamScreen(
                session = session,
                onSelectAnswer = viewModel::selectAnswer,
                onToggleMarkForReview = viewModel::toggleMarkForReview,
                onToggleInstantFeedback = viewModel::toggleInstantFeedbackMode,
                onRevealShortcutHint = viewModel::revealShortcutHint,
                onToggleBookmark = viewModel::toggleQuestionBookmark,
                onToggleOmrDrawer = viewModel::toggleOmrSheetDrawer,
                onJumpToQuestion = viewModel::jumpToQuestion,
                onNextQuestion = viewModel::nextQuestion,
                onPreviousQuestion = viewModel::previousQuestion,
                onSubmitPaper = viewModel::submitCurrentPaper,
                onReviewSolutionsAfterResult = viewModel::switchResultToSolutionReview,
                onExitExam = viewModel::exitExamSession,
                modifier = Modifier.padding(innerPadding)
            )
        }
        return
    }

    // Responsive Main Layout (NavigationBar on Compact, NavigationRail on Wide/Tablet)
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "SOF Olympiad Trophy",
                                tint = OlympiadGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SOF Olympiad Prep",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    actions = {
                        val canUnlock = dashboardState.quotaState.canUnlockFreePaperToday
                        Surface(
                            onClick = { viewModel.selectTab(MainTab.UNLIMITED) },
                            color = if (canUnlock) MathEmerald.copy(alpha = 0.16f) else OlympiadGold.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(
                                1.dp,
                                if (canUnlock) MathEmerald.copy(alpha = 0.6f) else OlympiadGold
                            ),
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .testTag("topbar_quota_chip")
                        ) {
                            Text(
                                text = if (canUnlock) "1/1 Free Today" else "0/1 Left • $10/mo Soon",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (canUnlock) MathEmerald else OlympiadGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NAV_DESTINATIONS.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NAV_DESTINATIONS.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        MainTab.PAPERS -> HomePapersScreen(
                            state = dashboardState,
                            onSelectSubject = viewModel::selectSubjectFilter,
                            onSelectClassFilter = viewModel::selectClassFilter,
                            onStartPaper = viewModel::onPaperClicked,
                            onViewSolutions = viewModel::openSolutionsForUnlockedPaper,
                            onOpenUnlimitedPlan = { viewModel.selectTab(MainTab.UNLIMITED) },
                            onSimulateNextDay = viewModel::simulateNextDayQuotaReset,
                            onDismissBannerMessage = viewModel::dismissBannerMessage
                        )
                        MainTab.REVISION -> StudyRevisionScreen(
                            flashcards = dashboardState.flashcards,
                            bookmarkedQuestions = dashboardState.bookmarkedQuestions,
                            onRemoveBookmark = viewModel::toggleQuestionBookmark,
                            onBackToHome = { viewModel.selectTab(MainTab.PAPERS) }
                        )
                        MainTab.ANALYTICS -> AnalyticsHistoryScreen(
                            attempts = dashboardState.attempts,
                            unlockedPapersCount = dashboardState.allPapers.count { it.isUnlocked },
                            totalPapersCount = dashboardState.allPapers.size,
                            onBackToHome = { viewModel.selectTab(MainTab.PAPERS) }
                        )
                        MainTab.UNLIMITED -> UnlimitedPlanScreen(
                            quotaState = dashboardState.quotaState,
                            onJoinWaitlist = viewModel::joinUnlimitedWaitlist,
                            onBackToHome = { viewModel.selectTab(MainTab.PAPERS) }
                        )
                    }
                }
            }
        }
    }
}
