package com.rzlabs.pricehub.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.rzlabs.pricehub.model.AccentPreset
import com.rzlabs.pricehub.model.AppThemeMode

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

@Composable
fun PriceHubTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    useDynamicColor: Boolean = true,
    accentPreset: AccentPreset = AccentPreset.BLUE,
    content: @Composable () -> Unit
) {
  val darkTheme = when (themeMode) {
    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    AppThemeMode.LIGHT -> false
    AppThemeMode.DARK -> true
  }

  val context = LocalContext.current
  val colorScheme = if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
  } else {
    staticMaterialColorScheme(accentPreset, darkTheme)
  }

  val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

  CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
    MaterialTheme(
        colorScheme = colorScheme,
        typography = PriceHubTypography,
        content = content
    )
  }
}
