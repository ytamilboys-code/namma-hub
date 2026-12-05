package com.nammahub.app.data

import android.content.Context
import com.nammahub.app.core.DateCalc
import com.nammahub.app.core.Hex
import com.nammahub.app.core.PinHasher
import com.nammahub.app.core.PointsRules
import com.nammahub.app.core.SecureStore
import com.nammahub.app.data.db.ActivityLog
import com.nammahub.app.data.db.AppDatabase
import com.nammahub.app.data.db.DailyCheckIn
import com.nammahub.app.data.db.ExpenseRecord
import com.nammahub.app.data.db.Favorite
import com.nammahub.app.data.db.FeedbackEntry
import com.nammahub.app.data.db.LocalUser
import com.nammahub.app.data.db.Note
import com.nammahub.app.data.db.QuizResult
import com.nammahub.app.data.db.ReminderSchedule
import com.nammahub.app.data.db.RewardTransaction
import com.nammahub.app.data.db.ShoppingItem
import com.nammahub.app.data.db.Task
import com.nammahub.app.data.db.UserPreferences
import com.nammahub.app.data.db.WalletPoints
import com.nammahub.app.data.prefs.SettingsStore
import com.nammahub.app.reminders.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

enum class AuthError {
    INVALID_NAME,
    INVALID_PHONE,
    INVALID_PIN,
    PIN_MISMATCH,
    INVALID_ANSWER,
    ALREADY_REGISTERED,
    WRONG_CREDENTIALS,
    PROFILE_EXISTS,
    PHONE_UNAVAILABLE
}

data class AuthOutcome(
    val userId: Long? = null,
    val error: AuthError? = null
)

class UserRepository(
    private val db: AppDatabase,
    private val secureStore: SecureStore
) {
    suspend fun hasUser(): Boolean = db.users().count() > 0

    suspend fun first(): LocalUser? = db.users().first()

    fun observe(userId: Long): Flow<LocalUser?> = db.users().observe(userId)

    suspend fun register(
        displayName: String,
        phone: String,
        pin: String,
        securityQuestion: String,
        securityAnswer: String
    ): AuthOutcome = withContext(Dispatchers.Default) {
        val name = displayName.trim()
        if (name.length < 2 || name.length > 40) return@withContext AuthOutcome(error = AuthError.INVALID_NAME)
        val normalizedPhone = normalizePhone(phone)
        if (normalizedPhone == null) return@withContext AuthOutcome(error = AuthError.INVALID_PHONE)
        if (pin.length != 4 || pin.any { !it.isDigit() }) return@withContext AuthOutcome(error = AuthError.INVALID_PIN)
        val answer = securityAnswer.trim()
        if (answer.length < 2) return@withContext AuthOutcome(error = AuthError.INVALID_ANSWER)
        if (db.users().count() > 0) return@withContext AuthOutcome(error = AuthError.PROFILE_EXISTS)

        val pinSalt = PinHasher.newSalt()
        val answerSalt = PinHasher.newSalt()
        val user = LocalUser(
            displayName = name,
            phoneEncrypted = secureStore.encrypt(normalizedPhone),
            pinHash = PinHasher.hash(pin, pinSalt),
            pinSalt = pinSalt,
            securityQuestion = securityQuestion,
            securityAnswerHash = PinHasher.hash(answer.lowercase(), answerSalt),
            securityAnswerSalt = answerSalt,
            isGuest = false
        )
        val id = db.users().insert(user)
        db.wallet().upsert(WalletPoints(userId = id))
        db.preferences().upsert(UserPreferences(userId = id))
        AuthOutcome(userId = id)
    }

    suspend fun createGuest(): AuthOutcome = withContext(Dispatchers.Default) {
        if (db.users().count() > 0) return@withContext AuthOutcome(error = AuthError.PROFILE_EXISTS)
        val id = db.users().insert(
            LocalUser(
                displayName = "Guest",
                phoneEncrypted = "",
                pinHash = "",
                pinSalt = "",
                securityQuestion = "",
                securityAnswerHash = "",
                securityAnswerSalt = "",
                isGuest = true
            )
        )
        db.wallet().upsert(WalletPoints(userId = id))
        db.preferences().upsert(UserPreferences(userId = id))
        AuthOutcome(userId = id)
    }

    suspend fun unlockWithPin(userId: Long, pin: String): Boolean = withContext(Dispatchers.Default) {
        val user = db.users().byId(userId) ?: return@withContext false
        if (!user.hasPin) return@withContext true
        PinHasher.verify(pin, user.pinSalt, user.pinHash)
    }

    suspend fun loginWithPhone(phone: String, pin: String): AuthOutcome = withContext(Dispatchers.Default) {
        val normalized = normalizePhone(phone) ?: return@withContext AuthOutcome(error = AuthError.INVALID_PHONE)
        if (pin.length != 4) return@withContext AuthOutcome(error = AuthError.INVALID_PIN)
        val user = db.users().first() ?: return@withContext AuthOutcome(error = AuthError.WRONG_CREDENTIALS)
        val storedPhone = secureStore.decrypt(user.phoneEncrypted)
        if (storedPhone.isNullOrBlank()) {
            // Keystore data unavailable. PIN can still unlock, but a phone match cannot be proven.
            return@withContext AuthOutcome(error = AuthError.PHONE_UNAVAILABLE)
        }
        if (storedPhone != normalized) return@withContext AuthOutcome(error = AuthError.WRONG_CREDENTIALS)
        if (!PinHasher.verify(pin, user.pinSalt, user.pinHash)) {
            return@withContext AuthOutcome(error = AuthError.WRONG_CREDENTIALS)
        }
        AuthOutcome(userId = user.id)
    }

    suspend fun verifySecurityAnswer(userId: Long, answer: String): Boolean = withContext(Dispatchers.Default) {
        val user = db.users().byId(userId) ?: return@withContext false
        PinHasher.verify(answer.trim().lowercase(), user.securityAnswerSalt, user.securityAnswerHash)
    }

    suspend fun resetPin(userId: Long, pin: String): AuthOutcome = withContext(Dispatchers.Default) {
        if (pin.length != 4 || pin.any { !it.isDigit() }) return@withContext AuthOutcome(error = AuthError.INVALID_PIN)
        val user = db.users().byId(userId) ?: return@withContext AuthOutcome(error = AuthError.WRONG_CREDENTIALS)
        val salt = PinHasher.newSalt()
        db.users().update(user.copy(pinHash = PinHasher.hash(pin, salt), pinSalt = salt))
        AuthOutcome(userId = userId)
    }

    suspend fun changePin(userId: Long, currentPin: String, newPin: String): AuthOutcome =
        withContext(Dispatchers.Default) {
            if (!unlockWithPin(userId, currentPin)) return@withContext AuthOutcome(error = AuthError.WRONG_CREDENTIALS)
            resetPin(userId, newPin)
        }

    suspend fun updateProfile(userId: Long, displayName: String, avatarPath: String?): Boolean =
        withContext(Dispatchers.Default) {
            val name = displayName.trim()
            if (name.length < 2 || name.length > 40) return@withContext false
            val user = db.users().byId(userId) ?: return@withContext false
            db.users().update(user.copy(displayName = name, avatarPath = avatarPath ?: user.avatarPath))
            true
        }

    suspend fun phoneFor(userId: Long): String? {
        val user = db.users().byId(userId) ?: return null
        return secureStore.decrypt(user.phoneEncrypted)
    }

    fun maskedPhone(phone: String?): String {
        if (phone.isNullOrBlank()) return "Guest mode"
        val digits = phone.filter { it.isDigit() }
        return if (digits.length >= 4) "+91 •••••• ${digits.takeLast(4)}" else "••••"
    }

    companion object {
        /** Accepts Indian mobile numbers with optional +91/spaces. */
        fun normalizePhone(input: String): String? {
            val digits = input.filter { it.isDigit() }
            val local = when {
                digits.length == 12 && digits.startsWith("91") -> digits.substring(2)
                digits.length == 11 && digits.startsWith("0") -> digits.substring(1)
                else -> digits
            }
            return if (local.length == 10 && local.first() in '6'..'9') local else null
        }
    }
}

data class CheckInOutcome(
    val awarded: Boolean,
    val points: Int,
    val streak: Int,
    val alreadyToday: Boolean
)

class RewardsRepository(private val db: AppDatabase) {

    fun observeWallet(userId: Long): Flow<WalletPoints> =
        db.wallet().observe(userId).map { it ?: WalletPoints(userId) }

    fun observeTransactions(userId: Long): Flow<List<RewardTransaction>> =
        db.wallet().observeTransactions(userId)

    fun observeCheckIns(userId: Long): Flow<List<DailyCheckIn>> = db.checkIns().observeAll(userId)

    suspend fun checkIn(userId: Long): CheckInOutcome {
        val today = DateCalc.dayKey()
        val yesterday = DateCalc.yesterdayKey()
        val latest = db.checkIns().latest(userId)
        if (latest?.dayKey == today) {
            return CheckInOutcome(false, 0, latest.streak, true)
        }
        val streak = PointsRules.nextStreak(latest?.dayKey, today, yesterday, latest?.streak ?: 0)
        val points = PointsRules.checkInPoints(streak)
        val inserted = db.checkIns().insert(
            DailyCheckIn(userId = userId, dayKey = today, points = points, streak = streak)
        )
        if (inserted == -1L) return CheckInOutcome(false, 0, streak, true)
        val awarded = db.wallet().award(
            RewardTransaction(
                userId = userId,
                reference = "checkin-$userId-$today",
                points = points,
                type = "checkin",
                titleEn = "Daily check-in (streak $streak)",
                titleTa = "தினசரி வருகை (தொடர் $streak)",
                dayKey = today
            )
        )
        return CheckInOutcome(awarded, if (awarded) points else 0, streak, false)
    }

    suspend fun quizCountToday(userId: Long): Int =
        db.wallet().countTypeOnDay(userId, "quiz", DateCalc.dayKey())

    suspend fun adCountToday(userId: Long): Int =
        db.wallet().countTypeOnDay(userId, "ad", DateCalc.dayKey())

    suspend fun canWatchRewardedAd(userId: Long): Boolean {
        if (!PointsRules.canClaimToday(adCountToday(userId), PointsRules.AD_DAILY_LIMIT)) return false
        val last = db.wallet().lastTypeAt(userId, "ad") ?: 0L
        return System.currentTimeMillis() - last >= PointsRules.AD_MIN_INTERVAL_MS
    }

    suspend fun quizReward(userId: Long, correct: Int): Int {
        if (!PointsRules.canClaimToday(quizCountToday(userId), PointsRules.QUIZ_DAILY_LIMIT)) return 0
        val points = PointsRules.quizPoints(correct)
        if (points <= 0) return 0
        val ok = db.wallet().award(
            RewardTransaction(
                userId = userId,
                reference = "quiz-${UUID.randomUUID()}",
                points = points,
                type = "quiz",
                titleEn = "Quiz reward ($correct correct)",
                titleTa = "வினாடி வினா வெகுமதி ($correct சரி)",
                dayKey = DateCalc.dayKey()
            )
        )
        return if (ok) points else 0
    }

    suspend fun adReward(userId: Long): Int {
        if (!canWatchRewardedAd(userId)) return 0
        val ok = db.wallet().award(
            RewardTransaction(
                userId = userId,
                reference = "ad-${UUID.randomUUID()}",
                points = PointsRules.AD_REWARD_POINTS,
                type = "ad",
                titleEn = "Rewarded ad",
                titleTa = "வெகுமதி விளம்பரம்",
                dayKey = DateCalc.dayKey()
            )
        )
        return if (ok) PointsRules.AD_REWARD_POINTS else 0
    }

    suspend fun claimTaskOnce(
        userId: Long,
        key: String,
        points: Int,
        titleEn: String,
        titleTa: String
    ): Boolean {
        return db.wallet().award(
            RewardTransaction(
                userId = userId,
                reference = "task-$userId-$key",
                points = points,
                type = "task",
                titleEn = titleEn,
                titleTa = titleTa,
                dayKey = DateCalc.dayKey()
            )
        )
    }

    suspend fun hasClaimedTask(userId: Long, key: String): Boolean =
        db.wallet().countReference(userId, "task-$userId-$key") > 0

    suspend fun spent(userId: Long, points: Int, reasonEn: String, reasonTa: String): Boolean {
        if (points <= 0) return false
        return db.wallet().spend(
            userId,
            RewardTransaction(
                userId = userId,
                reference = "spend-${UUID.randomUUID()}",
                points = -points,
                type = "spend",
                titleEn = reasonEn,
                titleTa = reasonTa,
                dayKey = DateCalc.dayKey()
            )
        )
    }

    suspend fun earnedToday(userId: Long): Int = db.wallet().earnedOnDay(userId, DateCalc.dayKey())
}

data class QuizOutcome(val points: Int, val dailyLimitReached: Boolean)

class QuizRepository(
    private val db: AppDatabase,
    private val rewards: RewardsRepository
) {
    fun observeResults(userId: Long): Flow<List<QuizResult>> = db.quiz().observeResults(userId)
    fun observeBestPercent(userId: Long): Flow<Int> = db.quiz().observeBestPercent(userId)

    suspend fun questions(category: String?, limit: Int = 10): List<com.nammahub.app.data.db.QuizQuestion> =
        if (category == null) db.quiz().random(limit) else db.quiz().randomInCategory(category, limit)

    suspend fun categoryCounts(): Map<String, Int> =
        db.quiz().categories().associateWith { db.quiz().countInCategory(it) }

    suspend fun submit(userId: Long, category: String, score: Int, total: Int): QuizOutcome {
        db.quiz().insertResult(
            QuizResult(
                userId = userId,
                category = category,
                score = score,
                total = total,
                dayKey = DateCalc.dayKey()
            )
        )
        val before = rewards.quizCountToday(userId)
        val points = rewards.quizReward(userId, score)
        return QuizOutcome(points, before >= PointsRules.QUIZ_DAILY_LIMIT)
    }
}

class NotesRepository(private val db: AppDatabase) {
    fun observe(userId: Long): Flow<List<Note>> = db.notes().observe(userId)
    fun observeArchived(userId: Long): Flow<List<Note>> = db.notes().observeArchived(userId)
    suspend fun byId(id: Long): Note? = db.notes().byId(id)
    suspend fun count(userId: Long): Int = db.notes().count(userId)

    suspend fun save(note: Note): Long {
        val now = System.currentTimeMillis()
        return if (note.id == 0L) {
            db.notes().insert(note.copy(createdAt = now, updatedAt = now))
        } else {
            db.notes().update(note.copy(updatedAt = now))
            note.id
        }
    }

    suspend fun delete(id: Long) = db.notes().delete(id)
    suspend fun togglePin(note: Note) = db.notes().update(note.copy(pinned = !note.pinned, updatedAt = System.currentTimeMillis()))
    suspend fun setArchived(id: Long, archived: Boolean) = db.notes().setArchived(id, archived)
}

class TaskRepository(private val context: Context, private val db: AppDatabase) {
    fun observe(userId: Long): Flow<List<Task>> = db.tasks().observe(userId)
    fun observeCategory(userId: Long, category: String): Flow<List<Task>> =
        db.tasks().observeCategory(userId, category)
    fun observeBetween(userId: Long, from: Long, to: Long): Flow<List<Task>> =
        db.tasks().observeBetween(userId, from, to)

    suspend fun byId(id: Long): Task? = db.tasks().byId(id)
    suspend fun count(userId: Long): Int = db.tasks().count(userId)

    suspend fun save(task: Task): Long {
        val id = if (task.id == 0L) db.tasks().insert(task) else {
            db.tasks().update(task)
            task.id
        }
        val saved = db.tasks().byId(id) ?: return id
        if (saved.reminderAt != null && saved.reminderAt > System.currentTimeMillis() && !saved.done) {
            ReminderScheduler.schedule(context, id, saved.title, saved.reminderAt)
            db.reminders().upsert(ReminderSchedule(id, saved.userId, saved.title, saved.reminderAt))
        } else {
            ReminderScheduler.cancel(context, id)
            db.reminders().delete(id)
        }
        return id
    }

    suspend fun setDone(task: Task, done: Boolean) {
        db.tasks().setDone(task.id, done, if (done) System.currentTimeMillis() else null)
        if (done) {
            ReminderScheduler.cancel(context, task.id)
            db.reminders().delete(task.id)
        }
    }

    suspend fun delete(task: Task) {
        ReminderScheduler.cancel(context, task.id)
        db.reminders().delete(task.id)
        db.tasks().delete(task.id)
    }

    suspend fun rescheduleAll() {
        db.tasks().pendingReminders().forEach {
            it.reminderAt?.let { at -> ReminderScheduler.schedule(context, it.id, it.title, at) }
        }
    }
}

class ExpenseRepository(private val db: AppDatabase) {
    fun observe(userId: Long): Flow<List<ExpenseRecord>> = db.expenses().observe(userId)
    fun observeMonthTotal(userId: Long, monthPrefix: String): Flow<Double> =
        db.expenses().observeMonthTotal(userId, monthPrefix)

    suspend fun add(expense: ExpenseRecord): Long = db.expenses().insert(expense)
    suspend fun delete(id: Long) = db.expenses().delete(id)
    suspend fun count(userId: Long): Int = db.expenses().count(userId)
    suspend fun totalOnDay(userId: Long, dayKey: String): Double = db.expenses().totalOnDay(userId, dayKey)
}

class FavoriteRepository(private val db: AppDatabase) {
    fun observe(userId: Long): Flow<List<Favorite>> = db.favorites().observe(userId)
    fun observeType(userId: Long, type: String): Flow<List<Favorite>> = db.favorites().observeType(userId, type)

    suspend fun isFavorite(userId: Long, type: String, refId: String): Boolean =
        db.favorites().find(userId, type, refId) != null

    /** Returns true when the item is now a favourite. */
    suspend fun toggle(userId: Long, type: String, refId: String, titleEn: String, titleTa: String, payload: String): Boolean {
        val existing = db.favorites().find(userId, type, refId)
        return if (existing != null) {
            db.favorites().remove(userId, type, refId)
            false
        } else {
            db.favorites().insert(
                Favorite(userId = userId, type = type, refId = refId, titleEn = titleEn, titleTa = titleTa, payload = payload)
            )
            true
        }
    }

    suspend fun remove(id: Long) = db.favorites().delete(id)
}

class BusinessRepository(private val db: AppDatabase) {
    fun observe(): Flow<List<com.nammahub.app.data.db.LocalBusinessListing>> = db.businesses().observe()
    suspend fun byId(id: String) = db.businesses().byId(id)
}

class ShoppingRepository(private val db: AppDatabase) {
    fun observe(userId: Long): Flow<List<ShoppingItem>> = db.shopping().observe(userId)
    suspend fun add(item: ShoppingItem) = db.shopping().insert(item)
    suspend fun setBought(id: Long, bought: Boolean) = db.shopping().setBought(id, bought)
    suspend fun delete(id: Long) = db.shopping().delete(id)
    suspend fun clearBought() = db.shopping().clearBought()
}

class FeedbackRepository(private val db: AppDatabase) {
    fun observe(userId: Long): Flow<List<FeedbackEntry>> = db.feedback().observe(userId)
    suspend fun submit(entry: FeedbackEntry): Long = db.feedback().insert(entry)
    suspend fun delete(id: Long) = db.feedback().delete(id)
}

class ActivityRepository(private val db: AppDatabase) {
    fun observe(userId: Long): Flow<List<ActivityLog>> = db.activity().observe(userId)
    suspend fun record(userId: Long, featureId: String, titleEn: String, titleTa: String) {
        db.activity().insert(ActivityLog(userId = userId, featureId = featureId, titleEn = titleEn, titleTa = titleTa))
    }
    suspend fun clear(userId: Long) = db.activity().clear(userId)
}

class NotificationRepository(private val db: AppDatabase) {
    fun observe(): Flow<List<com.nammahub.app.data.db.AppNotification>> = db.notifications().observe()
    fun observeUnread(): Flow<Int> = db.notifications().observeUnread()
    suspend fun markAllRead() = db.notifications().markAllRead()
    suspend fun clear() = db.notifications().clear()
}

/** Wires the local, offline-first data layer together. */
class AppGraph(
    val context: Context,
    val db: AppDatabase,
    val settings: SettingsStore
) {
    val secureStore = SecureStore()
    val seed = SeedManager(context, db)
    val users = UserRepository(db, secureStore)
    val rewards = RewardsRepository(db)
    val quiz = QuizRepository(db, rewards)
    val notes = NotesRepository(db)
    val tasks = TaskRepository(context, db)
    val expenses = ExpenseRepository(db)
    val favorites = FavoriteRepository(db)
    val businesses = BusinessRepository(db)
    val shopping = ShoppingRepository(db)
    val feedback = FeedbackRepository(db)
    val activity = ActivityRepository(db)
    val notifications = NotificationRepository(db)
    val export = ExportRepository(context, db)
}

class ExportRepository(private val context: Context, private val db: AppDatabase) {
    suspend fun writeBackup(userId: Long): java.io.File = withContext(Dispatchers.IO) {
        val user = db.users().byId(userId)
        val wallet = db.wallet().get(userId)
        val notes = db.notes().all(userId)
        val tasks = db.tasks().all(userId)
        val expenses = db.expenses().all(userId)
        val transactions = db.wallet().transactions(userId)
        val dir = java.io.File(context.cacheDir, "backups").apply { mkdirs() }
        val file = java.io.File(dir, "namma-hub-backup-${DateCalc.dayKey()}.json")
        val root = kotlinx.serialization.json.buildJsonObject {
            put("app", kotlinx.serialization.json.JsonPrimitive("NAMMA HUB"))
            put("exportedAt", kotlinx.serialization.json.JsonPrimitive(System.currentTimeMillis()))
            put("version", kotlinx.serialization.json.JsonPrimitive("1.0.0"))
            put("userName", kotlinx.serialization.json.JsonPrimitive(user?.displayName ?: ""))
            put("isGuest", kotlinx.serialization.json.JsonPrimitive(user?.isGuest ?: true))
            put("walletBalance", kotlinx.serialization.json.JsonPrimitive(wallet?.balance ?: 0))
            put("walletEarned", kotlinx.serialization.json.JsonPrimitive(wallet?.lifetimeEarned ?: 0))
            put("walletSpent", kotlinx.serialization.json.JsonPrimitive(wallet?.lifetimeSpent ?: 0))
            put(
                "notes",
                kotlinx.serialization.json.buildJsonArray {
                    notes.forEach { note ->
                        add(
                            kotlinx.serialization.json.buildJsonObject {
                                put("title", kotlinx.serialization.json.JsonPrimitive(note.title))
                                put("body", kotlinx.serialization.json.JsonPrimitive(note.body))
                                put("pinned", kotlinx.serialization.json.JsonPrimitive(note.pinned))
                                put("createdAt", kotlinx.serialization.json.JsonPrimitive(note.createdAt))
                                put("updatedAt", kotlinx.serialization.json.JsonPrimitive(note.updatedAt))
                            }
                        )
                    }
                }
            )
            put(
                "tasks",
                kotlinx.serialization.json.buildJsonArray {
                    tasks.forEach { task ->
                        add(
                            kotlinx.serialization.json.buildJsonObject {
                                put("title", kotlinx.serialization.json.JsonPrimitive(task.title))
                                put("notes", kotlinx.serialization.json.JsonPrimitive(task.notes))
                                put("done", kotlinx.serialization.json.JsonPrimitive(task.done))
                                put("dueAt", kotlinx.serialization.json.JsonPrimitive(task.dueAt))
                                put("reminderAt", kotlinx.serialization.json.JsonPrimitive(task.reminderAt))
                            }
                        )
                    }
                }
            )
            put(
                "expenses",
                kotlinx.serialization.json.buildJsonArray {
                    expenses.forEach { expense ->
                        add(
                            kotlinx.serialization.json.buildJsonObject {
                                put("amount", kotlinx.serialization.json.JsonPrimitive(expense.amount))
                                put("category", kotlinx.serialization.json.JsonPrimitive(expense.category))
                                put("note", kotlinx.serialization.json.JsonPrimitive(expense.note))
                                put("dayKey", kotlinx.serialization.json.JsonPrimitive(expense.dayKey))
                            }
                        )
                    }
                }
            )
            put(
                "rewardTransactions",
                kotlinx.serialization.json.buildJsonArray {
                    transactions.forEach { transaction ->
                        add(
                            kotlinx.serialization.json.buildJsonObject {
                                put("points", kotlinx.serialization.json.JsonPrimitive(transaction.points))
                                put("type", kotlinx.serialization.json.JsonPrimitive(transaction.type))
                                put("title", kotlinx.serialization.json.JsonPrimitive(transaction.titleEn))
                                put("dayKey", kotlinx.serialization.json.JsonPrimitive(transaction.dayKey))
                                put("createdAt", kotlinx.serialization.json.JsonPrimitive(transaction.createdAt))
                            }
                        )
                    }
                }
            )
        }
        file.writeText(root.toString())
        file
    }
}
