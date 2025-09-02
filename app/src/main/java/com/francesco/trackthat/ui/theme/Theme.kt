package com.francesco.trackthat.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Schema di colori per la modalità scura
 */
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    secondary = SecondaryDark,
    tertiary = TertiaryDark,
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    primaryContainer = PrimaryContainerDark,
    secondaryContainer = SecondaryContainerDark,
    tertiaryContainer = TertiaryContainerDark,
    error = ErrorDark,
    errorContainer = ErrorContainerDark,
    onPrimary = OnPrimaryDark,
    onSecondary = OnSecondaryDark,
    onTertiary = OnTertiaryDark,
    onBackground = OnBackgroundDark,
    onSurface = OnSurfaceDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    onPrimaryContainer = OnPrimary,
    onSecondaryContainer = OnSecondary,
    onTertiaryContainer = OnTertiary,
    onError = OnErrorDark,
    onErrorContainer = OnErrorContainerDark,
    outline = OutlineDark,
    surfaceContainer = SurfaceContainerDark
)

/**
 * Schema di colori per la modalità chiara
 */
private val LightColorScheme = lightColorScheme(
    primary = Primary,
    secondary = Secondary,
    tertiary = Tertiary,
    background = Background,
    surface = Surface,
    surfaceVariant = SurfaceVariant,
    primaryContainer = PrimaryContainer,
    secondaryContainer = SecondaryContainer,
    tertiaryContainer = TertiaryContainer,
    error = Error,
    errorContainer = ErrorContainer,
    onPrimary = OnPrimary,
    onSecondary = OnSecondary,
    onTertiary = OnTertiary,
    onBackground = OnBackground,
    onSurface = OnSurface,
    onSurfaceVariant = OnSurfaceVariant,
    onPrimaryContainer = OnSurface,
    onSecondaryContainer = OnSurface,
    onTertiaryContainer = OnSurface,
    onError = OnError,
    onErrorContainer = OnErrorContainer,
    outline = Outline,
    surfaceContainer = SurfaceContainer
)

/**
 * Tema principale dell'applicazione TrackThat
 * @param darkTheme Se utilizzare la modalità scura (default: segue il sistema)
 * @param dynamicColor Se utilizzare i colori dinamici (disponibili su Android 12+)
 * @param content Il contenuto da tematizzare
 */
@Composable
fun TrackThatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // I colori dinamici sono disponibili su Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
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