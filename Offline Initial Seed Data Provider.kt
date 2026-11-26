package com.nurquran.core.database

import javax.inject.Inject
import javax.inject.Singleton

/**
 * İlk kurulumda veritabanı boşsa temel sure listesini ve Fatiha Suresi'ni çevrimdışı olarak yükler.
 */
@Singleton
class QuranSeedInitializer @Inject constructor(
    private val dao: NurDao
) {
    suspend fun ensureSeeded() {
        if (dao.getSurahCount() > 0) return

        val initialSurahs = listOf(
            SurahEntity(1, "سُورَةُ ٱلْفَاتِحَةِ", "Fatiha", 7, "Mekki", 1),
            SurahEntity(2, "سُورَةُ البَقَرَةِ", "Bakara", 286, "Medeni", 1),
            SurahEntity(3, "سُورَةُ آلِ عِمۡرَانَ", "Âl-i İmrân", 200, "Medeni", 3),
            SurahEntity(4, "سُورَةُ النِّسَاءِ", "Nisâ", 176, "Medeni", 4),
            SurahEntity(5, "سُورَةُ المَائـِدَةِ", "Mâide", 120, "Medeni", 6),
            SurahEntity(18, "سُورَةُ الكَهۡفِ", "Kehf", 110, "Mekki", 15),
            SurahEntity(36, "سُورَةُ يسٓ", "Yâsîn", 83, "Mekki", 22),
            SurahEntity(55, "سُورَةُ الرَّحۡمَٰن", "Rahmân", 78, "Medeni", 27),
            SurahEntity(56, "سُورَةُ الوَاقِعَةِ", "Vâkıa", 96, "Mekki", 27),
            SurahEntity(67, "سُورَةُ المُلۡكِ", "Mülk", 30, "Mekki", 29),
            SurahEntity(78, "سُورَةُ النَّبَإِ", "Nebe", 40, "Mekki", 30),
            SurahEntity(112, "سُورَةُ الإِخۡلَاصِ", "İhlâs", 4, "Mekki", 30),
            SurahEntity(113, "سُورَةُ الفَلَقِ", "Felak", 5, "Mekki", 30),
            SurahEntity(114, "سُورَةُ النَّاسِ", "Nâs", 6, "Mekki", 30)
        )
        dao.upsertSurahs(initialSurahs)

        val fatihaAyahs = listOf(
            AyahEntity(
                id = 1,
                surahNumber = 1,
                ayahNumber = 1,
                juzNumber = 1,
                pageNumber = 1,
                textArabic = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                textTajweedHtml = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                translationTurkish = "Rahmân ve Rahîm olan Allah'ın adıyla.",
                audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/1.mp3",
                wordsJson = """[{"pos":1,"ar":"بِسْمِ","tr":"Adıyla","root":"س م و"},{"pos":2,"ar":"ٱللَّهِ","tr":"Allah'ın","root":"أ ل ه"},{"pos":3,"ar":"ٱلرَّحْمَٰنِ","tr":"Rahmân","root":"ر ح م"},{"pos":4,"ar":"ٱلرَّحِيمِ","tr":"Rahîm","root":"ر ح م"}]"""
            ),
            AyahEntity(
                id = 2,
                surahNumber = 1,
                ayahNumber = 2,
                juzNumber = 1,
                pageNumber = 1,
                textArabic = "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
                textTajweedHtml = "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
                translationTurkish = "Hamd, âlemlerin Rabbi Allah'a mahsustur.",
                audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/2.mp3",
                wordsJson = """[{"pos":1,"ar":"ٱلْحَمْدُ","tr":"Hamd / Övgü","root":"ح م د"},{"pos":2,"ar":"لِلَّهِ","tr":"Allah'a mahsustur","root":"أ ل ه"},{"pos":3,"ar":"رَبِّ","tr":"Rabbi","root":"ر ب ب"},{"pos":4,"ar":"ٱلْعَٰلَمِينَ","tr":"Âlemlerin","root":"ع ل م"}]"""
            ),
            AyahEntity(
                id = 3,
                surahNumber = 1,
                ayahNumber = 3,
                juzNumber = 1,
                pageNumber = 1,
                textArabic = "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                textTajweedHtml = "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                translationTurkish = "O, Rahmân'dır ve Rahîm'dir.",
                audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/3.mp3",
                wordsJson = null
            ),
            AyahEntity(
                id = 4,
                surahNumber = 1,
                ayahNumber = 4,
                juzNumber = 1,
                pageNumber = 1,
                textArabic = "مَٰلِكِ يَوْمِ ٱلدِّينِ",
                textTajweedHtml = "مَٰلِكِ يَوْمِ ٱلدِّينِ",
                translationTurkish = "Din (hesap) gününün sahibidir.",
                audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/4.mp3",
                wordsJson = null
            ),
            AyahEntity(
                id = 5,
                surahNumber = 1,
                ayahNumber = 5,
                juzNumber = 1,
                pageNumber = 1,
                textArabic = "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                textTajweedHtml = "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                translationTurkish = "(Rabbimiz!) Ancak sana kulluk eder ve yalnız senden yardım dileriz.",
                audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/5.mp3",
                wordsJson = null
            ),
            AyahEntity(
                id = 6,
                surahNumber = 1,
                ayahNumber = 6,
                juzNumber = 1,
                pageNumber = 1,
                textArabic = "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ",
                textTajweedHtml = "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ",
                translationTurkish = "Bizi dosdoğru yola ilet.",
                audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6.mp3",
                wordsJson = null
            ),
            AyahEntity(
                id = 7,
                surahNumber = 1,
                ayahNumber = 7,
                juzNumber = 1,
                pageNumber = 1,
                textArabic = "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ",
                textTajweedHtml = "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا [madd:ٱلضَّآلِّينَ]",
                translationTurkish = "Kendilerine nimet verdiklerinin yoluna; gazaba uğrayanların ve sapıtanların yoluna değil.",
                audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/7.mp3",
                wordsJson = null
            )
        )
        dao.upsertAyahs(fatihaAyahs)
    }
}