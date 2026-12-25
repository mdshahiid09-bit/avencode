package com.avencode.android.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.avencode.android.data.model.UiDesignTheme
import com.avencode.android.data.model.VenomUiThemeSpec

val LocalAvencodeColors = staticCompositionLocalOf { AvencodePalettes.Light }
val LocalVenomDarkMode = staticCompositionLocalOf { false }
val LocalVenomUiThemeSpec = staticCompositionLocalOf<VenomUiThemeSpec> { UiDesignTheme.DEFAULT.spec }

object AvencodeThemeTokens {
    val colors: AvencodeColorTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalAvencodeColors.current
}

/**
 * Legacy-compatible facade mapped directly onto [AvencodePalettes] so existing
 * screens immediately adopt the calm, modern Light (default) & Dark tokens
 * while Phases 2-6 migrate every screen to [AvencodeThemeTokens.colors].
 */
object VenomColors {
    var isDarkMode by mutableStateOf(false)
        internal set

    var activeDesignTheme by mutableStateOf(UiDesignTheme.DEFAULT)
        internal set

    private val tokens: AvencodeColorTokens
        get() = if (isDarkMode) AvencodePalettes.Dark else AvencodePalettes.Light

    val DeepSpace: Color get() = tokens.background
    val MidnightSurface: Color get() = tokens.surface
    val GlassFill: Color get() = tokens.surface
    val GlassFillStrong: Color get() = tokens.surfaceRaised
    val GlassBorder: Color get() = tokens.outline
    val GlassBorderSubtle: Color get() = tokens.outline

    val CyanAccent: Color get() = tokens.accentTeal
    val VioletAccent: Color get() = tokens.accent
    val EmeraldAccent: Color get() = tokens.success
    val AmberAccent: Color get() = tokens.warning
    val CrimsonAccent: Color get() = tokens.error

    val TextPrimary: Color get() = tokens.textPrimary
    val TextSecondary: Color get() = tokens.textSecondary
    val TextMuted: Color get() = tokens.textMuted

    fun onAccent(bg: Color = VioletAccent): Color =
        ThemeContrastAudit.bestOnColor(bg)
}

object VenomDimens {
    val ScreenHorizontalPadding = AvencodeSpacing.screenHorizontal
    val CardCornerRadius = AvencodeRadii.card
    val PillCornerRadius = AvencodeRadii.pill
    val SmallButtonSize = AvencodeSizes.minTouchTarget
    val CenterActionButtonSize = 56.dp
}

private val AvencodeLightColorScheme = lightColorScheme(
    primary = AvencodePalettes.Light.accent,
    onPrimary = AvencodePalettes.Light.onAccent,
    primaryContainer = AvencodePalettes.Light.accentContainer,
    onPrimaryContainer = AvencodePalettes.Light.onAccentContainer,
    secondary = AvencodePalettes.Light.accentTeal,
    onSecondary = Color.White,
    secondaryContainer = AvencodePalettes.Light.surfaceRaised,
    onSecondaryContainer = AvencodePalettes.Light.textPrimary,
    tertiary = AvencodePalettes.Light.success,
    background = AvencodePalettes.Light.background,
    onBackground = AvencodePalettes.Light.textPrimary,
    surface = AvencodePalettes.Light.surface,
    onSurface = AvencodePalettes.Light.textPrimary,
    surfaceVariant = AvencodePalettes.Light.surfaceRaised,
    onSurfaceVariant = AvencodePalettes.Light.textSecondary,
    outline = AvencodePalettes.Light.outline,
    outlineVariant = AvencodePalettes.Light.outline,
    error = AvencodePalettes.Light.error,
    onError = Color.White,
    errorContainer = AvencodePalettes.Light.errorContainer,
    onErrorContainer = AvencodePalettes.Light.error
)

private val AvencodeDarkColorScheme = darkColorScheme(
    primary = AvencodePalettes.Dark.accent,
    onPrimary = AvencodePalettes.Dark.onAccent,
    primaryContainer = AvencodePalettes.Dark.accentContainer,
    onPrimaryContainer = AvencodePalettes.Dark.onAccentContainer,
    secondary = AvencodePalettes.Dark.accentTeal,
    onSecondary = Color(0xFF0A1F1E),
    secondaryContainer = AvencodePalettes.Dark.surfaceRaised,
    onSecondaryContainer = AvencodePalettes.Dark.textPrimary,
    tertiary = AvencodePalettes.Dark.success,
    background = AvencodePalettes.Dark.background,
    onBackground = AvencodePalettes.Dark.textPrimary,
    surface = AvencodePalettes.Dark.surface,
    onSurface = AvencodePalettes.Dark.textPrimary,
    surfaceVariant = AvencodePalettes.Dark.surfaceRaised,
    onSurfaceVariant = AvencodePalettes.Dark.textSecondary,
    outline = AvencodePalettes.Dark.outline,
    outlineVariant = AvencodePalettes.Dark.outline,
    error = AvencodePalettes.Dark.error,
    onError = Color(0xFF2B0B0D),
    errorContainer = AvencodePalettes.Dark.errorContainer,
    onErrorContainer = AvencodePalettes.Dark.error
)

@Composable
fun AvencodeTheme(
    darkMode: Boolean = false,
    designTheme: UiDesignTheme = UiDesignTheme.DEFAULT,
    content: @Composable () -> Unit
) = VenomAiTheme(darkMode = darkMode, designTheme = designTheme, content = content)

@Composable
fun VenomAiTheme(
    darkMode: Boolean = false,
    designTheme: UiDesignTheme = UiDesignTheme.DEFAULT,
    content: @Composable () -> Unit
) {
    VenomColors.activeDesignTheme = UiDesignTheme.DEFAULT
    VenomColors.isDarkMode = darkMode

    val tokens = if (darkMode) AvencodePalettes.Dark else AvencodePalettes.Light
    val colorScheme = if (darkMode) AvencodeDarkColorScheme else AvencodeLightColorScheme

    CompositionLocalProvider(
        LocalAvencodeColors provides tokens,
        LocalVenomDarkMode provides darkMode,
        LocalVenomUiThemeSpec provides designTheme.spec,
        LocalContentColor provides colorScheme.onBackground
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AvencodeTypography,
            shapes = AvencodeShapes,
            content = content
        )
    }
}
