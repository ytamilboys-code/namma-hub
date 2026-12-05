package com.nammahub.app.core

import androidx.compose.runtime.compositionLocalOf

enum class Language(val code: String) {
    EN("en"),
    TA("ta");

    companion object {
        fun from(code: String?): Language = if (code == TA.code) TA else EN
    }
}

/** Language picked in Settings; every screen reads it through this local. */
val LocalLanguage = compositionLocalOf { Language.EN }

fun Language.text(en: String, ta: String): String = if (this == Language.TA) ta else en

/** Shared, high-traffic labels. Screen specific copy is written inline with [tr] for clarity. */
object CommonStrings {
    const val APP_NAME = "NAMMA HUB"
    const val TAGLINE_EN = "Everything You Need in One App."
    const val TAGLINE_TA = "உங்களுக்குத் தேவையான அனைத்தும் ஒரே ஆப்பில்."

    val navHome = Pair("Home", "முகப்பு")
    val navTools = Pair("Tools", "கருவிகள்")
    val navLearn = Pair("Learn", "கற்க")
    val navRewards = Pair("Rewards", "வெகுமதிகள்")
    val navProfile = Pair("Profile", "சுயவிவரம்")

    val save = Pair("Save", "சேமி")
    val cancel = Pair("Cancel", "ரத்து")
    val delete = Pair("Delete", "நீக்கு")
    val share = Pair("Share", "பகிர்")
    val copy = Pair("Copy", "நகலெடு")
    val retry = Pair("Retry", "மீண்டும்")
    val close = Pair("Close", "மூடு")
    val back = Pair("Back", "பின்செல்")
    val search = Pair("Search", "தேடு")
    val add = Pair("Add", "சேர்")
    val edit = Pair("Edit", "திருத்து")
    val done = Pair("Done", "முடிந்தது")
    val next = Pair("Next", "அடுத்து")
    val yes = Pair("Yes", "ஆம்")
    val no = Pair("No", "இல்லை")
    val offline = Pair("Works offline", "இணையம் இல்லாமல் வேலை செய்யும்")
    val future = Pair("Future feature", "எதிர்கால அம்சம்")
    val points = Pair("Points", "புள்ளிகள்")
    val sampleData = Pair("Sample data", "மாதிரி தரவு")
    val localOnly = Pair("Saved only on this device", "இந்த சாதனத்தில் மட்டும் சேமிக்கப்படும்")
}

fun formatNumber(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "—"
    if (value == 0.0) return "0"
    val abs = kotlin.math.abs(value)
    return when {
        abs >= 1_000_000_000 -> trim(value / 1_000_000_000.0) + "B"
        abs >= 1_000_000 -> trim(value / 1_000_000.0) + "M"
        abs >= 100_000 -> trim(value / 1_000.0) + "K"
        else -> trim(value)
    }
}

private fun trim(value: Double): String {
    val rounded = kotlin.math.round(value * 1_000_000.0) / 1_000_000.0
    return if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString()
    else java.math.BigDecimal(rounded.toString()).stripTrailingZeros().toPlainString()
}

/** Human-friendly decimal up to [maxDecimals] places, without trailing zeros. */
fun formatDecimal(value: Double, maxDecimals: Int = 6): String {
    if (value.isNaN() || value.isInfinite()) return "—"
    if (value == 0.0) return "0"
    val rounded = java.math.BigDecimal(value).setScale(maxDecimals, java.math.RoundingMode.HALF_UP)
    return rounded.stripTrailingZeros().toPlainString()
}

fun formatMoney(value: Double): String =
    "₹" + java.text.NumberFormat.getNumberInstance(java.util.Locale("en", "IN")).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }.format(value)
