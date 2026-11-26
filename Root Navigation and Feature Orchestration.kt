package com.nurquran.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.nurquran.core.designsystem.NurQuranTheme
import com.nurquran.feature.bookmarks.BookmarksScreen
import com.nurquran.feature.home.HomeScreen
import com.nurquran.feature.quran.SurahListScreen
import com.nurquran.feature.reader.ReaderScreen

@Composable
fun NurQuranRoot() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeReaderSurah by remember { mutableStateOf<Int?>(null) }

    NurQuranTheme {
        val openSurah: (Int) -> Unit = { surah -> activeReaderSurah = surah }

        if (activeReaderSurah != null) {
            ReaderScreen(
                surahNumber = activeReaderSurah ?: 1,
                onBackClick = { activeReaderSurah = null }
            )
        } else {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            icon = { Icon(Icons.Default.Home, contentDescription = null) },
                            label = { Text("Ana Sayfa") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
                            label = { Text("Sureler") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            icon = { Icon(Icons.Default.Bookmark, contentDescription = null) },
                            label = { Text("Yer İmleri") }
                        )
                    }
                }
            ) { innerPadding ->
                androidx.compose.foundation.layout.Box(modifier = Modifier.padding(innerPadding)) {
                    when (selectedTab) {
                        0 -> HomeScreen(onOpenSurah = openSurah)
                        1 -> SurahListScreen(onSurahClick = openSurah)
                        2 -> BookmarksScreen(onNavigateToSurah = openSurah)
                    }
                }
            }
        }
    }
}