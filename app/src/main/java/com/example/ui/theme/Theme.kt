package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val PhotoMagicDarkScheme = darkColorScheme(
    primary = MagicVioletLight,
    onPrimary = ObsidianVoid,
    primaryContainer = MagicVioletDark,
    onPrimaryContainer = MagicLavender,
    secondary = MagicPink,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4C1D44),
    onSecondaryContainer = MagicRose,
    tertiary = MagicFuchsia,
    onTertiary = Color.White,
    background = ObsidianVoid,
    onBackground = TextDarkPrimary,
    surface = ObsidianDeep,
    onSurface = TextDarkPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextDarkSecondary,
    outline = ObsidianBorder,
    outlineVariant = Color(0x22FFFFFF),
    error = MagicCoral,
    onError = ObsidianVoid
)

private val PhotoMagicLightScheme = lightColorScheme(
    primary = MagicVioletDark,
    onPrimary = Color.White,
    primaryContainer = MagicLavender,
    onPrimaryContainer = ObsidianDeep,
    secondary = MagicPinkDark,
    onSecondary = Color.White,
    secondaryContainer = MagicRose,
    onSecondaryContainer = Color(0xFF5A1034),
    tertiary = MagicFuchsia,
    onTertiary = Color.White,
    background = PearlBackground,
    onBackground = TextLightPrimary,
    surface = PearlSurface,
    onSurface = TextLightPrimary,
    surfaceVariant = PearlCard,
    onSurfaceVariant = TextLightSecondary,
    outline = PearlBorder,
    outlineVariant = Color(0x186D28D9),
    error = Color(0xFFDC2626),
    onError = Color.White
)

val PhotoMagicShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun PhotoMagicTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PhotoMagicDarkScheme else PhotoMagicLightScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PhotoMagicTypography,
        shapes = PhotoMagicShapes,
        content = content
    )
}
