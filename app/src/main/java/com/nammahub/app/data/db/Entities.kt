package com.nammahub.app.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "local_user")
data class LocalUser(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val displayName: String,
    val phoneEncrypted: String,
    val pinHash: String,
    val pinSalt: String,
    val securityQuestion: String,
    val securityAnswerHash: String,
    val securityAnswerSalt: String,
    val avatarPath: String? = null,
    val isGuest: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val hasPin: Boolean get() = pinHash.isNotEmpty()
}

@Entity(tableName = "user_preferences")
data class UserPreferences(
    @PrimaryKey val userId: Long,
    val dailyGoalPoints: Int = 50,
    val preferredQuizCategory: String = "general"
)

@Entity(tableName = "wallet_points")
data class WalletPoints(
    @PrimaryKey val userId: Long,
    val balance: Int = 0,
    val lifetimeEarned: Int = 0,
    val lifetimeSpent: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reward_transactions",
    indices = [Index(value = ["reference"], unique = true), Index("userId")]
)
data class RewardTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    /** Idempotency key: a duplicate insert is rejected by the unique index. */
    val reference: String,
    val points: Int,
    val type: String,
    val titleEn: String,
    val titleTa: String,
    val dayKey: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "daily_checkins",
    indices = [Index(value = ["userId", "dayKey"], unique = true)]
)
data class DailyCheckIn(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val dayKey: String,
    val points: Int,
    val streak: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_questions")
data class QuizQuestion(
    @PrimaryKey val id: String,
    val category: String,
    val difficulty: String,
    val questionEn: String,
    val questionTa: String,
    /** options separated by '|' – quiz options never contain that character. */
    val optionsEn: String,
    val optionsTa: String,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationTa: String
) {
    fun optionsFor(tamil: Boolean): List<String> =
        (if (tamil) optionsTa else optionsEn).split("|").map { it.trim() }
}

@Entity(tableName = "quiz_results", indices = [Index("userId")])
data class QuizResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val category: String,
    val score: Int,
    val total: Int,
    val dayKey: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes", indices = [Index("userId")])
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val title: String,
    val body: String,
    val pinned: Boolean = false,
    val archived: Boolean = false,
    val color: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks", indices = [Index("userId")])
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val title: String,
    val notes: String = "",
    val dueAt: Long? = null,
    val reminderAt: Long? = null,
    val done: Boolean = false,
    val priority: String = "normal",
    val category: String = "task",
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

@Entity(tableName = "expense_records", indices = [Index("userId")])
data class ExpenseRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val amount: Double,
    val category: String,
    val note: String = "",
    val dayKey: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "favorites",
    indices = [Index(value = ["userId", "type", "refId"], unique = true)]
)
data class Favorite(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val type: String,
    val refId: String,
    val titleEn: String,
    val titleTa: String,
    val payload: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_business_listings")
data class LocalBusinessListing(
    @PrimaryKey val id: String,
    val nameEn: String,
    val nameTa: String,
    val category: String,
    val areaEn: String,
    val areaTa: String,
    val phone: String,
    val addressEn: String,
    val addressTa: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val isSample: Boolean = true,
    val openHours: String = ""
)

@Entity(tableName = "downloaded_content")
data class DownloadedContent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val localPath: String,
    val type: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSetting(
    @PrimaryKey val key: String,
    val value: String
)

@Entity(tableName = "app_notifications")
data class AppNotification(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleTa: String,
    val bodyEn: String,
    val bodyTa: String,
    val createdAt: Long,
    val read: Boolean = false
)

@Entity(tableName = "feedback_entries")
data class FeedbackEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val kind: String,
    val message: String,
    val contact: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "shopping_items")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val name: String,
    val quantity: String = "",
    val bought: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_log", indices = [Index("userId"), Index("at")])
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val featureId: String,
    val titleEn: String,
    val titleTa: String,
    val at: Long = System.currentTimeMillis()
)

@Entity(tableName = "reminder_schedule")
data class ReminderSchedule(
    @PrimaryKey val taskId: Long,
    val userId: Long,
    val title: String,
    val at: Long
)
