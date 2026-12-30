package com.doxart.auraapp.ui.theme

import androidx.compose.ui.graphics.Color
import com.doxart.aurakit.theme.AuraColors
import com.doxart.aurakit.theme.AuraDarkColors
import com.doxart.aurakit.theme.AuraLightColors

val AuraMonochromeDarkColors: AuraColors = AuraDarkColors.copy(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF09090B),
    primaryContainer = Color(0xFF232327),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFE4E4E7),
    onSecondary = Color(0xFF09090B),
    secondaryContainer = Color(0xFF1F1F23),
    onSecondaryContainer = Color(0xFFFAFAFA),
    accent = Color(0xFFFFFFFF),
    onAccent = Color(0xFF09090B),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF111113),
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF18181B),
    onSurfaceVariant = Color(0xFFA1A1AA),
    surfaceElevated = Color(0xFF202024),
    outline = Color(0xFF3F3F46),
    outlineVariant = Color(0xFF27272A),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFA1A1AA),
    textMuted = Color(0xFF71717A),
    brandAccent = Color(0xFFFFFFFF),
    brandNavy = Color(0xFF141416),
    brandNavyDeep = Color(0xFF09090B),
    isDark = true
)

val AuraMonochromeLightColors: AuraColors = AuraLightColors.copy(
    primary = Color(0xFF09090B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4E4E7),
    onPrimaryContainer = Color(0xFF09090B),
    secondary = Color(0xFF27272A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEAEAEF),
    onSecondaryContainer = Color(0xFF09090B),
    accent = Color(0xFF09090B),
    onAccent = Color(0xFFFFFFFF),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF09090B),
    surface = Color(0xFFF4F4F5),
    onSurface = Color(0xFF09090B),
    surfaceVariant = Color(0xFFECECEF),
    onSurfaceVariant = Color(0xFF52525B),
    surfaceElevated = Color(0xFFFFFFFF),
    outline = Color(0xFFD4D4D8),
    outlineVariant = Color(0xFFE4E4E7),
    textPrimary = Color(0xFF09090B),
    textSecondary = Color(0xFF52525B),
    textMuted = Color(0xFF71717A),
    brandAccent = Color(0xFF09090B),
    brandNavy = Color(0xFFF4F4F5),
    brandNavyDeep = Color(0xFFE4E4E7),
    isDark = false
)
