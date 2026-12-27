package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface OlympiadDao {
    @Query("SELECT * FROM olympiad_papers ORDER BY isUnlocked DESC, subjectCode ASC, id ASC")
    fun observeAllPapers(): Flow<List<OlympiadPaperEntity>>

    @Query("SELECT * FROM olympiad_papers WHERE id = :paperId LIMIT 1")
    suspend fun getPaperById(paperId: String): OlympiadPaperEntity?

    @Query("SELECT COUNT(*) FROM olympiad_papers")
    suspend fun getPapersCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPapers(papers: List<OlympiadPaperEntity>)

    @Update
    suspend fun updatePaper(paper: OlympiadPaperEntity)

    @Query("SELECT * FROM olympiad_questions WHERE paperId = :paperId ORDER BY questionNumber ASC")
    fun observeQuestionsForPaper(paperId: String): Flow<List<OlympiadQuestionEntity>>

    @Query("SELECT * FROM olympiad_questions WHERE paperId = :paperId ORDER BY questionNumber ASC")
    suspend fun getQuestionsForPaper(paperId: String): List<OlympiadQuestionEntity>

    @Query("SELECT * FROM olympiad_questions WHERE isBookmarked = 1 ORDER BY paperId ASC, questionNumber ASC")
    fun observeBookmarkedQuestions(): Flow<List<OlympiadQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<OlympiadQuestionEntity>)

    @Query("UPDATE olympiad_questions SET isBookmarked = :bookmarked WHERE id = :questionId")
    suspend fun setQuestionBookmarked(questionId: String, bookmarked: Boolean)

    @Query("SELECT * FROM paper_attempts ORDER BY completedAtEpochMillis DESC")
    fun observeAllAttempts(): Flow<List<PaperAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: PaperAttemptEntity): Long

    @Query("SELECT * FROM daily_quota_state WHERE id = 1 LIMIT 1")
    fun observeQuotaState(): Flow<DailyQuotaStateEntity?>

    @Query("SELECT * FROM daily_quota_state WHERE id = 1 LIMIT 1")
    suspend fun getQuotaState(): DailyQuotaStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveQuotaState(state: DailyQuotaStateEntity)
}
