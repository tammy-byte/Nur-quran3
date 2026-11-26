package com.nurquran.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.nurquran.core.model.ReaderThemeMode

val SepiaColorScheme = lightColorScheme(
    primary = Color(0xFF6B4F2A),
    onPrimary = Color(0xFFFFFBF2),
    background = Color(0xFFF6EFE0),
    onBackground = Color(0xFF2C2216),
    surface = Color(0xFFEDE2CC),
    onSurface = Color(0xFF2C2216),
    surfaceVariant = Color(0xFFE3D4B7),
    primaryContainer = Color(0xFFDCC7A1),
    onPrimaryContainer = Color(0xFF241809)
)

val AmoledDarkColorScheme = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF003915),
    background = Color(0xFF000000),
    onBackground = Color(0xFFE6E6E6),
    surface = Color(0xFF0A0A0A),
    onSurface = Color(0xFFE6E6E6),
    surfaceVariant = Color(0xFF161616),
    primaryContainer = Color(0xFF1B3A24),
    onPrimaryContainer = Color(0xFFC8E6C9)
)

private val DefaultLightScheme = lightColorScheme(
    primary = Color(0xFF1B5E20),
    onPrimary = Color(0xFFFFFFFF),
    background = Color(0xFFF8FAF8),
    onBackground = Color(0xFF1A1C1A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1C1A),
    primaryContainer = Color(0xFFD7F0D9),
    onPrimaryContainer = Color(0xFF07210B)
)

private val DefaultDarkScheme = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF003915),
    background = Color(0xFF121412),
    onBackground = Color(0xFFE2E3E0),
    surface = Color(0xFF1C1F1C),
    onSurface = Color(0xFFE2E3E0),
    primaryContainer = Color(0xFF1E4623),
    onPrimaryContainer = Color(0xFFC8E6C9)
)

val MushafArabicFontFamily: FontFamily = FontFamily.Serif

@Composable
fun NurQuranTheme(
    themeMode: ReaderThemeMode = ReaderThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val colors = when (themeMode) {
        ReaderThemeMode.SEPIA -> SepiaColorScheme
        ReaderThemeMode.AMOLED -> AmoledDarkColorScheme
        ReaderThemeMode.SYSTEM -> if (isSystemInDarkTheme()) DefaultDarkScheme else DefaultLightScheme
    }

    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}