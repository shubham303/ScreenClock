package com.screenclock.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.screenclock.data.model.DailySummary
import com.screenclock.data.model.Session

/**
 * Room database for ScreenClock app.
 * Contains Session and DailySummary entities.
 */
@Database(
    entities = [Session::class, DailySummary::class],
    version = 1,
    exportSchema = true
)
abstract class ScreenClockDatabase : RoomDatabase() {

    /**
     * Get the Session DAO.
     */
    abstract fun sessionDao(): SessionDao

    /**
     * Get the DailySummary DAO.
     */
    abstract fun dailySummaryDao(): DailySummaryDao

    companion object {
        private const val DATABASE_NAME = "screenclock_database"

        @Volatile
        private var instance: ScreenClockDatabase? = null

        /**
         * Get the singleton instance of the database.
         * Uses double-checked locking for thread safety.
         *
         * @param context Application context
         * @return The database instance
         */
        fun getInstance(context: Context): ScreenClockDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context).also { instance = it }
            }
        }

        private fun buildDatabase(context: Context): ScreenClockDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                ScreenClockDatabase::class.java,
                DATABASE_NAME
            )
                .fallbackToDestructiveMigration()
                .build()
        }

        /**
         * Close the database instance.
         * Should be called when the app is being destroyed.
         */
        fun closeDatabase() {
            instance?.close()
            instance = null
        }
    }
}
