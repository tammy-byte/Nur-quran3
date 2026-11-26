package com.nurquran.core.network

import retrofit2.http.GET
import retrofit2.http.Path

data class SurahSummaryDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val numberOfAyahs: Int,
    val revelationType: String
)

data class SurahListResponse(
    val code: Int,
    val data: List<SurahSummaryDto>
)

data class AyahDto(
    val number: Int,
    val numberInSurah: Int,
    val juz: Int,
    val page: Int,
    val text: String,
    val audio: String?
)

data class SurahDetailDto(
    val number: Int,
    val ayahs: List<AyahDto>
)

data class QuranMultiEditionResponse(
    val code: Int,
    val data: List<SurahDetailDto>
)

interface QuranApi {
    @GET("v1/surah")
    suspend fun getAllSurahs(): SurahListResponse

    /**
     * Tek istekte Arapça metin, Türkçe Diyanet meali ve ses bağlantısını paralel çeker.
     * Örn: editions = "quran-uthmani,tr.diyanet,ar.alafasy"
     */
    @GET("v1/surah/{surahNumber}/editions/{editions}")
    suspend fun getSurahMultiEdition(
        @Path("surahNumber") surahNumber: Int,
        @Path("editions") editions: String = "quran-uthmani,tr.diyanet,ar.alafasy"
    ): QuranMultiEditionResponse
}