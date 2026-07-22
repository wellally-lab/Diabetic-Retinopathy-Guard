package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = LakeBlueLight,
    secondary = CharcoalGreySecondary,
    tertiary = MutedTerracotta,
    background = CharcoalGrey,
    surface = Color(0xFF3A3D42),
    onPrimary = CharcoalGrey,
    onSecondary = CreamWhite,
    onTertiary = CreamWhite,
    onBackground = CreamWhite,
    onSurface = CreamWhite,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = LakeBlue,
    secondary = LakeBlueDark,
    tertiary = MutedTerracotta,
    background = CreamWhite,
    surface = CardBackground,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = CharcoalGrey,
    onSurface = CharcoalGrey,
    outline = OutlineColor,
    error = MutedTerracotta,
    onError = Color.White
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // For senior diabetic retinopathy patients, we enforce our custom high-contrast eye-care palette by default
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

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
