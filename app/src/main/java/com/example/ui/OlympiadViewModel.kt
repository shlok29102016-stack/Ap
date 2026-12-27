package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DailyQuotaStateEntity
import com.example.data.OlympiadDatabase
import com.example.data.OlympiadPaperEntity
import com.example.data.OlympiadQuestionEntity
import com.example.data.OlympiadRepository
import com.example.data.OlympiadSubject
import com.example.data.PaperAttemptEntity
import com.example.data.StudyFlashcardItem
import com.example.data.UnlockPaperResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val route: String) {
    PAPERS("papers_dashboard"),
    REVISION("study_revision"),
    ANALYTICS("analytics_history"),
    UNLIMITED("unlimited_plan")
}

data class ActiveExamSessionState(
    val paper: OlympiadPaperEntity,
    val questions: List<OlympiadQuestionEntity>,
    val currentQuestionIndex: Int = 0,
    val selectedAnswers: Map<String, Int> = emptyMap(),
    val markedForReview: Set<String> = emptySet(),
    val revealedHintsForQuestions: Set<String> = emptySet(),
    val instantFeedbackMode: Boolean = false,
    val elapsedSeconds: Int = 0,
    val totalAllowedSeconds: Int = 900,
    val isReviewOnlyMode: Boolean = false,
    val lastCompletedAttempt: PaperAttemptEntity? = null,
    val showOmrSheetDrawer: Boolean = false
) {
    val currentQuestion: OlympiadQuestionEntity?
        get() = questions.getOrNull(currentQuestionIndex)

    val remainingSeconds: Int
        get() = (totalAllowedSeconds - elapsedSeconds).coerceAtLeast(0)
}

data class QuotaLimitModalState(
    val isVisible: Boolean = false,
    val requestedPaper: OlympiadPaperEntity? = null,
    val quotaState: DailyQuotaStateEntity? = null
)

data class OlympiadDashboardUiState(
    val allPapers: List<OlympiadPaperEntity> = emptyList(),
    val selectedSubject: OlympiadSubject? = null,
    val selectedClassFilter: String = "All Classes",
    val quotaState: DailyQuotaStateEntity = DailyQuotaStateEntity(currentDateKey = ""),
    val attempts: List<PaperAttemptEntity> = emptyList(),
    val bookmarkedQuestions: List<OlympiadQuestionEntity> = emptyList(),
    val flashcards: List<StudyFlashcardItem> = emptyList(),
    val isLoading: Boolean = true,
    val statusBannerMessage: String? = null
) {
    val filteredPapers: List<OlympiadPaperEntity>
        get() = allPapers.filter { paper ->
            val matchesSubject = selectedSubject == null || paper.subjectCode.equals(selectedSubject.code, ignoreCase = true)
            val matchesClass = selectedClassFilter == "All Classes" || paper.classRange.equals(selectedClassFilter, ignoreCase = true)
            matchesSubject && matchesClass
        }
}

class OlympiadViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: OlympiadRepository = OlympiadRepository(
        OlympiadDatabase.getInstance(application).olympiadDao()
    )

    private val _selectedTab = MutableStateFlow(MainTab.PAPERS)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _selectedSubject = MutableStateFlow<OlympiadSubject?>(null)
    private val _statusBannerMessage = MutableStateFlow<String?>(null)

    private val _activeExamSession = MutableStateFlow<ActiveExamSessionState?>(null)
    val activeExamSession: StateFlow<ActiveExamSessionState?> = _activeExamSession.asStateFlow()

    private val _quotaLimitModal = MutableStateFlow(QuotaLimitModalState())
    val quotaLimitModal: StateFlow<QuotaLimitModalState> = _quotaLimitModal.asStateFlow()

    private var timerJob: Job? = null

    val dashboardState: StateFlow<OlympiadDashboardUiState> = combine(
        repository.allPapers,
        repository.quotaState,
        repository.allAttempts,
        repository.bookmarkedQuestions,
        combine(_selectedSubject, _statusBannerMessage) { subj, msg -> subj to msg }
    ) { papers, quota, attempts, bookmarks, (selectedSubj, bannerMsg) ->
        val safeQuota = quota ?: DailyQuotaStateEntity(currentDateKey = repository.todayDateKey())
        OlympiadDashboardUiState(
            allPapers = papers,
            selectedSubject = selectedSubj,
            selectedClassFilter = safeQuota.selectedClassFilter,
            quotaState = safeQuota,
            attempts = attempts,
            bookmarkedQuestions = bookmarks,
            flashcards = repository.getFlashcards(),
            isLoading = false,
            statusBannerMessage = bannerMsg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OlympiadDashboardUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeededAndQuotaSynced()
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun selectSubjectFilter(subject: OlympiadSubject?) {
        _selectedSubject.value = if (_selectedSubject.value == subject) null else subject
    }

    fun selectClassFilter(classFilter: String) {
        viewModelScope.launch {
            repository.updateClassFilter(classFilter)
        }
    }

    fun dismissBannerMessage() {
        _statusBannerMessage.value = null
    }

    fun onPaperClicked(paperId: String, instantStudyMode: Boolean = false) {
        viewModelScope.launch {
            when (val result = repository.requestStartOrUnlockPaper(paperId)) {
                is UnlockPaperResult.ReadyToStart -> {
                    val questions = repository.getQuestionsForPaper(paperId)
                    if (result.usedFreeCreditToday) {
                        _statusBannerMessage.value =
                            "Unlocked '${result.paper.title}' using today's 1 Free Paper credit!"
                    }
                    startExamSession(
                        paper = result.paper,
                        questions = questions,
                        instantFeedbackMode = instantStudyMode,
                        isReviewOnlyMode = false
                    )
                }
                is UnlockPaperResult.DailyLimitReached -> {
                    _quotaLimitModal.value = QuotaLimitModalState(
                        isVisible = true,
                        requestedPaper = result.requestedPaper,
                        quotaState = result.quotaState
                    )
                }
            }
        }
    }

    fun openSolutionsForUnlockedPaper(paperId: String) {
        viewModelScope.launch {
            val paper = dashboardState.value.allPapers.firstOrNull { it.id == paperId } ?: return@launch
            if (!paper.isUnlocked) {
                onPaperClicked(paperId)
                return@launch
            }
            val questions = repository.getQuestionsForPaper(paperId)
            val prefilledCorrect = questions.associate { it.id to it.correctOptionIndex }
            startExamSession(
                paper = paper,
                questions = questions,
                instantFeedbackMode = true,
                isReviewOnlyMode = true,
                initialAnswers = prefilledCorrect
            )
        }
    }

    private fun startExamSession(
        paper: OlympiadPaperEntity,
        questions: List<OlympiadQuestionEntity>,
        instantFeedbackMode: Boolean,
        isReviewOnlyMode: Boolean,
        initialAnswers: Map<String, Int> = emptyMap()
    ) {
        timerJob?.cancel()
        val totalSeconds = paper.durationMinutes * 60
        _activeExamSession.value = ActiveExamSessionState(
            paper = paper,
            questions = questions,
            currentQuestionIndex = 0,
            selectedAnswers = initialAnswers,
            instantFeedbackMode = instantFeedbackMode,
            elapsedSeconds = 0,
            totalAllowedSeconds = totalSeconds,
            isReviewOnlyMode = isReviewOnlyMode,
            lastCompletedAttempt = null
        )

        if (!isReviewOnlyMode) {
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val session = _activeExamSession.value ?: break
                    if (session.lastCompletedAttempt != null || session.isReviewOnlyMode) break
                    val nextElapsed = session.elapsedSeconds + 1
                    _activeExamSession.update { it?.copy(elapsedSeconds = nextElapsed) }
                    if (nextElapsed >= session.totalAllowedSeconds) {
                        submitCurrentPaper()
                        break
                    }
                }
            }
        }
    }

    fun selectAnswer(questionId: String, optionIndex: Int) {
        _activeExamSession.update { session ->
            if (session == null || session.isReviewOnlyMode || session.lastCompletedAttempt != null) {
                session
            } else {
                session.copy(
                    selectedAnswers = session.selectedAnswers + (questionId to optionIndex)
                )
            }
        }
    }

    fun toggleMarkForReview(questionId: String) {
        _activeExamSession.update { session ->
            if (session == null) return@update null
            val updated = if (session.markedForReview.contains(questionId)) {
                session.markedForReview - questionId
            } else {
                session.markedForReview + questionId
            }
            session.copy(markedForReview = updated)
        }
    }

    fun toggleInstantFeedbackMode() {
        _activeExamSession.update { session ->
            session?.copy(instantFeedbackMode = !session.instantFeedbackMode)
        }
    }

    fun revealShortcutHint(questionId: String) {
        _activeExamSession.update { session ->
            session?.copy(revealedHintsForQuestions = session.revealedHintsForQuestions + questionId)
        }
    }

    fun toggleOmrSheetDrawer(show: Boolean) {
        _activeExamSession.update { session ->
            session?.copy(showOmrSheetDrawer = show)
        }
    }

    fun jumpToQuestion(index: Int) {
        _activeExamSession.update { session ->
            if (session == null) return@update null
            val coerced = index.coerceIn(0, (session.questions.size - 1).coerceAtLeast(0))
            session.copy(currentQuestionIndex = coerced, showOmrSheetDrawer = false)
        }
    }

    fun nextQuestion() {
        val session = _activeExamSession.value ?: return
        if (session.currentQuestionIndex < session.questions.size - 1) {
            jumpToQuestion(session.currentQuestionIndex + 1)
        }
    }

    fun previousQuestion() {
        val session = _activeExamSession.value ?: return
        if (session.currentQuestionIndex > 0) {
            jumpToQuestion(session.currentQuestionIndex - 1)
        }
    }

    fun toggleQuestionBookmark(question: OlympiadQuestionEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(question.id, question.isBookmarked)
            _activeExamSession.update { session ->
                if (session == null) return@update null
                val updatedQuestions = session.questions.map { q ->
                    if (q.id == question.id) q.copy(isBookmarked = !q.isBookmarked) else q
                }
                session.copy(questions = updatedQuestions)
            }
        }
    }

    fun submitCurrentPaper() {
        val session = _activeExamSession.value ?: return
        if (session.lastCompletedAttempt != null) return
        timerJob?.cancel()
        viewModelScope.launch {
            val attempt = repository.recordPaperAttempt(
                paper = session.paper,
                questions = session.questions,
                selectedAnswers = session.selectedAnswers,
                timeSpentSeconds = session.elapsedSeconds
            )
            _activeExamSession.update { current ->
                current?.copy(
                    lastCompletedAttempt = attempt,
                    showOmrSheetDrawer = false
                )
            }
        }
    }

    fun switchResultToSolutionReview() {
        _activeExamSession.update { session ->
            session?.copy(
                lastCompletedAttempt = null,
                isReviewOnlyMode = true,
                instantFeedbackMode = true,
                currentQuestionIndex = 0
            )
        }
    }

    fun exitExamSession() {
        timerJob?.cancel()
        _activeExamSession.value = null
    }

    fun dismissQuotaLimitModal() {
        _quotaLimitModal.value = QuotaLimitModalState(isVisible = false)
    }

    fun navigateToUnlimitedPlanFromModal() {
        _quotaLimitModal.value = QuotaLimitModalState(isVisible = false)
        _selectedTab.value = MainTab.UNLIMITED
    }

    fun joinUnlimitedWaitlist(email: String, preferredSubjects: Set<String>) {
        viewModelScope.launch {
            repository.joinUnlimitedPlanWaitlist(email, preferredSubjects)
            _statusBannerMessage.value =
                "You're on the Early-Bird Waitlist for the $10/month Unlimited Plan!"
        }
    }

    fun simulateNextDayQuotaReset() {
        viewModelScope.launch {
            repository.simulateNextDayReset()
            _quotaLimitModal.value = QuotaLimitModalState(isVisible = false)
            _statusBannerMessage.value =
                "New Study Day Simulated! Your 1 Free Paper/Day credit has been refreshed (1/1 Available)."
        }
    }
}
