package com.crescenzi.esptoolbox.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

object CrossPromoColors {
    val Card = Color(0xFF0B3B33)
    val CardBorder = Color(0xFF1B5A4E)
    val Mint = Color(0xFF17CE96)
    val MintGlow = Color(0xFF6FF0C4)
    val OnMint = Color(0xFF0E1412)
    val Muted = Color(0xFFA3C4B9)
    val StickerInk = Color(0xFF111111)
    val Sticker = Color(0xFFFFFFFF)
    val Coral = Color(0xFFFF4F79)
    val Sun = Color(0xFFFFAE1F)
    val Sky = Color(0xFF2FB3F0)
}

fun appDarkColorScheme(): ColorScheme =
    darkColorScheme(
        primary = Color(0xFFFFFFFF),
        onPrimary = Color(0xFF000000),
        primaryContainer = Color(0xFF303030),
        onPrimaryContainer = Color(0xFFE3E3E3),
        secondary = Color(0xFFFFFFFF),
        onSecondary = Color(0xFF000000),
        secondaryContainer = Color(0xFF303030),
        onSecondaryContainer = Color(0xFFE3E3E3),
        background = Color(0xFF000000),
        onBackground = Color(0xFFE3E3E3),
        surface = Color(0xFF000000),
        onSurface = Color(0xFFE3E3E3),
        surfaceVariant = Color(0xFF2C2C2E),
        surfaceDim = Color(0xFF000000),
        surfaceBright = Color(0xFF2C2C2E),
        surfaceContainerLowest = Color(0xFF1C1C1E),
        surfaceContainerLow = Color(0xFF1C1C1E),
        surfaceContainer = Color(0xFF1C1C1E),
        surfaceContainerHigh = Color(0xFF1C1C1E),
        surfaceContainerHighest = Color(0xFF1C1C1E),
        onSurfaceVariant = Color(0xFF8D8D93),
        error = Color(0xFFF2B8B5),
        onError = Color(0xFF601410),
        errorContainer = Color(0xFF8C1D18),
        onErrorContainer = Color(0xFFE3E3E3),
        outlineVariant = Color(0xFF474747),
    )
