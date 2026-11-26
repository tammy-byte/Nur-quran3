package com.nurquran.feature.quran

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nurquran.core.database.NurDao
import com.nurquran.core.database.SurahEntity
import com.nurquran.core.model.Surah
import com.nurquran.core.network.QuranApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SurahListViewModel @Inject constructor(
    private val dao: NurDao,
    private val api: QuranApi
) : ViewModel() {
    val surahs: StateFlow<List<Surah>> = dao.observeAllSurahs()
        .map { list ->
            list.map {
                Surah(it.number, it.nameArabic, it.nameTurkish, it.ayahCount, it.revelationType, it.juzStart)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun syncAllSurahsIfNeeded() {
        viewModelScope.launch {
            if (dao.getSurahCount() < 114) {
                runCatching {
                    val response = api.getAllSurahs()
                    val entities = response.data.map { dto ->
                        SurahEntity(
                            number = dto.number,
                            nameArabic = dto.name,
                            nameTurkish = dto.englishName,
                            ayahCount = dto.numberOfAyahs,
                            revelationType = if (dto.revelationType.equals("Meccan", true)) "Mekki" else "Medeni",
                            juzStart = ((dto.number - 1) / 4 + 1).coerceIn(1, 30)
                        )
                    }
                    dao.upsertSurahs(entities)
                }
            }
        }
    }
}

@Composable
fun SurahListScreen(
    onSurahClick: (Int) -> Unit,
    viewModel: SurahListViewModel = hiltViewModel()
) {
    val surahs by viewModel.surahs.collectAsState()
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.syncAllSurahsIfNeeded()
    }

    val filtered = remember(surahs, query) {
        if (query.isBlank()) surahs
        else surahs.filter {
            it.nameTurkish.contains(query, ignoreCase = true) ||
                it.number.toString() == query.trim()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text("Sure adı veya numarası ara...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.number }) { surah ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSurahClick(surah.number) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${surah.number}. ${surah.nameTurkish}", fontWeight = FontWeight.SemiBold)
                            Text(
                                "${surah.revelationType} • ${surah.ayahCount} Ayet",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(surah.nameArabic, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
    }
}