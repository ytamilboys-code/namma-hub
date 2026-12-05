package com.nammahub.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LocalUser::class,
        UserPreferences::class,
        WalletPoints::class,
        RewardTransaction::class,
        DailyCheckIn::class,
        QuizQuestion::class,
        QuizResult::class,
        Note::class,
        Task::class,
        ExpenseRecord::class,
        Favorite::class,
        LocalBusinessListing::class,
        DownloadedContent::class,
        AppSetting::class,
        AppNotification::class,
        FeedbackEntry::class,
        ShoppingItem::class,
        ActivityLog::class,
        ReminderSchedule::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun users(): UserDao
    abstract fun preferences(): PreferencesDao
    abstract fun wallet(): WalletDao
    abstract fun checkIns(): CheckInDao
    abstract fun quiz(): QuizDao
    abstract fun notes(): NotesDao
    abstract fun tasks(): TaskDao
    abstract fun expenses(): ExpenseDao
    abstract fun favorites(): FavoriteDao
    abstract fun businesses(): BusinessDao
    abstract fun content(): ContentDao
    abstract fun settings(): SettingDao
    abstract fun notifications(): NotificationDao
    abstract fun feedback(): FeedbackDao
    abstract fun shopping(): ShoppingDao
    abstract fun activity(): ActivityDao
    abstract fun reminders(): ReminderDao

    companion object {
        /** Documented upgrade path: v1 notes gain local archiving in v2. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN archived INTEGER NOT NULL DEFAULT 0")
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "namma_hub.db"
            )
                .addMigrations(MIGRATION_1_2)
                .fallbackToDestructiveMigrationOnDowngrade()
                .build()
                .also { instance = it }
        }
    }
}
