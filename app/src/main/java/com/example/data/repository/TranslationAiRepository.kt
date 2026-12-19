package com.example.data.repository

import com.example.data.db.VelaDao

data class TranslationResult(
    val sourceText: String,
    val translatedText: String,
    val targetLanguageName: String,
    val targetLanguageCode: String,
    val isOfflineDictionaryMatch: Boolean,
    val isPlaceholder: Boolean,
    val notice: String? = null
)

interface TranslationAiRepository {
    suspend fun translate(text: String, targetLanguageCode: String, targetLanguageName: String): TranslationResult
}

/**
 * Firebase setup was declined by the user, so AI calls are routed through this
 * local placeholder implementation. Exact single-word English->Burmese lookups
 * use the bundled offline Room dictionary; other inputs return clearly labeled
 * sample preview text with a Firebase setup notice.
 */
class PlaceholderTranslationAiRepository(
    private val dao: VelaDao
) : TranslationAiRepository {
    override suspend fun translate(
        text: String,
        targetLanguageCode: String,
        targetLanguageName: String
    ): TranslationResult {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) {
            return TranslationResult(
                sourceText = "",
                translatedText = "",
                targetLanguageName = targetLanguageName,
                targetLanguageCode = targetLanguageCode,
                isOfflineDictionaryMatch = false,
                isPlaceholder = true,
                notice = "Enter text to translate."
            )
        }

        // First try real bundled offline English -> Burmese dictionary match!
        if (targetLanguageCode == "my") {
            val exact = dao.findExactWord(cleaned)
            if (exact != null) {
                return TranslationResult(
                    sourceText = cleaned,
                    translatedText = "${exact.burmese}\n(${exact.pronunciation}) • ${exact.partOfSpeech}\n\nExample: ${exact.exampleEn}\n${exact.exampleMy}",
                    targetLanguageName = targetLanguageName,
                    targetLanguageCode = targetLanguageCode,
                    isOfflineDictionaryMatch = true,
                    isPlaceholder = false,
                    notice = "Matched from built-in offline English–Burmese dictionary."
                )
            }
        }

        val sampleTranslation = when (targetLanguageCode) {
            "my" -> "[Sample Preview — MY] 「$cleaned」\n→ (Full AI sentence translation to Burmese requires Firebase AI Logic. Use the offline Dictionary tab for 155+ real entries, or tap 'Open in Google Translate' below.)"
            "ja" -> "[Sample Preview — JA] 「$cleaned」"
            "ko" -> "[Sample Preview — KO] 「$cleaned」"
            "zh-CN" -> "[Sample Preview — ZH] 「$cleaned」"
            "th" -> "[Sample Preview — TH] 「$cleaned」"
            "es" -> "[Sample Preview — ES] \"$cleaned\""
            "fr" -> "[Sample Preview — FR] \"$cleaned\""
            "de" -> "[Sample Preview — DE] \"$cleaned\""
            "hi" -> "[Sample Preview — HI] \"$cleaned\""
            "ar" -> "[Sample Preview — AR] \"$cleaned\""
            else -> "[Sample Preview — ${targetLanguageCode.uppercase()}] \"$cleaned\""
        }

        return TranslationResult(
            sourceText = cleaned,
            translatedText = sampleTranslation,
            targetLanguageName = targetLanguageName,
            targetLanguageCode = targetLanguageCode,
            isOfflineDictionaryMatch = false,
            isPlaceholder = true,
            notice = "AI translation requires Firebase. Enable Firebase AI Logic for live neural translation, or use Google Translate web mode."
        )
    }
}
