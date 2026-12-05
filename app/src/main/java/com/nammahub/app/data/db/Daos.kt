package com.nammahub.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM local_user ORDER BY createdAt LIMIT 1")
    suspend fun first(): LocalUser?

    @Query("SELECT * FROM local_user WHERE id = :id")
    suspend fun byId(id: Long): LocalUser?

    @Query("SELECT * FROM local_user WHERE id = :id")
    fun observe(id: Long): Flow<LocalUser?>

    @Query("SELECT COUNT(*) FROM local_user")
    suspend fun count(): Int

    @Insert
    suspend fun insert(user: LocalUser): Long

    @Update
    suspend fun update(user: LocalUser)

    @Query("DELETE FROM local_user WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM local_user")
    suspend fun deleteAll()
}

@Dao
interface PreferencesDao {
    @Query("SELECT * FROM user_preferences WHERE userId = :userId")
    fun observe(userId: Long): Flow<UserPreferences?>

    @Query("SELECT * FROM user_preferences WHERE userId = :userId")
    suspend fun get(userId: Long): UserPreferences?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(preferences: UserPreferences)
}

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallet_points WHERE userId = :userId")
    fun observe(userId: Long): Flow<WalletPoints?>

    @Query("SELECT * FROM wallet_points WHERE userId = :userId")
    suspend fun get(userId: Long): WalletPoints?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(wallet: WalletPoints)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTransaction(transaction: RewardTransaction): Long

    @Query("SELECT * FROM reward_transactions WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeTransactions(userId: Long): Flow<List<RewardTransaction>>

    @Query("SELECT * FROM reward_transactions WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun transactions(userId: Long): List<RewardTransaction>

    @Query(
        "SELECT COUNT(*) FROM reward_transactions " +
            "WHERE userId = :userId AND type = :type AND dayKey = :dayKey"
    )
    suspend fun countTypeOnDay(userId: Long, type: String, dayKey: String): Int

    @Query(
        "SELECT COALESCE(SUM(points), 0) FROM reward_transactions " +
            "WHERE userId = :userId AND dayKey = :dayKey AND points > 0"
    )
    suspend fun earnedOnDay(userId: Long, dayKey: String): Int

    @Query(
        "SELECT COUNT(*) FROM reward_transactions WHERE userId = :userId AND type = :type"
    )
    suspend fun countType(userId: Long, type: String): Int

    @Query(
        "SELECT MAX(createdAt) FROM reward_transactions WHERE userId = :userId AND type = :type"
    )
    suspend fun lastTypeAt(userId: Long, type: String): Long?

    @Query(
        "SELECT COUNT(*) FROM reward_transactions WHERE userId = :userId AND reference = :reference"
    )
    suspend fun countReference(userId: Long, reference: String): Int

    /**
     * Awards points exactly once per [RewardTransaction.reference]. The unique index makes the
     * duplicate-reward check atomic; a duplicate returns false and never changes the balance.
     */
    @Transaction
    suspend fun award(transaction: RewardTransaction): Boolean {
        val row = insertTransaction(transaction)
        if (row == -1L) return false
        val current = get(transaction.userId) ?: WalletPoints(transaction.userId)
        upsert(
            current.copy(
                balance = current.balance + transaction.points,
                lifetimeEarned = current.lifetimeEarned + if (transaction.points > 0) transaction.points else 0,
                lifetimeSpent = current.lifetimeSpent + if (transaction.points < 0) -transaction.points else 0,
                updatedAt = System.currentTimeMillis()
            )
        )
        return true
    }

    @Transaction
    suspend fun spend(userId: Long, transaction: RewardTransaction): Boolean {
        val current = get(userId) ?: return false
        if (current.balance + transaction.points < 0) return false
        return award(transaction)
    }
}

@Dao
interface CheckInDao {
    @Query("SELECT * FROM daily_checkins WHERE userId = :userId ORDER BY createdAt DESC LIMIT 1")
    fun observeLatest(userId: Long): Flow<DailyCheckIn?>

    @Query("SELECT * FROM daily_checkins WHERE userId = :userId ORDER BY createdAt DESC LIMIT 1")
    suspend fun latest(userId: Long): DailyCheckIn?

    @Query("SELECT * FROM daily_checkins WHERE userId = :userId AND dayKey = :dayKey LIMIT 1")
    suspend fun byDay(userId: Long, dayKey: String): DailyCheckIn?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(checkIn: DailyCheckIn): Long

    @Query("SELECT * FROM daily_checkins WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeAll(userId: Long): Flow<List<DailyCheckIn>>
}

@Dao
interface QuizDao {
    @Query("SELECT COUNT(*) FROM quiz_questions")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuizQuestion>)

    @Query("SELECT * FROM quiz_questions ORDER BY RANDOM() LIMIT :limit")
    suspend fun random(limit: Int): List<QuizQuestion>

    @Query("SELECT * FROM quiz_questions WHERE category = :category ORDER BY RANDOM() LIMIT :limit")
    suspend fun randomInCategory(category: String, limit: Int): List<QuizQuestion>

    @Query("SELECT DISTINCT category FROM quiz_questions ORDER BY category")
    suspend fun categories(): List<String>

    @Query("SELECT COUNT(*) FROM quiz_questions WHERE category = :category")
    suspend fun countInCategory(category: String): Int

    @Insert
    suspend fun insertResult(result: QuizResult): Long

    @Query("SELECT * FROM quiz_results WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeResults(userId: Long): Flow<List<QuizResult>>

    @Query("SELECT COUNT(*) FROM quiz_results WHERE userId = :userId AND dayKey = :dayKey")
    suspend fun resultsOnDay(userId: Long, dayKey: String): Int

    @Query("SELECT COALESCE(MAX(score * 100 / total), 0) FROM quiz_results WHERE userId = :userId")
    fun observeBestPercent(userId: Long): Flow<Int>
}

@Dao
interface NotesDao {
    @Query("SELECT * FROM notes WHERE userId = :userId AND archived = 0 ORDER BY pinned DESC, updatedAt DESC")
    fun observe(userId: Long): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE userId = :userId AND archived = 1 ORDER BY updatedAt DESC")
    fun observeArchived(userId: Long): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE userId = :userId ORDER BY updatedAt DESC")
    suspend fun all(userId: Long): List<Note>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun byId(id: Long): Note?

    @Insert
    suspend fun insert(note: Note): Long

    @Update
    suspend fun update(note: Note)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE notes SET archived = :archived, updatedAt = :now WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean, now: Long = System.currentTimeMillis())

    @Query("SELECT COUNT(*) FROM notes WHERE userId = :userId")
    suspend fun count(userId: Long): Int
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY done ASC, dueAt IS NULL, dueAt ASC, createdAt DESC")
    fun observe(userId: Long): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND category = :category ORDER BY done ASC, createdAt DESC")
    fun observeCategory(userId: Long, category: String): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND dueAt BETWEEN :from AND :to ORDER BY dueAt")
    fun observeBetween(userId: Long, from: Long, to: Long): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun byId(id: Long): Task?

    @Insert
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE tasks SET done = :done, completedAt = :completedAt WHERE id = :id")
    suspend fun setDone(id: Long, done: Boolean, completedAt: Long?)

    @Query("SELECT * FROM tasks WHERE reminderAt IS NOT NULL AND done = 0 ORDER BY reminderAt")
    suspend fun pendingReminders(): List<Task>

    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun all(userId: Long): List<Task>

    @Query("SELECT COUNT(*) FROM tasks WHERE userId = :userId")
    suspend fun count(userId: Long): Int
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expense_records WHERE userId = :userId ORDER BY createdAt DESC")
    fun observe(userId: Long): Flow<List<ExpenseRecord>>

    @Insert
    suspend fun insert(expense: ExpenseRecord): Long

    @Query("DELETE FROM expense_records WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expense_records WHERE userId = :userId AND dayKey LIKE :monthPrefix || '%'")
    fun observeMonthTotal(userId: Long, monthPrefix: String): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expense_records WHERE userId = :userId AND dayKey = :dayKey")
    suspend fun totalOnDay(userId: Long, dayKey: String): Double

    @Query("SELECT COUNT(*) FROM expense_records WHERE userId = :userId")
    suspend fun count(userId: Long): Int

    @Query("SELECT * FROM expense_records WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun all(userId: Long): List<ExpenseRecord>
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY createdAt DESC")
    fun observe(userId: Long): Flow<List<Favorite>>

    @Query("SELECT * FROM favorites WHERE userId = :userId AND type = :type")
    fun observeType(userId: Long, type: String): Flow<List<Favorite>>

    @Query("SELECT * FROM favorites WHERE userId = :userId AND type = :type AND refId = :refId LIMIT 1")
    suspend fun find(userId: Long, type: String, refId: String): Favorite?

    @Query("SELECT * FROM favorites WHERE userId = :userId AND type = :type AND refId = :refId LIMIT 1")
    fun observeFind(userId: Long, type: String, refId: String): Flow<Favorite?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: Favorite): Long

    @Query("DELETE FROM favorites WHERE userId = :userId AND type = :type AND refId = :refId")
    suspend fun remove(userId: Long, type: String, refId: String)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface BusinessDao {
    @Query("SELECT * FROM local_business_listings ORDER BY nameEn")
    fun observe(): Flow<List<LocalBusinessListing>>

    @Query("SELECT * FROM local_business_listings WHERE id = :id")
    suspend fun byId(id: String): LocalBusinessListing?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(listings: List<LocalBusinessListing>)

    @Query("SELECT COUNT(*) FROM local_business_listings")
    suspend fun count(): Int
}

@Dao
interface ContentDao {
    @Query("SELECT * FROM downloaded_content ORDER BY savedAt DESC")
    fun observe(): Flow<List<DownloadedContent>>

    @Insert
    suspend fun insert(content: DownloadedContent): Long

    @Query("DELETE FROM downloaded_content WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface SettingDao {
    @Query("SELECT value FROM app_settings WHERE key = :key")
    suspend fun get(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(setting: AppSetting)

    @Query("SELECT value FROM app_settings WHERE key = :key")
    fun observe(key: String): Flow<String?>
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM app_notifications ORDER BY createdAt DESC")
    fun observe(): Flow<List<AppNotification>>

    @Query("SELECT COUNT(*) FROM app_notifications WHERE read = 0")
    fun observeUnread(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<AppNotification>)

    @Query("SELECT COUNT(*) FROM app_notifications")
    suspend fun count(): Int

    @Query("UPDATE app_notifications SET read = 1")
    suspend fun markAllRead()

    @Query("DELETE FROM app_notifications")
    suspend fun clear()
}

@Dao
interface FeedbackDao {
    @Query("SELECT * FROM feedback_entries WHERE userId = :userId ORDER BY createdAt DESC")
    fun observe(userId: Long): Flow<List<FeedbackEntry>>

    @Insert
    suspend fun insert(entry: FeedbackEntry): Long

    @Query("DELETE FROM feedback_entries WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface ShoppingDao {
    @Query("SELECT * FROM shopping_items WHERE userId = :userId ORDER BY bought ASC, createdAt DESC")
    fun observe(userId: Long): Flow<List<ShoppingItem>>

    @Insert
    suspend fun insert(item: ShoppingItem): Long

    @Query("UPDATE shopping_items SET bought = :bought WHERE id = :id")
    suspend fun setBought(id: Long, bought: Boolean)

    @Query("DELETE FROM shopping_items WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM shopping_items WHERE bought = 1")
    suspend fun clearBought()
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activity_log WHERE userId = :userId ORDER BY at DESC LIMIT 80")
    fun observe(userId: Long): Flow<List<ActivityLog>>

    @Insert
    suspend fun insert(entry: ActivityLog)

    @Query("DELETE FROM activity_log WHERE userId = :userId")
    suspend fun clear(userId: Long)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminder_schedule WHERE at > :now ORDER BY at")
    suspend fun upcoming(now: Long): List<ReminderSchedule>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(reminder: ReminderSchedule)

    @Query("DELETE FROM reminder_schedule WHERE taskId = :taskId")
    suspend fun delete(taskId: Long)
}
