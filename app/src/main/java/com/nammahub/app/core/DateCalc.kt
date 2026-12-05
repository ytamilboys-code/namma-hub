package com.nammahub.app.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Date-only helpers. All calculations use UTC so device timezone changes cannot shift a day. */
object DateCalc {
    val utc: TimeZone = TimeZone.getTimeZone("UTC")

    fun calendar(millis: Long = System.currentTimeMillis(), timeZone: TimeZone = utc): Calendar =
        Calendar.getInstance(timeZone).apply { timeInMillis = millis }

    fun dayKey(millis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = utc }.format(Date(millis))

    fun yesterdayKey(): String =
        dayKey(System.currentTimeMillis() - 24L * 60 * 60 * 1000)

    fun displayDate(millis: Long): String =
        SimpleDateFormat("dd MMM yyyy", Locale.US).apply { timeZone = utc }.format(Date(millis))

    fun displayDateTime(millis: Long): String =
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(millis))

    fun displayTime(millis: Long): String =
        SimpleDateFormat("hh:mm a", Locale.US).format(Date(millis))

    data class Age(
        val years: Int,
        val months: Int,
        val days: Int,
        val totalDays: Long,
        val nextBirthday: Long,
        val daysToNextBirthday: Long
    )

    fun age(birthMillis: Long, nowMillis: Long = System.currentTimeMillis()): Age {
        require(nowMillis >= birthMillis) { "Birth date is in the future" }
        val birth = calendar(birthMillis)
        val now = calendar(nowMillis)
        var years = now.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
        var months = now.get(Calendar.MONTH) - birth.get(Calendar.MONTH)
        var days = now.get(Calendar.DAY_OF_MONTH) - birth.get(Calendar.DAY_OF_MONTH)
        if (days < 0) {
            months--
            val prevMonth = (now.clone() as Calendar).apply {
                add(Calendar.MONTH, -1)
            }
            days += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
        }
        if (months < 0) {
            years--
            months += 12
        }
        val totalDays = (dayStart(nowMillis) - dayStart(birthMillis)) / (24L * 60 * 60 * 1000)
        var next = (calendar(birthMillis)).apply {
            set(Calendar.YEAR, now.get(Calendar.YEAR))
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (next.timeInMillis < dayStart(nowMillis)) next.add(Calendar.YEAR, 1)
        val daysToNext = (next.timeInMillis - dayStart(nowMillis)) / (24L * 60 * 60 * 1000)
        return Age(years, months, days, totalDays, next.timeInMillis, daysToNext)
    }

    fun dayStart(millis: Long): Long =
        calendar(millis).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    fun addDays(millis: Long, days: Int): Long =
        calendar(millis).apply { add(Calendar.DAY_OF_MONTH, days) }.timeInMillis

    fun daysBetween(startMillis: Long, endMillis: Long): Long =
        (dayStart(endMillis) - dayStart(startMillis)) / (24L * 60 * 60 * 1000)

    fun dateFromPicker(utcMillis: Long): Long = dayStart(utcMillis)

    fun pickerMillis(year: Int, monthZeroBased: Int, day: Int): Long =
        Calendar.getInstance(utc).apply {
            clear()
            set(year, monthZeroBased, day, 0, 0, 0)
        }.timeInMillis
}
