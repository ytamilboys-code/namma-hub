package com.nammahub.app.core

data class SecurityQuestion(val key: String, val en: String, val ta: String) {
    fun text(language: Language): String = language.text(en, ta)
}

object SecurityQuestions {
    val all = listOf(
        SecurityQuestion("first_school", "What was the name of your first school?", "உங்கள் முதல் பள்ளியின் பெயர் என்ன?"),
        SecurityQuestion("birth_city", "In which city were you born?", "நீங்கள் பிறந்த ஊர் எது?"),
        SecurityQuestion("favourite_food", "What is your favourite food?", "உங்களுக்கு பிடித்த உணவு என்ன?"),
        SecurityQuestion("pet_name", "What was your first pet's name?", "உங்கள் முதல் செல்லப்பிராணியின் பெயர் என்ன?"),
        SecurityQuestion("mother_tongue", "What is your mother tongue?", "உங்கள் தாய்மொழி என்ன?")
    )

    fun byKey(key: String): SecurityQuestion? = all.firstOrNull { it.key == key }
}
