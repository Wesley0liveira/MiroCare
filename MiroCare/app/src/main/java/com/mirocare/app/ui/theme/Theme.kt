package com.mirocare.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = PetrolBlue40,
    onPrimary = White,
    primaryContainer = PetrolBlue90,
    onPrimaryContainer = PetrolBlue10,
    secondary = VetGreen40,
    onSecondary = White,
    secondaryContainer = VetGreen90,
    onSecondaryContainer = VetGreen10,
    tertiary = StatusProximo,
    background = Neutral99,
    onBackground = Neutral10,
    surface = White,
    onSurface = Neutral10,
    surfaceVariant = PetrolBlue95,
    onSurfaceVariant = PetrolBlue30,
    error = StatusAtrasado
)

private val DarkColors = darkColorScheme(
    primary = PetrolBlue80,
    onPrimary = PetrolBlue20,
    primaryContainer = PetrolBlue30,
    onPrimaryContainer = PetrolBlue90,
    secondary = VetGreen80,
    onSecondary = VetGreen20,
    secondaryContainer = VetGreen30,
    onSecondaryContainer = VetGreen90,
    tertiary = StatusProximo,
    background = Neutral10,
    onBackground = Neutral90,
    surface = Neutral20,
    onSurface = Neutral90,
    surfaceVariant = PetrolBlue30,
    onSurfaceVariant = PetrolBlue80,
    error = StatusAtrasado
)

@Composable
fun MiroCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // mantemos a identidade visual da marca por padrao
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MiroCareTypography,
        shapes = MiroCareShapes,
        content = content
    )
}
