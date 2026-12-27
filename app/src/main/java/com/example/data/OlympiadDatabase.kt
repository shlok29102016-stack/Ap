package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        OlympiadPaperEntity::class,
        OlympiadQuestionEntity::class,
        PaperAttemptEntity::class,
        DailyQuotaStateEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class OlympiadDatabase : RoomDatabase() {
    abstract fun olympiadDao(): OlympiadDao

    companion object {
        @Volatile
        private var INSTANCE: OlympiadDatabase? = null

        fun getInstance(context: Context): OlympiadDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    OlympiadDatabase::class.java,
                    "sof_olympiad_prep.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
