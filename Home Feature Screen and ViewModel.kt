package com.nurquran.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nurquran.core.database.NurDao
import com.nurquran.core.model.ReadingProgress
import com.nurquran.core.model.Surah
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val progress: ReadingProgress = ReadingProgress(1, 1, 1),
    val featuredSurahs: List<Surah> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    dao: NurDao
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> = combine(
        dao.observeReadingProgress(),
        dao.observeAllSurahs()
    ) { progressEntity, surahs ->
        val progress = progressEntity?.let {
            ReadingProgress(it.surahNumber, it.ayahNumber, it.pageNumber, it.updatedAt)
        } ?: ReadingProgress(1, 1, 1)

        val mappedSurahs = surahs.take(6).map {
            Surah(it.number, it.nameArabic, it.nameTurkish, it.ayahCount, it.revelationType, it.juzStart)
        }
        HomeUiState(progress = progress, featuredSurahs = mappedSurahs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}

@Composable
fun HomeScreen(
    onOpenSurah: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val percentage = state.progress.completionPercentage()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Nur Kur'an",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Okuma, dinleme ve hafızlık yardımcınız",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Kaldığınız Yerden Devam Edin",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Sure ${state.progress.surahNumber} • Ayet ${state.progress.ayahNumber} (Sayfa ${state.progress.pageNumber} / 604)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { percentage / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { onOpenSurah(state.progress.surahNumber) }) {
                        Text("Okumaya Devam Et (%${"%.1f".format(percentage)})")
                    }
                }
            }
        }

        item {
            Text(
                text = "Hızlı Erişim Sureleri",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        items(state.featuredSurahs, key = { it.number }) { surah ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenSurah(surah.number) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${surah.number}. ${surah.nameTurkish} Suresi", fontWeight = FontWeight.SemiBold)
                        Text("${surah.revelationType} • ${surah.ayahCount} Ayet", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(surah.nameArabic, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}