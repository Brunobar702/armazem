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

private val DarkColorScheme =
  darkColorScheme(
    primary = GeoDarkPrimaryLocal,
    primaryContainer = GeoDarkPrimaryContainerLocal,
    secondary = GeoDarkPrimaryLocal,
    background = GeoDarkBackgroundLocal,
    surface = GeoDarkSurfaceLocal,
    onBackground = GeoDarkOnBackgroundLocal,
    onSurface = GeoDarkOnBackgroundLocal
  )

private val LightColorScheme =
  lightColorScheme(
    primary = GeoPrimaryLocal,
    primaryContainer = GeoPrimaryContainerLocal,
    onPrimaryContainer = GeoOnPrimaryContainerLocal,
    secondary = GeoSecondaryLocal,
    outline = GeoOutlineLocal,
    background = GeoBackgroundLocal,
    surface = GeoSurfaceLocal,
    onBackground = GeoOnBackgroundLocal,
    onSurface = GeoOnBackgroundLocal
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Use custom theme by default to maintain water merchant branding style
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
