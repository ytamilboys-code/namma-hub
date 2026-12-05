package com.nammahub.app.data

import android.content.Context
import com.nammahub.app.data.db.AppDatabase
import com.nammahub.app.data.db.AppNotification
import com.nammahub.app.data.db.LocalBusinessListing
import com.nammahub.app.data.db.QuizQuestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class QuizSeed(
    val id: String,
    val category: String,
    val difficulty: String,
    val questionEn: String,
    val questionTa: String,
    val optionsEn: List<String>,
    val optionsTa: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationTa: String
)

@Serializable
private data class BusinessSeed(
    val id: String,
    val nameEn: String,
    val nameTa: String,
    val category: String,
    val areaEn: String,
    val areaTa: String,
    val phone: String = "",
    val addressEn: String,
    val addressTa: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val isSample: Boolean = true,
    val openHours: String = ""
)

/** Loads bundled educational and directory content into Room exactly once. */
class SeedManager(private val context: Context, private val db: AppDatabase) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (db.quiz().count() == 0) {
            val text = context.assets.open("seed/quiz.json").bufferedReader().use { it.readText() }
            val seeds = json.decodeFromString<List<QuizSeed>>(text)
            db.quiz().insertAll(
                seeds.map {
                    QuizQuestion(
                        id = it.id,
                        category = it.category,
                        difficulty = it.difficulty,
                        questionEn = it.questionEn,
                        questionTa = it.questionTa,
                        optionsEn = it.optionsEn.joinToString("|"),
                        optionsTa = it.optionsTa.joinToString("|"),
                        correctIndex = it.correctIndex,
                        explanationEn = it.explanationEn,
                        explanationTa = it.explanationTa
                    )
                }
            )
        }
        if (db.businesses().count() == 0) {
            val text = context.assets.open("seed/businesses.json").bufferedReader().use { it.readText() }
            val seeds = json.decodeFromString<List<BusinessSeed>>(text)
            db.businesses().insertAll(
                seeds.map {
                    LocalBusinessListing(
                        id = it.id,
                        nameEn = it.nameEn,
                        nameTa = it.nameTa,
                        category = it.category,
                        areaEn = it.areaEn,
                        areaTa = it.areaTa,
                        phone = it.phone,
                        addressEn = it.addressEn,
                        addressTa = it.addressTa,
                        descriptionEn = it.descriptionEn,
                        descriptionTa = it.descriptionTa,
                        isSample = it.isSample,
                        openHours = it.openHours
                    )
                }
            )
        }
        if (db.notifications().count() == 0) {
            val now = System.currentTimeMillis()
            db.notifications().upsertAll(
                ContentLibrary.announcements.mapIndexed { index, (id, title, body) ->
                    AppNotification(
                        id = id,
                        titleEn = title.first,
                        titleTa = title.second,
                        bodyEn = body.first,
                        bodyTa = body.second,
                        createdAt = now - index * 3_600_000L
                    )
                }
            )
        }
    }
}
