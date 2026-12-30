package com.doxart.aurakit.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Unified AuraKit Frost Glass Palette Tokens.
 * Base theme synchronized with AuraKit Web (`@doxart/aurakit-web` tokens.css).
 */
object AuraBrandColors {
    // Web Base Light Surfaces
    val BgPrimary = Color(0xFFFFFFFF)          // --aura-bg-primary
    val BgSecondary = Color(0xFFF6F5F4)        // --aura-bg-secondary
    val BgSubtle = Color(0xFFF5F4F3)           // --aura-bg-subtle
    val BorderSubtle = Color(0xFFECEAE7)       // --aura-border-subtle

    // Web Obsidian & Ink Surfaces
    val Obsidian = Color(0xFF0D0E14)           // --aura-bg-obsidian
    val Ink = Color(0xFF0D0D10)                // --aura-bg-ink / --aura-text-primary
    val HeroBg = Color(0xFFC6BCBA)             // --aura-hero-bg
    val HeroTopTint = Color(0xFFCCC4C2)        // --aura-hero-top-tint

    // Web Frost Glass Translucent Surfaces
    val GlassSurfaceLight = Color(0x70FFFFFF)
    val GlassSurfaceDark = Color(0xAD151929)

    // Signature Accents (synchronized with AuraKit Web)
    val AccentPrimary = Color(0xFF9292FF)      // --aura-accent-primary
    val AccentDeep = Color(0xFF6F6CF6)         // --aura-accent-deep
    val AccentIndigo = Color(0xFF6360F1)       // --aura-accent-indigo
    val AccentCyan = Color(0xFF7DD3FC)         // --aura-accent-cyan
    val EditorialViolet = Color(0xFF9B5DE5)
    val EditorialPink = Color(0xFFF15BB5)

    // Backwards-compatible brand aliases aligned to Web base palette
    val Accent = AccentPrimary
    val Lime = Color(0xFF34D399)
    val Violet = AccentDeep
    val Cyan = AccentCyan
    val Orange = Color(0xFFF59E0B)
    val SunsetOrange = Color(0xFFD97706)

    // Dark Canvas & Containers aligned to Web Obsidian & Brand Navy
    val CanvasDark = Obsidian                  // #0D0E14
    val CanvasBlack = Ink                      // #0D0D10
    val Navy = Color(0xFF151929)               // Dark Frost card surface
    val NavyDeep = Color(0xFF0B1020)           // Deep AuraKit brand indigo-navy
    val NavySurface = Color(0xFF232942)        // Dark elevated glass surface

    // Dialog & Feedback Surfaces
    val DatePickerSurface = Color(0xFF1C2136)
    val LoadingDialogSurface = Color(0xFF161A2B)
    val AnswerDialogSurface = Color(0xFF151929)
    val SnackbarBg = AccentIndigo
    val SnackbarText = Color(0xFFFFFFFF)

    // Card Accents
    val WalletCardPink = EditorialPink
    val WalletCardAmber = Color(0xFFF59E0B)
    val WalletCardSlate = Color(0xFF232942)

    // Text & Muted (synchronized with AuraKit Web)
    val TextMain = Color(0xFFFFFFFF)           // --aura-text-inverse
    val TextSecondaryLight = Color(0xFF52525B) // --aura-text-secondary
    val TextMuted = Color(0xFF71717A)          // --aura-text-muted
    val TextDark = Ink                         // --aura-text-primary (#0D0D10)
}

/**
 * Gradient brushes synchronized with AuraKit Web (`tokens.css` & `glass.css`).
 */
object AuraGradients {
    val Editorial = Brush.linearGradient(
        colors = listOf(Color(0xFF5B4CF5), Color(0xFF9B5DE5), Color(0xFFF15BB5))
    )
    val PrimaryButton = Brush.linearGradient(
        colors = listOf(AuraBrandColors.AccentPrimary, AuraBrandColors.AccentDeep)
    )
    val Implementation = Brush.linearGradient(
        colors = listOf(AuraBrandColors.AccentIndigo, AuraBrandColors.AccentDeep, AuraBrandColors.AccentCyan)
    )
    val Components = Brush.linearGradient(
        colors = listOf(AuraBrandColors.AccentPrimary, AuraBrandColors.EditorialViolet, AuraBrandColors.AccentCyan)
    )
    val Future = Brush.linearGradient(
        colors = listOf(AuraBrandColors.NavyDeep, AuraBrandColors.AccentIndigo, AuraBrandColors.EditorialPink)
    )
    val Title = Brush.linearGradient(
        colors = listOf(Color(0xFFFFFFFF), Color(0xFFD6D6FF))
    )
    val NavyCard = Brush.linearGradient(
        colors = listOf(AuraBrandColors.Navy, AuraBrandColors.NavyDeep)
    )
    val Shield = Brush.linearGradient(
        colors = listOf(Color(0x40FFFFFF), Color(0x00FFFFFF))
    )
}

@Immutable
data class AuraColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val accent: Color,
    val onAccent: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val surfaceElevated: Color,
    val outline: Color,
    val outlineVariant: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val info: Color,
    val onInfo: Color,
    val infoContainer: Color,
    val isDark: Boolean,
    val brandAccent: Color = AuraBrandColors.AccentPrimary,
    val brandLime: Color = AuraBrandColors.Lime,
    val brandViolet: Color = AuraBrandColors.AccentDeep,
    val brandCyan: Color = AuraBrandColors.AccentCyan,
    val brandOrange: Color = AuraBrandColors.Orange,
    val brandNavy: Color = AuraBrandColors.Navy,
    val brandNavyDeep: Color = AuraBrandColors.NavyDeep
)

val AuraDarkColors = AuraColors(
    primary = AuraBrandColors.AccentPrimary,          // #9292FF (--aura-accent-primary)
    onPrimary = AuraBrandColors.Obsidian,             // #0D0E14
    primaryContainer = Color(0xFF1F1F4D),
    onPrimaryContainer = Color(0xFFE5E5FF),
    secondary = AuraBrandColors.AccentCyan,           // #7DD3FC (--aura-accent-cyan)
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF102A43),
    onSecondaryContainer = Color(0xFFE0F2FE),
    accent = AuraBrandColors.AccentDeep,              // #6F6CF6 (--aura-accent-deep)
    onAccent = Color(0xFFFFFFFF),
    background = AuraBrandColors.Obsidian,            // #0D0E14 (--aura-bg-obsidian)
    onBackground = AuraBrandColors.TextMain,          // #FFFFFF (--aura-text-inverse)
    surface = AuraBrandColors.Navy,                   // #151929
    onSurface = AuraBrandColors.TextMain,             // #FFFFFF
    surfaceVariant = AuraBrandColors.DatePickerSurface, // #1C2136
    onSurfaceVariant = Color(0xFFD4D4D8),
    surfaceElevated = AuraBrandColors.WalletCardSlate, // #232942
    outline = Color(0xFF2E3654),
    outlineVariant = Color(0xFF222840),
    textPrimary = AuraBrandColors.TextMain,           // #FFFFFF
    textSecondary = Color(0xFFA1A1AA),
    textMuted = AuraBrandColors.TextMuted,            // #71717A
    success = Color(0xFF10B981),
    onSuccess = Color(0xFF022C22),
    successContainer = Color(0xFF064E3B),
    warning = Color(0xFFF59E0B),
    onWarning = Color(0xFF451A03),
    warningContainer = Color(0xFF78350F),
    error = Color(0xFFEF4444),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    info = AuraBrandColors.AccentCyan,                // #7DD3FC
    onInfo = Color(0xFF082F49),
    infoContainer = Color(0xFF0C4A6E),
    isDark = true,
    brandAccent = AuraBrandColors.AccentPrimary,
    brandLime = AuraBrandColors.Lime,
    brandViolet = AuraBrandColors.AccentDeep,
    brandCyan = AuraBrandColors.AccentCyan,
    brandOrange = AuraBrandColors.Orange,
    brandNavy = AuraBrandColors.Navy,
    brandNavyDeep = AuraBrandColors.NavyDeep
)

val AuraLightColors = AuraColors(
    primary = AuraBrandColors.AccentIndigo,           // #6360F1 (--aura-accent-indigo)
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEEF0FF),
    onPrimaryContainer = Color(0xFF2E2A9E),
    secondary = AuraBrandColors.AccentDeep,           // #6F6CF6 (--aura-accent-deep)
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF2F1FF),
    onSecondaryContainer = Color(0xFF312E81),
    accent = AuraBrandColors.AccentPrimary,           // #9292FF (--aura-accent-primary)
    onAccent = AuraBrandColors.Obsidian,              // #0D0E14
    background = AuraBrandColors.BgSecondary,         // #F6F5F4 (--aura-bg-secondary)
    onBackground = AuraBrandColors.Ink,               // #0D0D10 (--aura-text-primary)
    surface = AuraBrandColors.BgPrimary,              // #FFFFFF (--aura-bg-primary)
    onSurface = AuraBrandColors.Ink,                  // #0D0D10
    surfaceVariant = AuraBrandColors.BorderSubtle,    // #ECEAE7 (--aura-border-subtle)
    onSurfaceVariant = AuraBrandColors.TextSecondaryLight, // #52525B (--aura-text-secondary)
    surfaceElevated = AuraBrandColors.BgPrimary,      // #FFFFFF
    outline = Color(0xFFDFDDD8),
    outlineVariant = AuraBrandColors.BorderSubtle,    // #ECEAE7
    textPrimary = AuraBrandColors.Ink,                // #0D0D10
    textSecondary = AuraBrandColors.TextSecondaryLight, // #52525B
    textMuted = AuraBrandColors.TextMuted,            // #71717A
    success = Color(0xFF059669),
    onSuccess = Color(0xFFFFFFFF),
    successContainer = Color(0xFFECFDF5),
    warning = Color(0xFFD97706),
    onWarning = Color(0xFFFFFFFF),
    warningContainer = Color(0xFFFFFBEB),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEF2F2),
    info = Color(0xFF0284C7),
    onInfo = Color(0xFFFFFFFF),
    infoContainer = Color(0xFFF0F9FF),
    isDark = false,
    brandAccent = AuraBrandColors.AccentPrimary,
    brandLime = AuraBrandColors.Lime,
    brandViolet = AuraBrandColors.AccentDeep,
    brandCyan = AuraBrandColors.AccentCyan,
    brandOrange = AuraBrandColors.Orange,
    brandNavy = AuraBrandColors.Navy,
    brandNavyDeep = AuraBrandColors.NavyDeep
)
