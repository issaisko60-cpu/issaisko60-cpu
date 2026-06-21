package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkPrimary,
    secondary = DarkSecondary,
    tertiary = DarkTertiary,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = Color(0xFF00325B),
    onSecondary = Color(0xFF253140),
    onTertiary = Color.White,
    onBackground = Color(0xFFE1E2E8),
    onSurface = Color(0xFFE1E2E8),
    primaryContainer = Color(0xFF00497E),
    onPrimaryContainer = Color(0xFFD1E4FF),
    surfaceVariant = Color(0xFF43474E),
    onSurfaceVariant = Color(0xFFC3C7D2),
    outline = Color(0xFF8B919D),
    outlineVariant = Color(0xFF43474E)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = LightPrimary,
    secondary = LightSecondary,
    tertiary = LightTertiary,
    background = LightBackground, // #F7F9FF
    surface = LightSurface,       // #FFFFFF
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1A1C1E), // #1A1C1E
    onSurface = Color(0xFF1A1C1E),    // #1A1C1E
    primaryContainer = Color(0xFFD1E4FF), // #D1E4FF
    onPrimaryContainer = Color(0xFF001D36), // #001D36
    surfaceVariant = Color(0xFFE1E2E8), // #E1E2E8
    onSurfaceVariant = Color(0xFF43474E),
    outline = Color(0xFF535F70),
    outlineVariant = Color(0xFFDEE2EB) // #DEE2EB
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamicColor to ensure High Density theme's custom colors are always displayed
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
