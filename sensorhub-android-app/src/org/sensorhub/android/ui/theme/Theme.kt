package org.sensorhub.android.ui.theme

import android.app.Activity
import android.content.SharedPreferences
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.preference.PreferenceManager

enum class AppThemePreference {
    SYSTEM,
    LIGHT,
    DARK;

    companion object {
        const val PREFERENCE_KEY = "app_theme"

        fun fromPreference(value: String?): AppThemePreference =
            values().firstOrNull { it.name == value } ?: SYSTEM
    }
}

private val OSHDarkColorScheme = darkColorScheme(
    primary = DarkColors.Primary,
    onPrimary = DarkColors.OnPrimary,
    primaryContainer = DarkColors.PrimaryContainer,
    onPrimaryContainer = DarkColors.OnPrimaryContainer,
    secondary = DarkColors.Secondary,
    onSecondary = DarkColors.OnSecondary,
    secondaryContainer = DarkColors.SurfaceVariant,
    onSecondaryContainer = DarkColors.OnSurface,
    error = DarkColors.Error,
    onError = DarkColors.OnError,
    background = DarkColors.Background,
    onBackground = DarkColors.OnBackground,
    surface = DarkColors.Surface,
    onSurface = DarkColors.OnSurface,
    surfaceVariant = DarkColors.SurfaceVariant,
    onSurfaceVariant = DarkColors.Neutral,
    outline = DarkColors.Neutral
)

private val OSHLightColorScheme = lightColorScheme(
    primary = LightColors.Primary,
    onPrimary = LightColors.OnPrimary,
    primaryContainer = LightColors.PrimaryContainer,
    onPrimaryContainer = LightColors.OnPrimaryContainer,
    secondary = LightColors.Secondary,
    onSecondary = LightColors.OnSecondary,
    secondaryContainer = LightColors.SurfaceVariant,
    onSecondaryContainer = LightColors.OnSurface,
    error = LightColors.Error,
    onError = LightColors.OnError,
    background = LightColors.Background,
    onBackground = LightColors.OnBackground,
    surface = LightColors.Surface,
    onSurface = LightColors.OnSurface,
    surfaceVariant = LightColors.SurfaceVariant,
    onSurfaceVariant = LightColors.Neutral,
    outline = LightColors.Neutral
)

@Immutable
data class OshStatusColors(
    val success: Color,
    val onSuccess: Color,
    val warning: Color,
    val onWarning: Color,
    val info: Color,
    val onInfo: Color,
)

private val DarkStatusColors = OshStatusColors(
    success = DarkColors.Success,
    onSuccess = DarkColors.OnSuccess,
    warning = DarkColors.Warning,
    onWarning = DarkColors.OnWarning,
    info = DarkColors.Info,
    onInfo = DarkColors.OnInfo,
)

private val LightStatusColors = OshStatusColors(
    success = LightColors.Success,
    onSuccess = LightColors.OnSuccess,
    warning = LightColors.Warning,
    onWarning = LightColors.OnWarning,
    info = LightColors.Info,
    onInfo = LightColors.OnInfo,
)

val LocalOshStatusColors = staticCompositionLocalOf { DarkStatusColors }

@Composable
fun OSHTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    val prefs = remember(context) { PreferenceManager.getDefaultSharedPreferences(context) }
    var themePreference by remember {
        mutableStateOf(AppThemePreference.fromPreference(prefs.getString(AppThemePreference.PREFERENCE_KEY, null)))
    }
    val useDarkTheme = when (themePreference) {
        AppThemePreference.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        AppThemePreference.LIGHT -> false
        AppThemePreference.DARK -> true
    }
    val colorScheme = if (useDarkTheme) OSHDarkColorScheme else OSHLightColorScheme
    val statusColors = if (useDarkTheme) DarkStatusColors else LightStatusColors

    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == AppThemePreference.PREFERENCE_KEY) {
                themePreference = AppThemePreference.fromPreference(
                    prefs.getString(AppThemePreference.PREFERENCE_KEY, null)
                )
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !useDarkTheme
                isAppearanceLightNavigationBars = !useDarkTheme
            }
        }
    }

    CompositionLocalProvider(LocalOshStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = OSHTypography,
            shapes = OSHShapes,
            content = content,
        )
    }
}
