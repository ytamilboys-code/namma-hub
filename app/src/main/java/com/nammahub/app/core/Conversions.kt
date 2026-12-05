package com.nammahub.app.core

import kotlin.math.pow

// ---------------------------------------------------------------- unit conversion

data class UnitDef(val id: String, val en: String, val ta: String, val factorToBase: Double)

object Units {
    val length = listOf(
        UnitDef("mm", "Millimetre", "மில்லிமீட்டர்", 0.001),
        UnitDef("cm", "Centimetre", "சென்டிமீட்டர்", 0.01),
        UnitDef("m", "Metre", "மீட்டர்", 1.0),
        UnitDef("km", "Kilometre", "கிலோமீட்டர்", 1000.0),
        UnitDef("in", "Inch", "அங்குலம்", 0.0254),
        UnitDef("ft", "Foot", "அடி", 0.3048),
        UnitDef("yd", "Yard", "கஜம்", 0.9144),
        UnitDef("mi", "Mile", "மைல்", 1609.344)
    )

    val weight = listOf(
        UnitDef("mg", "Milligram", "மில்லிகிராம்", 0.000001),
        UnitDef("g", "Gram", "கிராம்", 0.001),
        UnitDef("kg", "Kilogram", "கிலோகிராம்", 1.0),
        UnitDef("t", "Tonne", "டன்", 1000.0),
        UnitDef("oz", "Ounce", "ஔன்ஸ்", 0.028349523125),
        UnitDef("lb", "Pound", "பவுண்டு", 0.45359237)
    )

    val area = listOf(
        UnitDef("sqft", "Square foot", "சதுர அடி", 1.0),
        UnitDef("sqm", "Square metre", "சதுர மீட்டர்", 10.7639104167),
        UnitDef("sqyd", "Square yard", "சதுர கஜம்", 9.0),
        UnitDef("cent", "Cent", "சென்ட்", 435.6),
        UnitDef("ground", "Ground", "கிரவுண்ட்", 2400.0),
        UnitDef("acre", "Acre", "ஏக்கர்", 43560.0),
        UnitDef("hectare", "Hectare", "ஹெக்டேர்", 107639.104167),
        UnitDef("sqkm", "Square kilometre", "சதுர கிலோமீட்டர்", 10763910.4167)
    )

    /** Tamil Nadu land units. 1 acre = 100 cent = 43,560 sq ft; 1 ground = 2,400 sq ft. */
    val land = listOf(
        UnitDef("sqft", "Square foot", "சதுர அடி", 1.0),
        UnitDef("cent", "Cent", "சென்ட்", 435.6),
        UnitDef("ground", "Ground", "கிரவுண்ட்", 2400.0),
        UnitDef("acre", "Acre", "ஏக்கர்", 43560.0),
        UnitDef("hectare", "Hectare", "ஹெக்டேர்", 107639.104167),
        UnitDef("sqm", "Square metre", "சதுர மீட்டர்", 10.7639104167)
    )

    fun convert(value: Double, from: UnitDef, to: UnitDef): Double =
        value * from.factorToBase / to.factorToBase

    fun temperature(value: Double, from: String, to: String): Double {
        val celsius = when (from) {
            "C" -> value
            "F" -> (value - 32.0) * 5.0 / 9.0
            "K" -> value - 273.15
            else -> value
        }
        return when (to) {
            "C" -> celsius
            "F" -> celsius * 9.0 / 5.0 + 32.0
            "K" -> celsius + 273.15
            else -> celsius
        }
    }

    fun centToSqft(cent: Double) = cent * 435.6
    fun acreToCent(acre: Double) = acre * 100.0
    fun groundToSqft(ground: Double) = ground * 2400.0
}

// ---------------------------------------------------------------- finance

object Finance {
    /** Monthly EMI for principal, annual interest rate (%) and tenure in months. */
    fun emi(principal: Double, annualRate: Double, months: Int): Double {
        require(principal >= 0 && months > 0 && annualRate >= 0)
        if (annualRate == 0.0) return principal / months
        val r = annualRate / 12.0 / 100.0
        val factor = (1 + r).pow(months)
        return principal * r * factor / (factor - 1)
    }

    data class EmiResult(
        val emi: Double,
        val totalPayment: Double,
        val totalInterest: Double,
        val principal: Double
    )

    fun emiResult(principal: Double, annualRate: Double, months: Int): EmiResult {
        val emi = emi(principal, annualRate, months)
        val total = emi * months
        return EmiResult(emi, total, total - principal, principal)
    }

    fun simpleInterest(principal: Double, annualRate: Double, years: Double): Double =
        principal * annualRate * years / 100.0

    fun compoundInterest(
        principal: Double,
        annualRate: Double,
        years: Double,
        timesPerYear: Int
    ): Double {
        require(timesPerYear > 0)
        if (principal == 0.0) return 0.0
        val amount = principal * (1 + annualRate / 100.0 / timesPerYear).pow(timesPerYear * years)
        return amount - principal
    }

    fun gst(amount: Double, rate: Double, inclusive: Boolean): Pair<Double, Double> {
        // returns (base, gst)
        return if (inclusive) {
            val base = amount / (1 + rate / 100.0)
            base to amount - base
        } else {
            amount to amount * rate / 100.0
        }
    }

    fun discount(price: Double, discountPercent: Double): Pair<Double, Double> {
        val saving = price * discountPercent / 100.0
        return (price - saving) to saving
    }

    fun addYearsMonths(start: java.util.Calendar, years: Int, months: Int): java.util.Calendar {
        val c = start.clone() as java.util.Calendar
        c.add(java.util.Calendar.YEAR, years)
        c.add(java.util.Calendar.MONTH, months)
        return c
    }
}

// ---------------------------------------------------------------- points rules

object PointsRules {
    const val CHECKIN_BASE = 10
    const val CHECKIN_STREAK_BONUS = 5
    const val CHECKIN_MAX_STREAK_BONUS = 35
    const val QUIZ_CORRECT_POINTS = 2
    const val QUIZ_MAX_POINTS = 20
    const val QUIZ_DAILY_LIMIT = 3
    const val AD_REWARD_POINTS = 15
    const val AD_DAILY_LIMIT = 5
    const val AD_MIN_INTERVAL_MS = 60_000L
    const val PROFILE_TASK_POINTS = 20
    const val NOTE_TASK_POINTS = 10
    const val EXPENSE_TASK_POINTS = 10

    fun checkInPoints(streak: Int): Int =
        CHECKIN_BASE + (streak.coerceIn(1, 7) * CHECKIN_STREAK_BONUS)

    fun quizPoints(correct: Int): Int =
        (correct * QUIZ_CORRECT_POINTS).coerceAtMost(QUIZ_MAX_POINTS)

    fun canClaimToday(todayCount: Int, dailyLimit: Int): Boolean = todayCount < dailyLimit

    fun nextStreak(lastDayKey: String?, todayKey: String, yesterdayKey: String, currentStreak: Int): Int {
        return when (lastDayKey) {
            todayKey -> currentStreak
            yesterdayKey -> currentStreak + 1
            else -> 1
        }
    }
}
