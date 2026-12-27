package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class UnlockPaperResult {
    data class ReadyToStart(val paper: OlympiadPaperEntity, val usedFreeCreditToday: Boolean) : UnlockPaperResult()
    data class DailyLimitReached(
        val quotaState: DailyQuotaStateEntity,
        val requestedPaper: OlympiadPaperEntity
    ) : UnlockPaperResult()
}

class OlympiadRepository(private val dao: OlympiadDao) {

    val allPapers: Flow<List<OlympiadPaperEntity>> = dao.observeAllPapers()
    val allAttempts: Flow<List<PaperAttemptEntity>> = dao.observeAllAttempts()
    val bookmarkedQuestions: Flow<List<OlympiadQuestionEntity>> = dao.observeBookmarkedQuestions()
    val quotaState: Flow<DailyQuotaStateEntity?> = dao.observeQuotaState()

    fun getFlashcards(): List<StudyFlashcardItem> = OlympiadSeedData.getStudyFlashcards()

    fun todayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    suspend fun ensureSeededAndQuotaSynced() {
        val existingCount = dao.getPapersCount()
        if (existingCount == 0) {
            dao.insertPapers(OlympiadSeedData.getInitialPapers())
            dao.insertQuestions(OlympiadSeedData.getInitialQuestions())
        }

        val today = todayDateKey()
        val currentQuota = dao.getQuotaState()
        if (currentQuota == null) {
            dao.saveQuotaState(
                DailyQuotaStateEntity(
                    id = 1,
                    currentDateKey = today,
                    papersUnlockedToday = 0,
                    dailyFreeLimit = 1,
                    unlockedPaperTitleToday = null,
                    streakDays = 3
                )
            )
        } else if (currentQuota.currentDateKey != today) {
            // New calendar day: automatically reset the 1 free paper per day quota!
            dao.saveQuotaState(
                currentQuota.copy(
                    currentDateKey = today,
                    papersUnlockedToday = 0,
                    unlockedPaperTitleToday = null,
                    streakDays = currentQuota.streakDays + 1
                )
            )
        }
    }

    /**
     * Enforces the core rule:
     * - If the paper was already unlocked previously, the student can practice/review it anytime for free.
     * - If the paper is locked, checks if today's 1 Free Paper credit is still available.
     *   - If available (papersUnlockedToday < 1), unlocks the paper permanently and consumes today's 1 free paper credit.
     *   - If already used today, returns DailyLimitReached so the UI shows the "1 Paper/Day Used • Unlimited Plan $10/month Coming Soon" modal.
     */
    suspend fun requestStartOrUnlockPaper(paperId: String): UnlockPaperResult {
        ensureSeededAndQuotaSynced()
        val paper = dao.getPaperById(paperId) ?: return UnlockPaperResult.DailyLimitReached(
            quotaState = dao.getQuotaState() ?: DailyQuotaStateEntity(currentDateKey = todayDateKey()),
            requestedPaper = OlympiadSeedData.getInitialPapers().first()
        )

        if (paper.isUnlocked) {
            return UnlockPaperResult.ReadyToStart(paper = paper, usedFreeCreditToday = false)
        }

        val today = todayDateKey()
        val quota = dao.getQuotaState() ?: DailyQuotaStateEntity(currentDateKey = today)

        if (quota.canUnlockFreePaperToday) {
            val unlockedPaper = paper.copy(
                isUnlocked = true,
                unlockedOnDate = today
            )
            dao.updatePaper(unlockedPaper)
            dao.saveQuotaState(
                quota.copy(
                    papersUnlockedToday = quota.papersUnlockedToday + 1,
                    unlockedPaperTitleToday = paper.title
                )
            )
            return UnlockPaperResult.ReadyToStart(paper = unlockedPaper, usedFreeCreditToday = true)
        } else {
            return UnlockPaperResult.DailyLimitReached(
                quotaState = quota,
                requestedPaper = paper
            )
        }
    }

    suspend fun getQuestionsForPaper(paperId: String): List<OlympiadQuestionEntity> {
        return dao.getQuestionsForPaper(paperId)
    }

    suspend fun toggleBookmark(questionId: String, currentlyBookmarked: Boolean) {
        dao.setQuestionBookmarked(questionId, !currentlyBookmarked)
    }

    suspend fun recordPaperAttempt(
        paper: OlympiadPaperEntity,
        questions: List<OlympiadQuestionEntity>,
        selectedAnswers: Map<String, Int>,
        timeSpentSeconds: Int
    ): PaperAttemptEntity {
        var totalScore = 0
        var achieversScore = 0
        var achieversMax = 0
        var correctCount = 0

        for (q in questions) {
            val isAchievers = q.marks > 1 || q.sectionName.contains("Achievers", ignoreCase = true)
            if (isAchievers) {
                achieversMax += q.marks
            }
            val chosen = selectedAnswers[q.id]
            if (chosen != null && chosen == q.correctOptionIndex) {
                totalScore += q.marks
                correctCount++
                if (isAchievers) {
                    achieversScore += q.marks
                }
            }
        }

        val medal = when {
            totalScore >= paper.zonalCutoffMarks -> "Zonal Topper Medal"
            totalScore >= paper.goldCutoffMarks -> "Gold Medal of Excellence"
            totalScore >= (paper.totalMarks * 0.6).toInt() -> "Merit Certificate"
            else -> "Participation & Practice"
        }

        val attempt = PaperAttemptEntity(
            paperId = paper.id,
            paperTitle = paper.title,
            subjectCode = paper.subjectCode,
            scoreObtained = totalScore,
            totalMarks = paper.totalMarks,
            achieversScore = achieversScore,
            achieversMaxMarks = achieversMax,
            correctCount = correctCount,
            totalQuestions = questions.size,
            timeSpentSeconds = timeSpentSeconds,
            completedAtEpochMillis = System.currentTimeMillis(),
            medalEarned = medal
        )
        dao.insertAttempt(attempt)

        val currentPaper = dao.getPaperById(paper.id) ?: paper
        val updatedBest = maxOf(currentPaper.bestScore ?: 0, totalScore)
        dao.updatePaper(
            currentPaper.copy(
                bestScore = updatedBest,
                attemptsCount = currentPaper.attemptsCount + 1
            )
        )
        return attempt
    }

    suspend fun joinUnlimitedPlanWaitlist(email: String, preferredSubjects: Set<String>) {
        val quota = dao.getQuotaState() ?: DailyQuotaStateEntity(currentDateKey = todayDateKey())
        dao.saveQuotaState(
            quota.copy(
                waitlistJoined = true,
                waitlistEmail = email.trim().ifEmpty { "scholar@sofolympiad.org" },
                preferredSubjectsCsv = preferredSubjects.joinToString(",")
            )
        )
    }

    suspend fun updateClassFilter(classFilter: String) {
        val quota = dao.getQuotaState() ?: DailyQuotaStateEntity(currentDateKey = todayDateKey())
        dao.saveQuotaState(quota.copy(selectedClassFilter = classFilter))
    }

    /**
     * Allows testing the next day's free 1-paper reset immediately during evaluation/study.
     */
    suspend fun simulateNextDayReset() {
        val quota = dao.getQuotaState() ?: DailyQuotaStateEntity(currentDateKey = todayDateKey())
        dao.saveQuotaState(
            quota.copy(
                papersUnlockedToday = 0,
                unlockedPaperTitleToday = null,
                streakDays = quota.streakDays + 1
            )
        )
    }
}
