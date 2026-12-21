package com.example.ai

/**
 * Detects whether the user's speech or text is Hindi, English, or Hinglish.
 */
object LanguageDetector {

    private val HINDI_UNICODE_RANGE = Regex("[\\u0900-\\u097F]")

    // Common Hinglish words and markers
    private val HINGLISH_KEYWORDS = setOf(
        "kya", "kaise", "batao", "karo", "mera", "meri", "hum", "tum", "aap", "hai",
        "hain", "nahi", "tha", "raha", "rahe", "kuch", "shukriya", "dhanyawad",
        "namaste", "theek", "bolo", "chalo", "kyu", "kyun", "kab", "kaha", "kahan",
        "kitna", "kaun", "sunao", "madad", "app", "phone", "video", "dikhaye"
    )

    enum class DetectedLanguage(val label: String, val localeCode: String) {
        ENGLISH("English", "en"),
        HINDI("हिंदी (Hindi)", "hi"),
        HINGLISH("Hinglish", "hi-IN")
    }

    fun detect(text: String): DetectedLanguage {
        if (text.isBlank()) return DetectedLanguage.ENGLISH

        // Check for Devanagari script
        if (HINDI_UNICODE_RANGE.containsMatchIn(text)) {
            return DetectedLanguage.HINDI
        }

        // Check for Hinglish vocabulary
        val words = text.lowercase().split(Regex("[^a-zA-Z]+")).filter { it.isNotBlank() }
        val hinglishCount = words.count { it in HINGLISH_KEYWORDS }

        return if (hinglishCount >= 1 || (words.isNotEmpty() && hinglishCount.toDouble() / words.size > 0.15)) {
            DetectedLanguage.HINGLISH
        } else {
            DetectedLanguage.ENGLISH
        }
    }
}
