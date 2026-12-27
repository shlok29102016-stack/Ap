package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class OlympiadSubject(
    val code: String,
    val fullName: String,
    val tagline: String,
    val sectionsSummary: String
) {
    NSO(
        code = "NSO",
        fullName = "National Science Olympiad",
        tagline = "Physics, Chemistry, Biology & Logical Reasoning",
        sectionsSummary = "Sec 1: Logical Reasoning • Sec 2: Science • Sec 3: Achievers (3x Marks)"
    ),
    IMO(
        code = "IMO",
        fullName = "International Mathematics Olympiad",
        tagline = "Number Theory, Geometry, Algebra & Everyday Math",
        sectionsSummary = "Sec 1: Logical • Sec 2: Math Reasoning • Sec 3: Everyday Math • Sec 4: Achievers"
    ),
    IEO(
        code = "IEO",
        fullName = "International English Olympiad",
        tagline = "Grammar, Vocabulary, Comprehension & Expression",
        sectionsSummary = "Sec 1: Word & Structure • Sec 2: Reading • Sec 3: Expression • Sec 4: Achievers"
    ),
    NCO(
        code = "NCO",
        fullName = "National Cyber Olympiad",
        tagline = "Algorithms, IT Fundamentals, Networking & AI Basics",
        sectionsSummary = "Sec 1: Logical Reasoning • Sec 2: Computers & IT • Sec 3: Achievers (3x Marks)"
    ),
    IGKO(
        code = "IGKO",
        fullName = "International General Knowledge Olympiad",
        tagline = "World Affairs, Science & Tech, Environment & Life Skills",
        sectionsSummary = "Sec 1: General Awareness • Sec 2: Current Affairs • Sec 3: Life Skills • Sec 4: Achievers"
    ),
    ISSO(
        code = "ISSO",
        fullName = "International Social Studies Olympiad",
        tagline = "World History, Geography, Civics & Economic Systems",
        sectionsSummary = "Sec 1: History • Sec 2: Geography • Sec 3: Social & Political Life • Sec 4: Achievers"
    );

    companion object {
        fun fromCode(code: String): OlympiadSubject =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NSO
    }
}

@Entity(tableName = "olympiad_papers")
data class OlympiadPaperEntity(
    @PrimaryKey val id: String,
    val subjectCode: String,
    val title: String,
    val classRange: String,
    val paperSet: String,
    val durationMinutes: Int,
    val totalMarks: Int,
    val goldCutoffMarks: Int,
    val zonalCutoffMarks: Int,
    val isUnlocked: Boolean = false,
    val unlockedOnDate: String? = null,
    val bestScore: Int? = null,
    val attemptsCount: Int = 0
)

@Entity(tableName = "olympiad_questions")
data class OlympiadQuestionEntity(
    @PrimaryKey val id: String,
    val paperId: String,
    val questionNumber: Int,
    val sectionName: String,
    val marks: Int,
    val prompt: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOptionIndex: Int,
    val explanation: String,
    val sofShortcutTip: String,
    val isBookmarked: Boolean = false
) {
    val options: List<String>
        get() = listOf(optionA, optionB, optionC, optionD)
}

@Entity(tableName = "paper_attempts")
data class PaperAttemptEntity(
    @PrimaryKey(autoGenerate = true) val attemptId: Long = 0,
    val paperId: String,
    val paperTitle: String,
    val subjectCode: String,
    val scoreObtained: Int,
    val totalMarks: Int,
    val achieversScore: Int,
    val achieversMaxMarks: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val timeSpentSeconds: Int,
    val completedAtEpochMillis: Long,
    val medalEarned: String
)

@Entity(tableName = "daily_quota_state")
data class DailyQuotaStateEntity(
    @PrimaryKey val id: Int = 1,
    val currentDateKey: String,
    val papersUnlockedToday: Int = 0,
    val dailyFreeLimit: Int = 1,
    val unlockedPaperTitleToday: String? = null,
    val streakDays: Int = 3,
    val selectedClassFilter: String = "All Classes",
    val waitlistJoined: Boolean = false,
    val waitlistEmail: String = "",
    val preferredSubjectsCsv: String = "NSO,IMO,IEO"
) {
    val remainingFreePapersToday: Int
        get() = (dailyFreeLimit - papersUnlockedToday).coerceAtLeast(0)

    val canUnlockFreePaperToday: Boolean
        get() = remainingFreePapersToday > 0
}

data class StudyFlashcardItem(
    val id: String,
    val subjectCode: String,
    val category: String,
    val title: String,
    val formulaOrRule: String,
    val exampleApplication: String,
    val hotsTrapWarning: String
)
