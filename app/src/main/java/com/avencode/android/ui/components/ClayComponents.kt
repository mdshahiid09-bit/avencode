package com.avencode.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.avencode.android.ui.theme.AvencodeColorTokens
import com.avencode.android.ui.theme.AvencodePalettes
import com.avencode.android.ui.theme.AvencodeRadii
import com.avencode.android.ui.theme.AvencodeSizes
import com.avencode.android.ui.theme.VenomColors

/**
 * Compatibility color facade backed strictly by [AvencodePalettes] so legacy
 * callers adopt the clean modern Light (default) & Dark surface system immediately.
 */
object ClayColors {
    private val tokens: AvencodeColorTokens
        get() = if (VenomColors.isDarkMode) AvencodePalettes.Dark else AvencodePalettes.Light

    val BgTop: Color get() = tokens.background
    val BgBottom: Color get() = tokens.background

    val BlobPink: Color get() = Color.Transparent
    val BlobSky: Color get() = Color.Transparent
    val BlobLavender: Color get() = Color.Transparent

    val SurfaceWhite: Color get() = tokens.surface
    val SurfaceSoft: Color get() = tokens.surfaceRaised
    val UserBubbleSky: Color get() = tokens.surface
    val AssistantBubbleWhite: Color get() = tokens.background

    val ChipRunningYellow: Color get() = tokens.warningContainer
    val ChipSuccessGreen: Color get() = tokens.successContainer
    val ChipErrorPink: Color get() = tokens.errorContainer

    val TextDark: Color get() = tokens.textPrimary
    val TextMuted: Color get() = tokens.textSecondary
    val AccentCyan: Color get() = tokens.accentTeal
    val AccentBlue: Color get() = tokens.accent
    val ShadowDark: Color get() = Color.Transparent
    val HighlightLight: Color get() = Color.Transparent
}

/**
 * Flat tonal surface replacing legacy heavy 3D claymorphic shadows.
 * Separates layers using calm surface tones and hairline outlines.
 */
fun Modifier.claySurface(
    color: Color = ClayColors.SurfaceWhite,
    cornerRadius: Dp = AvencodeRadii.card,
    depth: Dp = 0.dp,
    isPressed: Boolean = false
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val tokens = if (VenomColors.isDarkMode) AvencodePalettes.Dark else AvencodePalettes.Light
    val fill = if (isPressed) tokens.surfaceRaised else color
    return this
        .clip(shape)
        .background(fill)
        .border(AvencodeSizes.dividerThickness, tokens.outline.copy(alpha = 0.7f), shape)
}

@Composable
fun ClayPastelBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = if (VenomColors.isDarkMode) AvencodePalettes.Dark else AvencodePalettes.Light
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.background),
        content = content
    )
}
