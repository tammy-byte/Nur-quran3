package com.nurquran.feature.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nurquran.core.database.AyahEntity
import com.nurquran.core.database.BookmarkEntity
import com.nurquran.core.database.NurDao
import com.nurquran.core.database.ReadingProgressEntity
import com.nurquran.core.model.AudioRepeatPolicy
import com.nurquran.core.model.Ayah
import com.nurquran.core.model.ReaderThemeMode
import com.nurquran.core.model.ReaderTypographyConfig
import com.nurquran.core.model.ReaderViewMode
import com.nurquran.core.model.WordMeaning
import com.nurquran.core.network.QuranApi
import com.nurquran.core.player.QuranAudioController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import javax.inject.Inject

data class ReaderUiState(
    val surahNumber: Int = 1,
    val ayahs: List<Ayah> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val bookmarkedAyahNumbers: Set<Int> = emptySet(),
    val activePlayingAyah: Int? = null,
    val isPlaying: Boolean = false,
    val currentAyahIteration: Int = 1,
    val themeMode: ReaderThemeMode = ReaderThemeMode.SYSTEM,
    val viewMode: ReaderViewMode = ReaderViewMode.LIST,
    val typography: ReaderTypographyConfig = ReaderTypographyConfig(),
    val selectedWord: WordMeaning? = null,
    val repeatPolicy: AudioRepeatPolicy = AudioRepeatPolicy()
)

@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val dao: NurDao,
    private val api: QuranApi,
    private val audioController: QuranAudioController
) : ViewModel() {

    private val selectedSurah = MutableStateFlow(1)
    private val isLoading = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val themeMode = MutableStateFlow(ReaderThemeMode.SYSTEM)
    private val viewMode = MutableStateFlow(ReaderViewMode.LIST)
    private val typography = MutableStateFlow(ReaderTypographyConfig())
    private val selectedWord = MutableStateFlow<WordMeaning?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val ayahsFlow = selectedSurah.flatMapLatest { surah ->
        dao.observeAyahsBySurah(surah).map { entities ->
            val mapped = entities.map { entity ->
                Ayah(
                    id = entity.id,
                    surahNumber = entity.surahNumber,
                    ayahNumber = entity.ayahNumber,
                    juzNumber = entity.juzNumber,
                    pageNumber = entity.pageNumber,
                    textArabic = entity.textArabic,
                    textTajweedHtml = entity.textTajweedHtml,
                    translationTurkish = entity.translationTurkish,
                    audioUrl = entity.audioUrl,
                    words = parseWordsJson(entity.wordsJson)
                )
            }
            if (mapped.isNotEmpty()) {
                audioController.setPlaylist(surah, mapped)
            }
            mapped
        }
    }

    private val bookmarksFlow = combine(selectedSurah, dao.observeBookmarks()) { surah, list ->
        list.filter { it.surahNumber == surah }.map { it.ayahNumber }.toSet()
    }

    val uiState: StateFlow<ReaderUiState> = combine(
        selectedSurah,
        ayahsFlow,
        bookmarksFlow,
        audioController.state,
        combine(
            isLoading,
            errorMessage,
            themeMode,
            viewMode,
            combine(typography, selectedWord) { typo, word -> typo to word }
        ) { loading, err, theme, mode, pair ->
            VisualAndStatusBundle(loading, err, theme, mode, pair.first, pair.second)
        }
    ) { surah, ayahs, bookmarks, playback, bundle ->
        ReaderUiState(
            surahNumber = surah,
            ayahs = ayahs,
            isLoading = bundle.isLoading && ayahs.isEmpty(),
            errorMessage = if (ayahs.isEmpty()) bundle.errorMessage else null,
            bookmarkedAyahNumbers = bookmarks,
            activePlayingAyah = if (playback.surahNumber == surah) playback.activeAyahNumber else null,
            isPlaying = playback.isPlaying,
            currentAyahIteration = playback.currentAyahIteration,
            themeMode = bundle.themeMode,
            viewMode = bundle.viewMode,
            typography = bundle.typography,
            selectedWord = bundle.selectedWord,
            repeatPolicy = playback.repeatPolicy
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReaderUiState())

    private data class VisualAndStatusBundle(
        val isLoading: Boolean,
        val errorMessage: String?,
        val themeMode: ReaderThemeMode,
        val viewMode: ReaderViewMode,
        val typography: ReaderTypographyConfig,
        val selectedWord: WordMeaning?
    )

    fun loadSurah(surahNumber: Int) {
        selectedSurah.value = surahNumber
        fetchAndCacheSurahIfMissing(surahNumber)
    }

    fun retryLoad() {
        fetchAndCacheSurahIfMissing(selectedSurah.value, force = true)
    }

    private fun fetchAndCacheSurahIfMissing(surahNumber: Int, force: Boolean = false) {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            runCatching {
                val response = api.getSurahMultiEdition(surahNumber)
                if (response.data.size >= 3) {
                    val arabicList = response.data[0].ayahs
                    val turkishList = response.data[1].ayahs
                    val audioList = response.data[2].ayahs

                    val entities = arabicList.mapIndexed { idx, ar ->
                        val tr = turkishList.getOrNull(idx)?.text.orEmpty()
                        val audio = audioList.getOrNull(idx)?.audio
                            ?: "https://cdn.islamic.network/quran/audio/128/ar.alafasy/${ar.number}.mp3"
                        AyahEntity(
                            id = ar.number,
                            surahNumber = surahNumber,
                            ayahNumber = ar.numberInSurah,
                            juzNumber = ar.juz,
                            pageNumber = ar.page,
                            textArabic = ar.text,
                            textTajweedHtml = ar.text,
                            translationTurkish = tr,
                            audioUrl = audio,
                            wordsJson = null
                        )
                    }
                    dao.upsertAyahs(entities)
                }
            }.onFailure { throwable ->
                if (force || uiState.value.ayahs.isEmpty()) {
                    errorMessage.value = "Sure yüklenemedi. İnternet bağlantınızı kontrol edin. (${throwable.localizedMessage ?: "Ağ hatası"})"
                }
            }
            isLoading.value = false
        }
    }

    fun playFromAyah(ayahNumber: Int) {
        audioController.playAyah(ayahNumber)
    }

    fun togglePlayPause() {
        audioController.togglePlayPause()
    }

    fun playNextAyah() {
        audioController.playNextAyah()
    }

    fun playPreviousAyah() {
        audioController.playPreviousAyah()
    }

    fun stopPlayback() {
        audioController.stopPlayback()
    }

    fun toggleBookmark(ayah: Ayah) {
        viewModelScope.launch {
            if (ayah.ayahNumber in uiState.value.bookmarkedAyahNumbers) {
                dao.deleteBookmark(ayah.surahNumber, ayah.ayahNumber)
            } else {
                dao.insertBookmark(
                    BookmarkEntity(
                        surahNumber = ayah.surahNumber,
                        ayahNumber = ayah.ayahNumber,
                        note = null,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun saveLastRead(ayah: Ayah) {
        viewModelScope.launch {
            dao.saveReadingProgress(
                ReadingProgressEntity(
                    surahNumber = ayah.surahNumber,
                    ayahNumber = ayah.ayahNumber,
                    pageNumber = ayah.pageNumber,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun setThemeMode(mode: ReaderThemeMode) {
        themeMode.value = mode
    }

    fun setViewMode(mode: ReaderViewMode) {
        viewMode.value = mode
    }

    fun toggleTajweedColors() {
        typography.update { it.copy(showTajweedColors = !it.showTajweedColors) }
    }

    fun updateArabicFontSize(deltaSp: Float) {
        typography.update {
            it.copy(arabicFontSizeSp = (it.arabicFontSizeSp + deltaSp).coerceIn(20f, 44f))
        }
    }

    fun selectWord(word: WordMeaning?) {
        selectedWord.value = word
    }

    fun updateRepeatPolicy(policy: AudioRepeatPolicy) {
        audioController.updateRepeatPolicy(policy)
    }

    private fun parseWordsJson(json: String?): List<WordMeaning> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            List(array.length()) { index ->
                val obj = array.getJSONObject(index)
                WordMeaning(
                    position = obj.optInt("pos", index + 1),
                    arabicWord = obj.optString("ar"),
                    turkishMeaning = obj.optString("tr"),
                    rootWord = obj.optString("root").takeIf { it.isNotBlank() }
                )
            }
        }.getOrDefault(emptyList())
    }
}