package br.com.amigosecreto.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Paleta natalina + Tailwind Emerald
val HunterGreen = Color(0xFF386641)
val MossGreen = Color(0xFF6A994E)
val SageLeaf = Color(0xFFA7C957)
val WarmCream = Color(0xFFF2E8CF)
val BerryRed = Color(0xFFDA2C38)
val BerryRedDark = Color(0xFFE13A46)

val EmeraldNight = Color(0xFF043F2E)      // Emerald 950/900
val EmeraldDeep = Color(0xFF065F46)       // Emerald 800
val EmeraldSelectedDark = Color(0xFF047857) // Emerald 700
val EmeraldAccent = Color(0xFF059669)     // Emerald 600
val EmeraldBright = Color(0xFF34D399)     // Emerald 400
val EmeraldLight = Color(0xFF6EE7B7)      // Emerald 300
val EmeraldTint = Color(0xFFECFDF5)       // Emerald 50
val EmeraldTintBorder = Color(0xFFCBEFE0) // Emerald 100
val EmeraldUnchecked = Color(0xFF7EB6A1)

private val PureWhite = Color(0xFFFFFFFF)
private val SoftSurface = Color(0xFFF4F7F5)
private val SoftSageChip = Color(0xFFECFDF5)
private val DeepInk = Color(0xFF132219)
private val MutedInk = Color(0xFF566B5E)
private val SoftOutline = Color(0xFFDCE6E0)

// Dark 1 — Floresta Esmeralda (#0C1713) com títulos "NoPeek" em Branco Puro (#FFFFFF)
private val DarkForestBg = Color(0xFF0C1713)
private val DarkForestSurface = Color(0xFF12231C)
private val DarkForestSurfaceVariant = Color(0xFF162D24)
private val DarkForestText = Color(0xFFF1F8F5)
private val DarkForestMuted = Color(0xFF8EB3A2)
private val DarkForestOutline = Color(0xFF213E32)

@Immutable
data class NoPeekExtendedColors(
    val isDark: Boolean,
    val brandOnSurface: Color,
    val contactCardBg: Color,
    val contactCardBorder: Color,
    val contactAvatarBg: Color,
    val contactAvatarFg: Color,
    val contactSelectedBg: Color,
    val contactSelectedBorder: Color,
    val contactCheckBg: Color,
    val contactCheckFg: Color,
    val contactUncheckedBorder: Color,
    val promptBg: Color,
    val promptDashBorder: Color,
    val tabSelectedBg: Color
)

private val LightExtendedColors = NoPeekExtendedColors(
    isDark = false,
    brandOnSurface = PureWhite,
    contactCardBg = EmeraldTint,
    contactCardBorder = EmeraldTintBorder,
    contactAvatarBg = PureWhite,
    contactAvatarFg = EmeraldDeep,
    contactSelectedBg = EmeraldDeep,
    contactSelectedBorder = EmeraldDeep,
    contactCheckBg = EmeraldLight,
    contactCheckFg = EmeraldNight,
    contactUncheckedBorder = EmeraldUnchecked,
    promptBg = EmeraldTint,
    promptDashBorder = EmeraldAccent,
    tabSelectedBg = PureWhite
)

private val DarkExtendedColors = NoPeekExtendedColors(
    isDark = true,
    brandOnSurface = PureWhite,
    contactCardBg = Color(0xFF13251E),
    contactCardBorder = Color(0xFF203C31),
    contactAvatarBg = Color(0xFF1C372C),
    contactAvatarFg = EmeraldLight,
    contactSelectedBg = EmeraldSelectedDark,
    contactSelectedBorder = EmeraldBright,
    contactCheckBg = EmeraldLight,
    contactCheckFg = EmeraldNight,
    contactUncheckedBorder = Color(0xFF3E6B59),
    promptBg = Color(0xFF142B22),
    promptDashBorder = EmeraldLight,
    tabSelectedBg = Color(0xFF1B3329)
)

val LocalNoPeekColors = staticCompositionLocalOf { LightExtendedColors }

private val LightNoPeekColorScheme = lightColorScheme(
    primary = BerryRed,
    onPrimary = PureWhite,
    primaryContainer = EmeraldTint,
    onPrimaryContainer = EmeraldDeep,
    secondary = EmeraldDeep,
    onSecondary = PureWhite,
    secondaryContainer = SoftSageChip,
    onSecondaryContainer = DeepInk,
    tertiary = EmeraldAccent,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = DeepInk,
    surface = SoftSurface,
    onSurface = DeepInk,
    surfaceVariant = SoftSageChip,
    onSurfaceVariant = MutedInk,
    outline = SoftOutline,
    outlineVariant = Color(0xFFE4ECE7),
    error = BerryRed,
    onError = PureWhite
)

private val DarkNoPeekColorScheme = darkColorScheme(
    primary = BerryRedDark,
    onPrimary = PureWhite,
    primaryContainer = DarkForestSurfaceVariant,
    onPrimaryContainer = EmeraldLight,
    secondary = EmeraldLight,
    onSecondary = EmeraldNight,
    secondaryContainer = DarkForestSurfaceVariant,
    onSecondaryContainer = DarkForestText,
    tertiary = EmeraldBright,
    onTertiary = EmeraldNight,
    background = DarkForestBg,
    onBackground = DarkForestText,
    surface = DarkForestSurface,
    onSurface = DarkForestText,
    surfaceVariant = DarkForestSurfaceVariant,
    onSurfaceVariant = DarkForestMuted,
    outline = DarkForestOutline,
    outlineVariant = Color(0xFF1B3329),
    error = Color(0xFFFF6B74),
    onError = PureWhite
)

@Composable
fun AmigoSecretoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkNoPeekColorScheme else LightNoPeekColorScheme
    val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalNoPeekColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NoPeekTypography,
            content = content
        )
    }
}
