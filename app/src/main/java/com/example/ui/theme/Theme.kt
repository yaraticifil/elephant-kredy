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

private val NaturalColorScheme = lightColorScheme(
  primary = OlivePrimary,
  onPrimary = CreamBackground,
  primaryContainer = OffWhiteSurface,
  onPrimaryContainer = DarkCharcoal,
  secondary = MutedOlive,
  onSecondary = CreamBackground,
  background = CreamBackground,
  onBackground = DarkCharcoal,
  surface = OffWhiteSurface,
  onSurface = DarkCharcoal,
  surfaceVariant = LightSageCheck,
  onSurfaceVariant = MutedOlive,
  outline = SoftGray,
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // We prefer our gorgeous Natural Tones theme as requested by the user, so we disable system dynamic coloring.
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = NaturalColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
