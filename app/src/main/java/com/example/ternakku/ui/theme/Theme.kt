package com.example.ternakku.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryGreen,
    onPrimary = ForestGreenDark,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = MintContainer,
    secondary = DarkSecondaryAmber,
    onSecondary = OnWarmAmberContainer,
    secondaryContainer = Color(0xFF5D3B19),
    onSecondaryContainer = WarmAmberContainer,
    tertiary = SageTealContainer,
    background = DarkBackground,
    onBackground = Color(0xFFE3E9E2),
    surface = DarkSurface,
    onSurface = Color(0xFFE3E9E2),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFBDC9BC),
    outline = Color(0xFF445144)
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = MintContainer,
    onPrimaryContainer = OnMintContainer,
    secondary = WarmAmber,
    onSecondary = Color.White,
    secondaryContainer = WarmAmberContainer,
    onSecondaryContainer = OnWarmAmberContainer,
    tertiary = SageTeal,
    tertiaryContainer = SageTealContainer,
    background = FarmBackground,
    onBackground = FarmTextPrimary,
    surface = FarmSurface,
    onSurface = FarmTextPrimary,
    surfaceVariant = FarmSurfaceVariant,
    onSurfaceVariant = FarmTextSecondary,
    outline = FarmOutline,
    error = ErrorRed,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

@Composable
fun TernakKUTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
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
