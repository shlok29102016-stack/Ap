package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.OlympiadDatabase
import com.example.data.OlympiadRepository
import com.example.data.UnlockPaperResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("SOF Olympiad Prep", appName)
    }

    @Test
    fun `enforce 1 free paper per day and allow unlimited retakes on unlocked paper`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, OlympiadDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repository = OlympiadRepository(db.olympiadDao())
        repository.ensureSeededAndQuotaSynced()

        // First paper today should unlock using the 1 free daily credit
        val firstResult = repository.requestStartOrUnlockPaper("nso_2026_set_a")
        assertTrue(firstResult is UnlockPaperResult.ReadyToStart)
        assertEquals(true, (firstResult as UnlockPaperResult.ReadyToStart).usedFreeCreditToday)

        // Re-opening the same unlocked paper on the same day should succeed without using another credit
        val retakeResult = repository.requestStartOrUnlockPaper("nso_2026_set_a")
        assertTrue(retakeResult is UnlockPaperResult.ReadyToStart)
        assertEquals(false, (retakeResult as UnlockPaperResult.ReadyToStart).usedFreeCreditToday)

        // Attempting a second NEW paper on the same day should hit the 1 paper/day limit
        val secondNewPaperResult = repository.requestStartOrUnlockPaper("imo_2026_set_a")
        assertTrue(secondNewPaperResult is UnlockPaperResult.DailyLimitReached)

        db.close()
    }
}
