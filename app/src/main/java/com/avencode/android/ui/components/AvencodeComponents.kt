package com.avencode.android.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.avencode.android.ui.theme.AvencodeMotion
import com.avencode.android.ui.theme.AvencodeRadii
import com.avencode.android.ui.theme.AvencodeSizes
import com.avencode.android.ui.theme.AvencodeSpacing
import com.avencode.android.ui.theme.AvencodeThemeTokens

/**
 * Reusable Material 3 icon button enforcing a strict >= 48dp touch target
 * and mandatory [contentDescription] for accessibility.
 */
@Composable
fun AvencodeIconButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = AvencodeThemeTokens.colors.textPrimary,
    containerColor: Color = Color.Transparent
) {
    Box(
        modifier = modifier
            .sizeIn(
                minWidth = AvencodeSizes.minTouchTarget,
                minHeight = AvencodeSizes.minTouchTarget
            )
            .clip(CircleShape)
            .background(containerColor)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            tint = if (enabled) tint else AvencodeThemeTokens.colors.textMuted,
            modifier = Modifier.size(AvencodeSizes.iconMd)
        )
    }
}

/**
 * Minimal, balanced top app bar matching the 8dp grid and 48dp touch targets.
 */
@Composable
fun AvencodeTopBar(
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    titleContent: @Composable () -> Unit,
    actions: (@Composable RowScope.() -> Unit)? = null
) {
    val colors = AvencodeThemeTokens.colors
    CompositionLocalProvider(LocalContentColor provides colors.textPrimary) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = AvencodeSizes.topBarHeight)
                .padding(horizontal = AvencodeSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.sizeIn(minWidth = AvencodeSizes.minTouchTarget),
                contentAlignment = Alignment.CenterStart
            ) {
                navigationIcon?.invoke()
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = AvencodeSpacing.sm),
                contentAlignment = Alignment.Center
            ) {
                titleContent()
            }
            Row(
                modifier = Modifier.sizeIn(minWidth = AvencodeSizes.minTouchTarget),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                actions?.invoke(this)
            }
        }
    }
}

/**
 * Clean tonal surface card (16dp radius, minimal/zero shadow, explicit LocalContentColor).
 */
@Composable
fun AvencodeSurfaceCard(
    modifier: Modifier = Modifier,
    raised: Boolean = false,
    showOutline: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: androidx.compose.ui.unit.Dp = AvencodeSpacing.lg,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = AvencodeThemeTokens.colors
    val shape = RoundedCornerShape(AvencodeRadii.card)
    val bg = if (raised) colors.surfaceRaised else colors.surface
    CompositionLocalProvider(LocalContentColor provides colors.textPrimary) {
        Column(
            modifier = modifier
                .clip(shape)
                .background(bg)
                .then(
                    if (showOutline) Modifier.border(AvencodeSizes.dividerThickness, colors.outline, shape)
                    else Modifier
                )
                .then(
                    if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
                )
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Pill surface (28dp radius) used by the floating composer and compact selectors.
 */
@Composable
fun AvencodePillSurface(
    modifier: Modifier = Modifier,
    raised: Boolean = false,
    showOutline: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit
) {
    val colors = AvencodeThemeTokens.colors
    val shape = RoundedCornerShape(AvencodeRadii.pill)
    val bg = if (raised) colors.surfaceRaised else colors.surface
    CompositionLocalProvider(LocalContentColor provides colors.textPrimary) {
        Row(
            modifier = modifier
                .clip(shape)
                .background(bg)
                .then(
                    if (showOutline) Modifier.border(AvencodeSizes.dividerThickness, colors.outline, shape)
                    else Modifier
                )
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun AvencodePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    @DrawableRes iconRes: Int? = null
) {
    val colors = AvencodeThemeTokens.colors
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = RoundedCornerShape(AvencodeRadii.pill),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.accent,
            contentColor = colors.onAccent,
            disabledContainerColor = colors.surfaceRaised,
            disabledContentColor = colors.textMuted
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp
        ),
        modifier = modifier
            .heightIn(min = AvencodeSizes.buttonHeight)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(AvencodeSizes.iconSm),
                strokeWidth = 2.dp,
                color = colors.onAccent
            )
            Spacer(modifier = Modifier.width(AvencodeSpacing.sm))
        } else if (iconRes != null) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(AvencodeSizes.iconSm)
            )
            Spacer(modifier = Modifier.width(AvencodeSpacing.sm))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AvencodeSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes iconRes: Int? = null
) {
    val colors = AvencodeThemeTokens.colors
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(AvencodeRadii.pill),
        border = BorderStroke(AvencodeSizes.dividerThickness, colors.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = colors.textPrimary,
            disabledContentColor = colors.textMuted
        ),
        modifier = modifier.heightIn(min = AvencodeSizes.buttonHeight)
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(AvencodeSizes.iconSm)
            )
            Spacer(modifier = Modifier.width(AvencodeSpacing.sm))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvencodeBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = AvencodeThemeTokens.colors
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = colors.background,
        contentColor = colors.textPrimary,
        shape = RoundedCornerShape(
            topStart = AvencodeRadii.sheetTop,
            topEnd = AvencodeRadii.sheetTop
        ),
        tonalElevation = 0.dp
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.textPrimary) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AvencodeSpacing.screenHorizontal)
                    .padding(bottom = AvencodeSpacing.xl)
            ) {
                if (!title.isNullOrBlank()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(bottom = AvencodeSpacing.md)
                    )
                }
                content()
            }
        }
    }
}

@Composable
fun AvencodeSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = AvencodeThemeTokens.colors.textSecondary,
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = AvencodeSpacing.screenHorizontal,
                end = AvencodeSpacing.screenHorizontal,
                top = AvencodeSpacing.lg,
                bottom = AvencodeSpacing.sm
            )
    )
}

@Composable
fun AvencodeListRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    @DrawableRes iconRes: Int? = null,
    iconTint: Color = AvencodeThemeTokens.colors.textPrimary,
    trailing: (@Composable () -> Unit)? = null,
    showDivider: Boolean = false
) {
    val colors = AvencodeThemeTokens.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AvencodeSizes.minTouchTarget)
                .clickable(onClick = onClick)
                .padding(
                    horizontal = AvencodeSpacing.lg,
                    vertical = AvencodeSpacing.md
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AvencodeSpacing.md)
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(AvencodeSizes.iconMd)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(AvencodeSpacing.xs / 2))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            trailing?.invoke()
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = AvencodeSizes.dividerThickness,
                color = colors.outline,
                modifier = Modifier.padding(horizontal = AvencodeSpacing.lg)
            )
        }
    }
}

enum class AvencodeBannerKind { INFO, SUCCESS, WARNING, ERROR }

@Composable
fun AvencodeBanner(
    message: String,
    modifier: Modifier = Modifier,
    kind: AvencodeBannerKind = AvencodeBannerKind.INFO,
    @DrawableRes iconRes: Int? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = AvencodeThemeTokens.colors
    val (bg, fg) = when (kind) {
        AvencodeBannerKind.INFO -> colors.infoContainer to colors.info
        AvencodeBannerKind.SUCCESS -> colors.successContainer to colors.success
        AvencodeBannerKind.WARNING -> colors.warningContainer to colors.warning
        AvencodeBannerKind.ERROR -> colors.errorContainer to colors.error
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(AvencodeRadii.card))
            .background(bg)
            .padding(horizontal = AvencodeSpacing.lg, vertical = AvencodeSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AvencodeSpacing.md)
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(AvencodeSizes.iconSm)
            )
        }
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = fg,
            modifier = Modifier.weight(1f)
        )
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = fg
                )
            }
        }
    }
}

@Composable
fun AvencodeEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = AvencodeThemeTokens.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(AvencodeSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AvencodeSpacing.sm)
    ) {
        if (iconRes != null) {
            Box(
                modifier = Modifier
                    .size(AvencodeSizes.minTouchTarget)
                    .clip(CircleShape)
                    .background(colors.surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(AvencodeSizes.iconLg)
                )
            }
            Spacer(modifier = Modifier.height(AvencodeSpacing.xs))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            Spacer(modifier = Modifier.height(AvencodeSpacing.sm))
            AvencodePrimaryButton(text = actionLabel, onClick = onAction)
        }
    }
}

/**
 * Large greeting text (30sp semibold Figtree) painted with the app's accent gradient.
 */
@Composable
fun AvencodeGreetingText(
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center
) {
    val colors = AvencodeThemeTokens.colors
    Text(
        text = text,
        style = MaterialTheme.typography.displaySmall.copy(
            brush = colors.accentGradientBrush
        ),
        textAlign = textAlign,
        modifier = modifier
    )
}

/**
 * Calm accent-gradient shimmer used ONLY for loading/waiting states.
 * Automatically becomes a static subtle bar when system Remove Animations is enabled.
 */
@Composable
fun AvencodeGradientShimmer(
    modifier: Modifier = Modifier,
    lines: Int = 3
) {
    val colors = AvencodeThemeTokens.colors
    val context = LocalContext.current
    val animationsEnabled = remember(context) { AvencodeMotion.areAnimationsEnabled(context) }

    val shift = if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "avencode_shimmer")
        val anim by transition.animateFloat(
            initialValue = -0.5f,
            targetValue = 1.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = AvencodeMotion.SHIMMER_MS, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "avencode_shimmer_shift"
        )
        anim
    } else {
        0.5f
    }

    val brush = Brush.linearGradient(
        colors = listOf(
            colors.surface,
            colors.accent.copy(alpha = if (colors.isDark) 0.28f else 0.18f),
            colors.accentTeal.copy(alpha = if (colors.isDark) 0.24f else 0.16f),
            colors.surface
        ),
        start = Offset(x = (shift - 0.6f) * 800f, y = 0f),
        end = Offset(x = (shift + 0.6f) * 800f, y = 0f)
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AvencodeSpacing.sm)
    ) {
        repeat(lines) { index ->
            val fraction = when {
                lines == 1 -> 0.7f
                index == lines - 1 -> 0.58f
                else -> 1f
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(14.dp)
                    .clip(RoundedCornerShape(AvencodeRadii.xs))
                    .background(brush)
            )
        }
    }
}
