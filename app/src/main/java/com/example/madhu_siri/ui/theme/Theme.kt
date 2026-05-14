package com.example.madhu_siri.ui.theme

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
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = HoneyYellow,
    secondary = LeafGreen,
    tertiary = SoftBrown,
    background = DarkBrown,
    surface = Color(0xFF221A17),
    surfaceVariant = Soil,
    onPrimary = Cream,
    onSecondary = Cream,
    onTertiary = Cream,
    onBackground = Cream,
    onSurface = Cream
)

private val LightColorScheme = lightColorScheme(
    primary = HoneyYellow,
    secondary = LeafGreen,
    tertiary = SoftBrown,
    background = Cream,
    surface = Color(0xFFFFF7EA),
    surfaceVariant = SoftBrown.copy(alpha = 0.15f),
    onPrimary = DarkBrown,
    onSecondary = Cream,
    onTertiary = Cream,
    onBackground = DarkBrown,
    onSurface = DarkBrown
)

@Composable
fun MadhusiriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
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