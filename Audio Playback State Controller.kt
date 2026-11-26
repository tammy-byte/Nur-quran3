package com.nurquran.core.player

import com.nurquran.core.model.AudioRepeatPolicy
import com.nurquran.core.model.Ayah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

data class PlaybackUiState(
    val surahNumber: Int = 1,
    val activeAyahNumber: Int? = null,
    val isPlaying: Boolean = false,
    val currentAyahIteration: Int = 1,
    val currentRangeIteration: Int = 1,
    val repeatPolicy: AudioRepeatPolicy = AudioRepeatPolicy()
)

@Singleton
class QuranAudioController @Inject constructor() {
    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private var playlist: List<Ayah> = emptyList()
    var onPlayAyahRequest: ((Ayah, Long) -> Unit)? = null
    var onPauseToggleRequest: (() -> Unit)? = null
    var onStopRequest: (() -> Unit)? = null

    fun setPlaylist(surahNumber: Int, ayahs: List<Ayah>, policy: AudioRepeatPolicy = _state.value.repeatPolicy) {
        val normalizedPolicy = if (ayahs.isNotEmpty() && policy.rangeEndAyah == 1 && policy.rangeStartAyah == 1) {
            policy.copy(rangeStartAyah = 1, rangeEndAyah = ayahs.size)
        } else {
            policy
        }
        playlist = ayahs
        _state.update {
            it.copy(
                surahNumber = surahNumber,
                repeatPolicy = normalizedPolicy
            )
        }
    }

    fun playAyah(ayahNumber: Int) {
        val target = playlist.find { it.ayahNumber == ayahNumber } ?: return
        _state.update {
            it.copy(
                activeAyahNumber = ayahNumber,
                isPlaying = true,
                currentAyahIteration = 1
            )
        }
        onPlayAyahRequest?.invoke(target, 0L)
    }

    fun togglePlayPause() {
        val current = _state.value
        if (current.activeAyahNumber == null && playlist.isNotEmpty()) {
            playAyah(playlist.first().ayahNumber)
        } else {
            onPauseToggleRequest?.invoke()
        }
    }

    fun playNextAyah() {
        val currentAyah = _state.value.activeAyahNumber ?: return
        if (currentAyah < playlist.size) {
            playAyah(currentAyah + 1)
        }
    }

    fun playPreviousAyah() {
        val currentAyah = _state.value.activeAyahNumber ?: return
        if (currentAyah > 1) {
            playAyah(currentAyah - 1)
        }
    }

    fun stopPlayback() {
        _state.update {
            it.copy(
                isPlaying = false,
                activeAyahNumber = null,
                currentAyahIteration = 1,
                currentRangeIteration = 1
            )
        }
        onStopRequest?.invoke()
    }

    fun updatePlayingStatus(isPlaying: Boolean) {
        _state.update { it.copy(isPlaying = isPlaying) }
    }

    fun updateRepeatPolicy(policy: AudioRepeatPolicy) {
        _state.update {
            it.copy(
                repeatPolicy = policy,
                currentAyahIteration = 1,
                currentRangeIteration = 1
            )
        }
    }

    fun onCurrentAyahCompleted() {
        val current = _state.value
        val activeAyah = current.activeAyahNumber ?: return
        val action = current.repeatPolicy.evaluateNext(
            currentAyah = activeAyah,
            currentAyahIteration = current.currentAyahIteration,
            currentRangeIteration = current.currentRangeIteration
        )

        when (action) {
            is AudioRepeatPolicy.NextAction.RepeatCurrentAyah -> {
                val target = playlist.find { it.ayahNumber == activeAyah } ?: return
                _state.update { it.copy(currentAyahIteration = action.nextAyahIteration) }
                onPlayAyahRequest?.invoke(target, action.pauseMs)
            }
            is AudioRepeatPolicy.NextAction.AdvanceToAyah -> {
                val target = playlist.find { it.ayahNumber == action.ayahNumber } ?: return
                _state.update {
                    it.copy(
                        activeAyahNumber = action.ayahNumber,
                        currentAyahIteration = 1,
                        currentRangeIteration = action.rangeIteration
                    )
                }
                onPlayAyahRequest?.invoke(target, action.pauseMs)
            }
            AudioRepeatPolicy.NextAction.StopPlayback -> {
                stopPlayback()
            }
        }
    }
}