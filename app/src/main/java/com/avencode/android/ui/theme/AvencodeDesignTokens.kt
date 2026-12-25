package com.avencode.android.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avencode.android.R

/**
 * Single source of truth for AVENCODE's modern design system.
 * Zero hardcoded colors, spacing, radii, or font sizes in feature screens.
 */
@Immutable
data class AvencodeColorTokens(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val outline: Color,
    val accent: Color,
    val onAccent: Color,
    val accentTeal: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val codeBackground: Color,
    val codeHeader: Color
) {
    /** Accent gradient reserved ONLY for greeting and loading shimmer. */
    val accentGradientColors: List<Color>
        get() = listOf(accent, accentTeal)

    val accentGradientBrush: Brush
        get() = Brush.linearGradient(colors = accentGradientColors)
}

object AvencodePalettes {
    val Light = AvencodeColorTokens(
        isDark = false,
        background = Color(0xFFFFFFFF),
        surface = Color(0xFFF2F4F8),
        surfaceRaised = Color(0xFFE9ECF3),
        textPrimary = Color(0xFF1B1C20),
        textSecondary = Color(0xFF5A5F6B),
        textMuted = Color(0xFF6B7280),
        outline = Color(0xFFDDE1EA),
        accent = Color(0xFF3D5AFE),
        onAccent = Color(0xFFFFFFFF),
        accentTeal = Color(0xFF00A7A0),
        accentContainer = Color(0xFFE8EDFF),
        onAccentContainer = Color(0xFF192B8F),
        success = Color(0xFF157347),
        successContainer = Color(0xFFE6F4ED),
        warning = Color(0xFF9A5B00),
        warningContainer = Color(0xFFFFF4E0),
        error = Color(0xFFC62828),
        errorContainer = Color(0xFFFDECEC),
        info = Color(0xFF1D4ED8),
        infoContainer = Color(0xFFEAF0FF),
        codeBackground = Color(0xFFF2F4F8),
        codeHeader = Color(0xFFE9ECF3)
    )

    val Dark = AvencodeColorTokens(
        isDark = true,
        background = Color(0xFF0F1013),
        surface = Color(0xFF1C1E23),
        surfaceRaised = Color(0xFF272A31),
        textPrimary = Color(0xFFE6E7EB),
        textSecondary = Color(0xFFA7ACB8),
        textMuted = Color(0xFF8E95A4),
        outline = Color(0xFF343841),
        accent = Color(0xFF9AACFF),
        onAccent = Color(0xFF10183A),
        accentTeal = Color(0xFF2CC5BE),
        accentContainer = Color(0xFF212A48),
        onAccentContainer = Color(0xFFDCE2FF),
        success = Color(0xFF5CD69C),
        successContainer = Color(0xFF142B22),
        warning = Color(0xFFF6C453),
        warningContainer = Color(0xFF302612),
        error = Color(0xFFFF8A8A),
        errorContainer = Color(0xFF331B1E),
        info = Color(0xFF8BB8FF),
        infoContainer = Color(0xFF18253A),
        codeBackground = Color(0xFF16181D),
        codeHeader = Color(0xFF1F2229)
    )
}

/** 8dp spacing grid with 16dp default screen padding. */
object AvencodeSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp
    val screenHorizontal = 16.dp
}

/** Consistent corner radii across the entire app. */
object AvencodeRadii {
    val xs = 8.dp
    val sm = 12.dp
    val card = 16.dp
    val pill = 28.dp
    val sheetTop = 28.dp
}

/** Standard sizes enforcing >= 48dp accessible touch targets. */
object AvencodeSizes {
    val minTouchTarget = 48.dp
    val iconSm = 18.dp
    val iconMd = 22.dp
    val iconLg = 24.dp
    val topBarHeight = 56.dp
    val buttonHeight = 48.dp
    val dividerThickness = 1.dp
}

/** Motion durations kept subtle (150-300ms) and respectful of Remove Animations. */
object AvencodeMotion {
    const val FAST_MS = 150
    const val STANDARD_MS = 220
    const val EMPHASIZED_MS = 300
    const val SHIMMER_MS = 1200

    fun areAnimationsEnabled(context: Context): Boolean {
        return runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        }.getOrDefault(true)
    }
}

val AvencodeShapes = Shapes(
    extraSmall = RoundedCornerShape(AvencodeRadii.xs),
    small = RoundedCornerShape(AvencodeRadii.sm),
    medium = RoundedCornerShape(AvencodeRadii.card),
    large = RoundedCornerShape(AvencodeRadii.pill),
    extraLarge = RoundedCornerShape(
        topStart = AvencodeRadii.sheetTop,
        topEnd = AvencodeRadii.sheetTop
    )
)

@OptIn(ExperimentalTextApi::class)
val FigtreeFontFamily = FontFamily(
    Font(
        resId = R.font.figtree_variable,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.figtree_variable,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.figtree_variable,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.figtree_variable,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    )
)

@OptIn(ExperimentalTextApi::class)
val JetBrainsMonoFontFamily = FontFamily(
    Font(
        resId = R.font.jetbrains_mono_variable,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.jetbrains_mono_variable,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.jetbrains_mono_variable,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    )
)

val AvencodeTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

/** Explicit monospace style for code blocks and terminal output. */
val AvencodeCodeTextStyle = TextStyle(
    fontFamily = JetBrainsMonoFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    lineHeight = 20.sp
)
