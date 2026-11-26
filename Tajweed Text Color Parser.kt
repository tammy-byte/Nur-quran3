package com.nurquran.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

/**
 * Tecvid kurallarını (Gunne, İhfa, İdgam, Kalkale, Med) renkli AnnotatedString olarak işler.
 * Etiket formatı: [rule:metin] örn. [ghunnah:إِنَّ] veya düz metin fallback.
 */
object TajweedTextParser {
    private val ruleColors = mapOf(
        "ghunnah" to Color(0xFFD84315),   // Gunne - Turuncu/Kırmızı
        "ikhfa" to Color(0xFF1565C0),     // İhfa - Mavi
        "idgham" to Color(0xFF2E7D32),    // İdgam - Yeşil
        "qalqalah" to Color(0xFF6A1B9A),  // Kalkale - Mor
        "madd" to Color(0xFFC62828)       // Med - Koyu Kırmızı
    )

    private val tagRegex = Regex("\\[(ghunnah|ikhfa|idgham|qalqalah|madd):([^\\]]+)]")

    fun parse(
        plainArabic: String,
        tajweedTaggedText: String?,
        enabled: Boolean
    ): AnnotatedString {
        if (!enabled || tajweedTaggedText.isNullOrBlank()) {
            return AnnotatedString(plainArabic)
        }

        return buildAnnotatedString {
            var lastIndex = 0
            for (match in tagRegex.findAll(tajweedTaggedText)) {
                val range = match.range
                if (range.first > lastIndex) {
                    append(tajweedTaggedText.substring(lastIndex, range.first))
                }
                val rule = match.groupValues[1]
                val segment = match.groupValues[2]
                val color = ruleColors[rule]
                if (color != null) {
                    withStyle(SpanStyle(color = color)) {
                        append(segment)
                    }
                } else {
                    append(segment)
                }
                lastIndex = range.last + 1
            }
            if (lastIndex < tajweedTaggedText.length) {
                append(tajweedTaggedText.substring(lastIndex))
            }
        }
    }
}