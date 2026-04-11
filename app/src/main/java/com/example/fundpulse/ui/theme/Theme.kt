package com.example.fundpulse.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val Emerald = Color(0xFF00C896)
val EmeraldDark = Color(0xFF00A07A)
val EmeraldLight = Color(0xFF4DFFC0)
val DeepNavy = Color(0xFF0A0E1A)
val SurfaceNavy = Color(0xFF0F1629)
val CardNavy = Color(0xFF161E35)
val CardNavyLight = Color(0xFF1E2A45)
val Silver = Color(0xFFB8C4D8)
val SilverDark = Color(0xFF7A8BA8)
val PureWhite = Color(0xFFF0F4FF)
val ErrorRed = Color(0xFFFF5370)
val WarningAmber = Color(0xFFFFB84D)
val GainGreen = Color(0xFF00C896)
val LossRed = Color(0xFFFF4D6A)

val LightBackground = Color(0xFFF5F7FF)
val LightSurface = Color(0xFFFFFFFF)
val LightCard = Color(0xFFF0F3FF)
val LightPrimary = Color(0xFF0066FF)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightOnBackground = Color(0xFF0A0E1A)
val LightOnSurface = Color(0xFF1A2340)


private val DarkColorScheme = darkColorScheme(
    primary = Emerald,
    onPrimary = DeepNavy,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = PureWhite,
    secondary = Color(0xFF4D8EFF),
    onSecondary = DeepNavy,
    background = DeepNavy,
    onBackground = PureWhite,
    surface = SurfaceNavy,
    onSurface = PureWhite,
    surfaceVariant = CardNavy,
    onSurfaceVariant = Silver,
    error = ErrorRed,
    onError = PureWhite,
    outline = CardNavyLight
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = Color(0xFFDDE8FF),
    onPrimaryContainer = LightOnBackground,
    secondary = Emerald,
    onSecondary = PureWhite,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightCard,
    onSurfaceVariant = Color(0xFF4A5580),
    error = ErrorRed,
    onError = PureWhite,
    outline = Color(0xFFD0D8F0)
)

val LocalThemeIsDark = compositionLocalOf { false }

@Composable
fun FundPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalThemeIsDark provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}