package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Brand Palette — Deep Obsidian Violet, Luminous Purple, Rose Pink, Pearl White
val ObsidianVoid = Color(0xFF0A0716)
val ObsidianDeep = Color(0xFF110D26)
val ObsidianSurface = Color(0xFF1A1436)
val ObsidianCard = Color(0xFF231B45)
val ObsidianElevated = Color(0xFF2D2357)
val ObsidianBorder = Color(0x33C4B5FD)

val PearlBackground = Color(0xFFFAF8FF)
val PearlSurface = Color(0xFFFFFFFF)
val PearlCard = Color(0xFFF3EEFF)
val PearlElevated = Color(0xFFEAE1FF)
val PearlBorder = Color(0x286D28D9)

val MagicViolet = Color(0xFF8B5CF6)
val MagicVioletLight = Color(0xFFA78BFA)
val MagicVioletDark = Color(0xFF6D28D9)

val MagicPink = Color(0xFFEC4899)
val MagicPinkLight = Color(0xFFF472B6)
val MagicPinkDark = Color(0xFFDB2777)

val MagicFuchsia = Color(0xFFD946EF)
val MagicLavender = Color(0xFFDDD6FE)
val MagicRose = Color(0xFFFCE7F3)
val MagicCyan = Color(0xFF38BDF8)
val MagicGold = Color(0xFFFBBF24)
val MagicMint = Color(0xFF34D399)
val MagicCoral = Color(0xFFFB7185)

val TextDarkPrimary = Color(0xFFF8F5FF)
val TextDarkSecondary = Color(0xFFB7AED6)
val TextDarkTertiary = Color(0xFF7E73A4)

val TextLightPrimary = Color(0xFF1A1233)
val TextLightSecondary = Color(0xFF5A4E7E)
val TextLightTertiary = Color(0xFF8E81B3)

val BrandPrimaryGradient = Brush.linearGradient(
    colors = listOf(MagicViolet, MagicFuchsia, MagicPink)
)

val BrandSoftGradient = Brush.linearGradient(
    colors = listOf(Color(0x338B5CF6), Color(0x33EC4899))
)

val BrandSunsetGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFFF6B9D), Color(0xFFC084FC), Color(0xFF7C3AED))
)

val BrandCyanVioletGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF6366F1), Color(0xFFEC4899))
)

val BrandDarkBgGradient = Brush.verticalGradient(
    colors = listOf(ObsidianVoid, ObsidianDeep, Color(0xFF160E30))
)

val BrandLightBgGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFFFBF9FF), Color(0xFFF5EEFF), Color(0xFFFDF2F8))
)

val GlassDarkFill = Color(0x991E173E)
val GlassLightFill = Color(0xCCFFFFFF)
val GlassDarkStroke = Color(0x40D8B4FE)
val GlassLightStroke = Color(0x308B5CF6)
