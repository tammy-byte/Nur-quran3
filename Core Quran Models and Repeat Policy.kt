package com.nurquran.core.model

/**
 * Kur'an-ı Kerim sure üst verilerini temsil eden temel alan modeli.
 */
data class Surah(
    val number: Int,
    val nameArabic: String,
    val nameTurkish: String,
    val ayahCount: Int,
    val revelationType: String,
    val juzStart: Int
)

/**
 * Kelime kelime meal ve kök analizi için model.
 */
data class WordMeaning(
    val position: Int,
    val arabicWord: String,
    val turkishMeaning: String,
    val rootWord: String? = null
)

/**
 * Hem Arapça metin, hem tecvid işaretlemesi, hem Türkçe meal hem de ses bağlantısını taşıyan ayet modeli.
 */
data class Ayah(
    val id: Int,
    val surahNumber: Int,
    val ayahNumber: Int,
    val juzNumber: Int,
    val pageNumber: Int,
    val textArabic: String,
    val textTajweedHtml: String? = null,
    val translationTurkish: String,
    val audioUrl: String,
    val words: List<WordMeaning> = emptyList()
)

/**
 * Kullanıcının kaydettiği ayet yer imleri ve kişisel notları.
 */
data class Bookmark(
    val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val note: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Son okunan konum ve hatim ilerleme yüzdesi hesaplayıcısı.
 */
data class ReadingProgress(
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun completionPercentage(totalPages: Int = 604): Float {
        if (totalPages <= 0) return 0f
        return (pageNumber.coerceIn(1, totalPages).toFloat() / totalPages) * 100f
    }
}

enum class ReaderThemeMode {
    SYSTEM, SEPIA, AMOLED
}

enum class ReaderViewMode {
    LIST, MUSHAF_PAGE
}

enum class ReciterOption(val id: String, val displayName: String) {
    ALAFASY("ar.alafasy", "Mişari Raşid el-Afasi"),
    ABDUL_BASIT("ar.abdulbasitmurattal", "Abdülbasit Abdüssamed"),
    HUSARY("ar.husary", "Mahmud Halil el-Husari"),
    MINSHAWI("ar.minshawi", "Muhammed Sıddık el-Minşavi")
}

data class ReaderTypographyConfig(
    val arabicFontSizeSp: Float = 28f,
    val translationFontSizeSp: Float = 16f,
    val arabicLineHeightMultiplier: Float = 1.85f,
    val showTajweedColors: Boolean = true
)

/**
 * Hafızlık ve ezber çalışmaları için ayet tekrarı, aralık döngüsü ve ayetler arası bekleme süresi politikası.
 */
data class AudioRepeatPolicy(
    val rangeStartAyah: Int = 1,
    val rangeEndAyah: Int = 1,
    val singleAyahRepeatCount: Int = 1,
    val rangeRepeatCount: Int = 1,
    val pauseBetweenAyahsMs: Long = 0L
) {
    sealed interface NextAction {
        data class RepeatCurrentAyah(val nextAyahIteration: Int, val pauseMs: Long) : NextAction
        data class AdvanceToAyah(val ayahNumber: Int, val rangeIteration: Int, val pauseMs: Long) : NextAction
        data object StopPlayback : NextAction
    }

    fun evaluateNext(
        currentAyah: Int,
        currentAyahIteration: Int,
        currentRangeIteration: Int
    ): NextAction {
        if (currentAyahIteration < singleAyahRepeatCount) {
            return NextAction.RepeatCurrentAyah(
                nextAyahIteration = currentAyahIteration + 1,
                pauseMs = pauseBetweenAyahsMs
            )
        }
        if (currentAyah < rangeEndAyah) {
            return NextAction.AdvanceToAyah(
                ayahNumber = currentAyah + 1,
                rangeIteration = currentRangeIteration,
                pauseMs = pauseBetweenAyahsMs
            )
        }
        if (currentRangeIteration < rangeRepeatCount) {
            return NextAction.AdvanceToAyah(
                ayahNumber = rangeStartAyah,
                rangeIteration = currentRangeIteration + 1,
                pauseMs = pauseBetweenAyahsMs
            )
        }
        return NextAction.StopPlayback
    }
}