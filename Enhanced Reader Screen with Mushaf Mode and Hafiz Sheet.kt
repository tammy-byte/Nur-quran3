package com.nurquran.feature.reader

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nurquran.core.designsystem.MushafArabicFontFamily
import com.nurquran.core.designsystem.NurQuranTheme
import com.nurquran.core.designsystem.TajweedTextParser
import com.nurquran.core.model.AudioRepeatPolicy
import com.nurquran.core.model.Ayah
import com.nurquran.core.model.ReaderThemeMode
import com.nurquran.core.model.ReaderTypographyConfig
import com.nurquran.core.model.ReaderViewMode
import com.nurquran.core.model.WordMeaning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    surahNumber: Int,
    onBackClick: () -> Unit = {},
    viewModel: ReaderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    var showHafizSheet by remember { mutableStateOf(false) }

    LaunchedEffect(surahNumber) {
        viewModel.loadSurah(surahNumber)
    }

    LaunchedEffect(uiState.activePlayingAyah) {
        val active = uiState.activePlayingAyah ?: return@LaunchedEffect
        val targetIndex = uiState.ayahs.indexOfFirst { it.ayahNumber == active }
        if (targetIndex >= 0 && uiState.viewMode == ReaderViewMode.LIST) {
            listState.animateScrollToItem(targetIndex)
        }
    }

    NurQuranTheme(themeMode = uiState.themeMode) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Sure ${uiState.surahNumber}") },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                        }
                    },
                    actions = {
                        IconButton(onClick = { showHafizSheet = true }) {
                            Icon(Icons.Default.Repeat, contentDescription = "Ezber Modu")
                        }
                        TextButton(onClick = { viewModel.updateArabicFontSize(-2f) }) { Text("A-") }
                        TextButton(onClick = { viewModel.updateArabicFontSize(+2f) }) { Text("A+") }
                    }
                )
            },
            bottomBar = {
                if (uiState.activePlayingAyah != null) {
                    MiniAudioControlBar(
                        surahNumber = uiState.surahNumber,
                        activeAyah = uiState.activePlayingAyah ?: 1,
                        isPlaying = uiState.isPlaying,
                        iteration = uiState.currentAyahIteration,
                        maxIterations = uiState.repeatPolicy.singleAyahRepeatCount,
                        onPrevious = viewModel::playPreviousAyah,
                        onPlayPause = viewModel::togglePlayPause,
                        onNext = viewModel::playNextAyah,
                        onStop = viewModel::stopPlayback
                    )
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Görünüm, Tecvid ve Tema Seçici Şeridi
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = uiState.viewMode == ReaderViewMode.LIST,
                        onClick = { viewModel.setViewMode(ReaderViewMode.LIST) },
                        label = { Text("Liste") }
                    )
                    FilterChip(
                        selected = uiState.viewMode == ReaderViewMode.MUSHAF_PAGE,
                        onClick = { viewModel.setViewMode(ReaderViewMode.MUSHAF_PAGE) },
                        label = { Text("Mushaf") }
                    )
                    FilterChip(
                        selected = uiState.typography.showTajweedColors,
                        onClick = viewModel::toggleTajweedColors,
                        label = { Text("Tecvid") }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ReaderThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = uiState.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            label = {
                                Text(
                                    when (mode) {
                                        ReaderThemeMode.SYSTEM -> "Sistem"
                                        ReaderThemeMode.SEPIA -> "Sepya"
                                        ReaderThemeMode.AMOLED -> "AMOLED"
                                    }
                                )
                            }
                        )
                    }
                }

                when {
                    uiState.isLoading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    uiState.errorMessage != null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(uiState.errorMessage.orEmpty(), textAlign = TextAlign.Center)
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(onClick = viewModel::retryLoad) {
                                    Text("Tekrar Dene")
                                }
                            }
                        }
                    }
                    uiState.viewMode == ReaderViewMode.MUSHAF_PAGE -> {
                        MushafContinuousView(
                            ayahs = uiState.ayahs,
                            activePlayingAyah = uiState.activePlayingAyah,
                            typography = uiState.typography,
                            onAyahTap = { viewModel.playFromAyah(it.ayahNumber) }
                        )
                    }
                    else -> {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itemsIndexed(uiState.ayahs, key = { _, ayah -> ayah.id }) { _, ayah ->
                                AyahCard(
                                    ayah = ayah,
                                    isHighlighted = ayah.ayahNumber == uiState.activePlayingAyah,
                                    isBookmarked = ayah.ayahNumber in uiState.bookmarkedAyahNumbers,
                                    typography = uiState.typography,
                                    onPlayClick = { viewModel.playFromAyah(ayah.ayahNumber) },
                                    onBookmarkClick = { viewModel.toggleBookmark(ayah) },
                                    onWordClick = { viewModel.selectWord(it) },
                                    onCardClick = { viewModel.saveLastRead(ayah) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Kelime Kelime Meal Alt Sayfası
        uiState.selectedWord?.let { word ->
            ModalBottomSheet(onDismissRequest = { viewModel.selectWord(null) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = word.arabicWord,
                        fontFamily = MushafArabicFontFamily,
                        fontSize = 36.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = word.turkishMeaning,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    word.rootWord?.let { root ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Kök Harfler: $root",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        // Hafızlık / Ezber Tekrar Politikası Alt Sayfası
        if (showHafizSheet && uiState.ayahs.isNotEmpty()) {
            MemorizationPolicySheet(
                maxAyah = uiState.ayahs.size,
                currentPolicy = uiState.repeatPolicy,
                onDismiss = { showHafizSheet = false },
                onApply = { policy ->
                    viewModel.updateRepeatPolicy(policy)
                    viewModel.playFromAyah(policy.rangeStartAyah)
                    showHafizSheet = false
                }
            )
        }
    }
}

@Composable
private fun MushafContinuousView(
    ayahs: List<Ayah>,
    activePlayingAyah: Int?,
    typography: ReaderTypographyConfig,
    onAyahTap: (Ayah) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                ayahs.forEach { ayah ->
                    val parsed = TajweedTextParser.parse(
                        plainArabic = "${ayah.textArabic} ﴿${ayah.ayahNumber}﴾",
                        tajweedTaggedText = ayah.textTajweedHtml?.let { "$it ﴿${ayah.ayahNumber}﴾" },
                        enabled = typography.showTajweedColors
                    )
                    Text(
                        text = parsed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAyahTap(ayah) }
                            .padding(vertical = 4.dp),
                        textAlign = TextAlign.End,
                        fontFamily = MushafArabicFontFamily,
                        fontSize = typography.arabicFontSizeSp.sp,
                        lineHeight = (typography.arabicFontSizeSp * typography.arabicLineHeightMultiplier).sp,
                        color = if (ayah.ayahNumber == activePlayingAyah) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AyahCard(
    ayah: Ayah,
    isHighlighted: Boolean,
    isBookmarked: Boolean,
    typography: ReaderTypographyConfig,
    onPlayClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onWordClick: (WordMeaning) -> Unit,
    onCardClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (isHighlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "ayahHighlight"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${ayah.surahNumber}:${ayah.ayahNumber} • Cüz ${ayah.juzNumber} • Sayfa ${ayah.pageNumber}",
                    style = MaterialTheme.typography.labelMedium
                )
                Row {
                    IconButton(onClick = onPlayClick) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Ayeti Dinle")
                    }
                    IconButton(onClick = onBookmarkClick) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Yer İmi"
                        )
                    }
                }
            }

            if (ayah.words.isNotEmpty()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ayah.words.forEach { word ->
                            Text(
                                text = word.arabicWord,
                                fontFamily = MushafArabicFontFamily,
                                fontSize = typography.arabicFontSizeSp.sp,
                                lineHeight = (typography.arabicFontSizeSp * typography.arabicLineHeightMultiplier).sp,
                                modifier = Modifier.clickable { onWordClick(word) }
                            )
                        }
                    }
                }
            } else {
                val annotatedArabic = TajweedTextParser.parse(
                    plainArabic = ayah.textArabic,
                    tajweedTaggedText = ayah.textTajweedHtml,
                    enabled = typography.showTajweedColors
                )
                Text(
                    text = annotatedArabic,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End,
                    fontFamily = MushafArabicFontFamily,
                    fontSize = typography.arabicFontSizeSp.sp,
                    lineHeight = (typography.arabicFontSizeSp * typography.arabicLineHeightMultiplier).sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = ayah.translationTurkish,
                fontSize = typography.translationFontSizeSp.sp,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun MiniAudioControlBar(
    surahNumber: Int,
    activeAyah: Int,
    isPlaying: Boolean,
    iteration: Int,
    maxIterations: Int,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onStop: () -> Unit
) {
    Surface(
        tonalElevation = 6.dp,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Sure $surahNumber : Ayet $activeAyah",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (maxIterations > 1) {
                    Text(
                        text = "Ezber Tekrarı: $iteration / $maxIterations",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPrevious) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Önceki Ayet")
                }
                IconButton(onClick = onPlayPause) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Oynat / Duraklat"
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Sonraki Ayet")
                }
                IconButton(onClick = onStop) {
                    Icon(Icons.Default.Stop, contentDescription = "Durdur")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MemorizationPolicySheet(
    maxAyah: Int,
    currentPolicy: AudioRepeatPolicy,
    onDismiss: () -> Unit,
    onApply: (AudioRepeatPolicy) -> Unit
) {
    var startAyah by remember { mutableIntStateOf(currentPolicy.rangeStartAyah.coerceIn(1, maxAyah)) }
    var endAyah by remember { mutableIntStateOf(currentPolicy.rangeEndAyah.coerceIn(startAyah, maxAyah)) }
    var singleRepeat by remember { mutableIntStateOf(currentPolicy.singleAyahRepeatCount) }
    var rangeRepeat by remember { mutableIntStateOf(currentPolicy.rangeRepeatCount) }
    var pauseMs by remember { mutableLongStateOf(currentPolicy.pauseBetweenAyahsMs) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Hafızlık & Ezber Tekrar Ayarları", style = MaterialTheme.typography.titleLarge)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Başlangıç Ayeti: $startAyah")
                TextButton(onClick = { if (startAyah > 1) startAyah-- }) { Text("-") }
                TextButton(onClick = { if (startAyah < endAyah) startAyah++ }) { Text("+") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Bitiş Ayeti: $endAyah")
                TextButton(onClick = { if (endAyah > startAyah) endAyah-- }) { Text("-") }
                TextButton(onClick = { if (endAyah < maxAyah) endAyah++ }) { Text("+") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Ayet Tekrarı:")
                listOf(1, 2, 3, 5, 10).forEach { count ->
                    FilterChip(
                        selected = singleRepeat == count,
                        onClick = { singleRepeat = count },
                        label = { Text("${count}x") }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Aralık Döngüsü:")
                listOf(1, 2, 3, 5).forEach { count ->
                    FilterChip(
                        selected = rangeRepeat == count,
                        onClick = { rangeRepeat = count },
                        label = { Text("${count}x") }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Bekleme:")
                listOf(0L to "Yok", 2000L to "2 sn", 5000L to "5 sn").forEach { (ms, label) ->
                    FilterChip(
                        selected = pauseMs == ms,
                        onClick = { pauseMs = ms },
                        label = { Text(label) }
                    )
                }
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onApply(
                        AudioRepeatPolicy(
                            rangeStartAyah = startAyah,
                            rangeEndAyah = endAyah,
                            singleAyahRepeatCount = singleRepeat,
                            rangeRepeatCount = rangeRepeat,
                            pauseBetweenAyahsMs = pauseMs
                        )
                    )
                }
            ) {
                Text("Ezber Modunu Başlat")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}