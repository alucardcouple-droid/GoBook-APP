package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.roundToLong
import com.example.data.CATEGORY_COLOR_PALETTE
import com.example.data.resolveCategoryMeta
import com.example.model.CategoryColorId
import com.example.model.CategoryIconId
import com.example.model.CurrencyId
import com.example.model.CustomCategory
import com.example.model.LanguageId
import com.example.model.Transaction
import com.example.model.TransactionType
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoneyTrackThemeTokens
import com.example.util.UITranslations
import com.example.util.decodeAvatarBitmap
import com.example.util.findAvatarPreset
import com.example.util.formatDisplayDate
import com.example.util.formatMoney
import com.example.util.formatMonthLabel
import com.example.util.shiftMonthKey
import com.example.util.translateCategory

/**
 * Tactile spring press scale applied smoothly across interactive buttons and glass surfaces.
 */
fun Modifier.fluidPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.945f,
    pressedAlpha: Float = 0.90f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.56f,
            stiffness = 520f
        ),
        label = "fluidPressScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isPressed) pressedAlpha else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "fluidPressAlpha"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
        this.alpha = alpha
    }
}

@Composable
fun FluidButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = MoneyTrackThemeTokens.colors.accent,
        contentColor = MoneyTrackThemeTokens.colors.onAccent
    ),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = colors,
        interactionSource = interactionSource,
        contentPadding = contentPadding,
        modifier = modifier.fluidPressScale(interactionSource, pressedScale = 0.95f),
        content = content
    )
}

@Composable
fun FluidOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    border: BorderStroke? = BorderStroke(1.dp, MoneyTrackThemeTokens.colors.glassBorder),
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(
        containerColor = MoneyTrackThemeTokens.colors.glassInset.copy(alpha = 0.55f),
        contentColor = MoneyTrackThemeTokens.colors.textPrimary
    ),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        border = border,
        colors = colors,
        interactionSource = interactionSource,
        contentPadding = contentPadding,
        modifier = modifier.fluidPressScale(interactionSource, pressedScale = 0.95f),
        content = content
    )
}

@Composable
fun FluidIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    IconButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier.fluidPressScale(interactionSource, pressedScale = 0.90f),
        content = content
    )
}

@Composable
fun FluidSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    color: Color = MoneyTrackThemeTokens.colors.glassInset,
    border: BorderStroke? = BorderStroke(1.dp, MoneyTrackThemeTokens.colors.glassBorder),
    pressedScale: Float = 0.95f,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        color = color,
        border = border,
        interactionSource = interactionSource,
        modifier = modifier.fluidPressScale(interactionSource, pressedScale = pressedScale),
        content = content
    )
}

/**
 * Cached ambient multi-glow backdrop behind frosted glass cards so shaders never reallocate per frame.
 */
@Composable
fun GlassAmbientBackground(modifier: Modifier = Modifier) {
    val colors = MoneyTrackThemeTokens.colors
    Box(
        modifier = modifier
            .background(colors.background)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val topLeftCenter = Offset(w * 0.14f, h * 0.08f)
                val midRightCenter = Offset(w * 0.88f, h * 0.34f)
                val bottomCenter = Offset(w * 0.30f, h * 0.86f)

                val topLeftBrush = Brush.radialGradient(
                    colors = listOf(colors.ambientPrimary, Color.Transparent),
                    center = topLeftCenter,
                    radius = (w * 0.82f).coerceAtLeast(1f)
                )
                val midRightBrush = Brush.radialGradient(
                    colors = listOf(colors.ambientSecondary, Color.Transparent),
                    center = midRightCenter,
                    radius = (w * 0.76f).coerceAtLeast(1f)
                )
                val bottomBrush = Brush.radialGradient(
                    colors = listOf(
                        colors.ambientPrimary.copy(alpha = colors.ambientPrimary.alpha * 0.68f),
                        Color.Transparent
                    ),
                    center = bottomCenter,
                    radius = (w * 0.78f).coerceAtLeast(1f)
                )

                onDrawBehind {
                    drawCircle(brush = topLeftBrush, radius = w * 0.82f, center = topLeftCenter)
                    drawCircle(brush = midRightBrush, radius = w * 0.76f, center = midRightCenter)
                    drawCircle(brush = bottomBrush, radius = w * 0.78f, center = bottomCenter)
                }
            }
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    val shape = remember { RoundedCornerShape(24.dp) }
    val specularBorder = remember(colors) {
        Brush.linearGradient(
            colors = listOf(
                colors.glassHighlightBorder,
                colors.glassBorder,
                colors.glassBorder.copy(alpha = colors.glassBorder.alpha * 0.38f)
            )
        )
    }
    val glassFill = remember(colors) {
        Brush.linearGradient(
            colors = listOf(
                colors.glassSurface,
                colors.glassInset.copy(alpha = if (colors.isDark) 0.58f else 0.62f)
            )
        )
    }

    val interactionSource = remember { MutableInteractionSource() }
    val clickModifier = if (onClick != null) {
        Modifier
            .fluidPressScale(interactionSource, pressedScale = 0.972f)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(glassFill)
            .drawWithCache {
                val topSheen = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (colors.isDark) 0.06f else 0.32f),
                        Color.Transparent
                    ),
                    endY = size.height * 0.28f
                )
                onDrawBehind {
                    drawRect(brush = topSheen)
                }
            }
            .border(1.dp, specularBorder, shape)
            .then(clickModifier)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun GlassHeroCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    val shape = remember { RoundedCornerShape(28.dp) }
    val specularHeroBorder = remember(colors) {
        Brush.linearGradient(
            colors = listOf(
                colors.glassHighlightBorder,
                colors.heroBorder,
                colors.glassBorder.copy(alpha = colors.glassBorder.alpha * 0.55f)
            )
        )
    }
    val heroFill = remember(colors) {
        Brush.linearGradient(
            colors = listOf(
                colors.heroTint,
                colors.glassSurfaceElevated.copy(alpha = if (colors.isDark) 0.86f else 0.88f)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(heroFill)
            .drawWithCache {
                val cornerGlow = Brush.radialGradient(
                    colors = listOf(
                        colors.accent.copy(alpha = if (colors.isDark) 0.16f else 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.10f),
                    radius = (size.width * 0.72f).coerceAtLeast(1f)
                )
                val rimSheen = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (colors.isDark) 0.08f else 0.40f),
                        Color.Transparent
                    ),
                    endY = size.height * 0.24f
                )
                onDrawBehind {
                    drawRect(brush = cornerGlow)
                    drawRect(brush = rimSheen)
                }
            }
            .border(1.15.dp, specularHeroBorder, shape)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun AnimatedMoneyText(
    targetAmount: Long,
    currencyId: CurrencyId,
    style: TextStyle,
    color: Color,
    showSign: Boolean = false,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val animatedFloat by animateFloatAsState(
        targetValue = targetAmount.toFloat(),
        animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
        label = "animatedMoneyValue"
    )
    val displayAmount = if (kotlin.math.abs(animatedFloat - targetAmount.toFloat()) < 1f) {
        targetAmount
    } else {
        animatedFloat.roundToLong()
    }
    Text(
        text = formatMoney(displayAmount, currencyId, showSign = showSign, compact = compact),
        style = style,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun CategoryIconBadge(
    category: String? = null,
    iconOverride: CategoryIconId? = null,
    colorOverride: CategoryColorId? = null,
    customCategories: List<CustomCategory> = emptyList(),
    size: Dp = 42.dp
) {
    val meta = if (category != null) resolveCategoryMeta(category, customCategories) else null
    val iconId = iconOverride ?: meta?.icon ?: CategoryIconId.LAYERS
    val accent = when {
        colorOverride != null -> CATEGORY_COLOR_PALETTE[colorOverride]?.accentHex ?: Color(0xFF10B981)
        meta != null -> meta.accentColor
        else -> Color(0xFF94A3B8)
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.34f))
            .background(accent.copy(alpha = 0.16f))
            .border(0.8.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(size * 0.34f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = categoryIconVector(iconId),
            contentDescription = category ?: iconId.value,
            tint = accent,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

@Composable
fun AvatarBadge(
    value: String?,
    fallbackType: String = "personal",
    label: String = "User",
    size: Dp = 36.dp,
    isCircle: Boolean = true
) {
    val defaultPresetId = if (fallbackType == "family") "preset:f-home" else "preset:p-emerald"
    val resolvedValue = value ?: defaultPresetId
    val bitmap = remember(resolvedValue) { decodeAvatarBitmap(resolvedValue) }
    val preset = remember(resolvedValue) {
        findAvatarPreset(resolvedValue) ?: findAvatarPreset(defaultPresetId)!!
    }
    val shape = if (isCircle) CircleShape else RoundedCornerShape(size * 0.32f)

    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(preset.startColor, preset.endColor))
            ),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = categoryIconVector(preset.icon),
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}

@Composable
fun MonthSelector(
    activeMonth: String,
    availableMonths: List<String>,
    languageId: LanguageId,
    onSelectMonth: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MoneyTrackThemeTokens.colors
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        FluidIconButton(
            onClick = { onSelectMonth(shiftMonthKey(activeMonth, -1)) },
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.glassSurface)
                .border(1.dp, colors.glassBorder, RoundedCornerShape(12.dp))
                .testTag("month_prev_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.ChevronLeft,
                contentDescription = "Previous month",
                tint = colors.textSecondary
            )
        }

        Box {
            FluidSurface(
                onClick = { expanded = true },
                shape = RoundedCornerShape(14.dp),
                color = colors.glassSurface,
                border = BorderStroke(1.dp, colors.glassHighlightBorder.copy(alpha = 0.55f)),
                modifier = Modifier
                    .height(40.dp)
                    .testTag("month_picker_pill")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = formatMonthLabel(activeMonth, short = false, lang = languageId),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                availableMonths.forEach { monthKey ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = formatMonthLabel(monthKey, short = false, lang = languageId),
                                fontWeight = if (monthKey == activeMonth) FontWeight.Bold else FontWeight.Normal,
                                color = if (monthKey == activeMonth) colors.accentText else colors.textPrimary
                            )
                        },
                        onClick = {
                            onSelectMonth(monthKey)
                            expanded = false
                        }
                    )
                }
            }
        }

        FluidIconButton(
            onClick = { onSelectMonth(shiftMonthKey(activeMonth, +1)) },
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.glassSurface)
                .border(1.dp, colors.glassBorder, RoundedCornerShape(12.dp))
                .testTag("month_next_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Next month",
                tint = colors.textSecondary
            )
        }
    }
}

@Composable
fun TransactionRow(
    tx: Transaction,
    customCategories: List<CustomCategory>,
    currencyId: CurrencyId,
    languageId: LanguageId,
    onClick: () -> Unit,
    onPreviewImage: ((String, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = MoneyTrackThemeTokens.colors
    val isIncome = tx.transactionType == TransactionType.INCOME
    val amountColor = if (isIncome) colors.income else colors.expense
    val signedAmount = if (isIncome) tx.amount else -tx.amount
    val attachmentBitmap = remember(tx.imageData) {
        tx.imageData?.let { decodeAvatarBitmap(it) }
    }
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .fluidPressScale(interactionSource, pressedScale = 0.975f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CategoryIconBadge(
            category = tx.category,
            customCategories = customCategories,
            size = 42.dp
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tx.description,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${translateCategory(tx.category, languageId)} • ${formatDisplayDate(tx.date, languageId)}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (attachmentBitmap != null && tx.imageData != null) {
            val thumbInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .fluidPressScale(thumbInteraction, pressedScale = 0.90f)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, colors.accentTintBorder, RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = thumbInteraction,
                        indication = androidx.compose.material3.ripple()
                    ) {
                        onPreviewImage?.invoke(tx.imageData, tx.description) ?: onClick()
                    }
                    .testTag("tx_row_attachment_thumb")
            ) {
                Image(
                    bitmap = attachmentBitmap.asImageBitmap(),
                    contentDescription = "Receipt photo for ${tx.description}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Text(
            text = formatMoney(signedAmount, currencyId, showSign = true),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = amountColor,
            maxLines = 1
        )
    }
}

@Composable
fun ImagePreviewDialog(
    imageData: String,
    title: String,
    onDismiss: () -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    val bitmap = remember(imageData) { decodeAvatarBitmap(imageData) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.86f))
                .clickable(onClick = onDismiss)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = colors.glassSurfaceElevated,
                border = BorderStroke(1.dp, colors.glassHighlightBorder),
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .clickable(enabled = false) {}
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title.ifBlank { "Attachment" },
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        FluidIconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close preview",
                                tint = colors.textMuted
                            )
                        }
                    }

                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(380.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.Black.copy(alpha = 0.28f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MoneyTrackTopBar(
    displayName: String,
    personalAvatar: String?,
    isSynced: Boolean,
    t: UITranslations,
    onOpenCustomize: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenPrivacy: () -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.glassSurfaceElevated.copy(alpha = 0.88f),
                        colors.glassSurface.copy(alpha = 0.78f)
                    )
                )
            )
            .border(0.8.dp, colors.divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(60.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0A111B))
                        .border(1.dp, colors.accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(19.dp)) {
                        val w = size.width
                        val h = size.height
                        drawRoundRect(
                            color = Color(0xFF2A3640),
                            topLeft = Offset(w * 0.12f, h * 0.56f),
                            size = Size(w * 0.19f, h * 0.34f),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                        drawRoundRect(
                            color = colors.accent.copy(alpha = 0.7f),
                            topLeft = Offset(w * 0.405f, h * 0.40f),
                            size = Size(w * 0.19f, h * 0.50f),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                        drawRoundRect(
                            color = colors.accent,
                            topLeft = Offset(w * 0.69f, h * 0.22f),
                            size = Size(w * 0.19f, h * 0.68f),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                        val p = Path().apply {
                            moveTo(w * 0.14f, h * 0.38f)
                            lineTo(w * 0.44f, h * 0.25f)
                            lineTo(w * 0.79f, h * 0.10f)
                        }
                        drawPath(
                            path = p,
                            color = colors.accentText,
                            style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
                Text(
                    text = "GoBook",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Clean gear icon button (no text label) so the GoBook header always stays spacious
                FluidIconButton(
                    onClick = onOpenCustomize,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(colors.glassInset)
                        .border(1.dp, colors.glassHighlightBorder.copy(alpha = 0.45f), RoundedCornerShape(13.dp))
                        .testTag("topbar_customize_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = t.customize.title,
                        tint = colors.accentText,
                        modifier = Modifier.size(20.dp)
                    )
                }

                FluidSurface(
                    onClick = onOpenAccount,
                    shape = RoundedCornerShape(13.dp),
                    color = colors.accentTintBg,
                    border = BorderStroke(1.dp, colors.accentTintBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(40.dp)
                        .testTag("topbar_account_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AvatarBadge(
                            value = personalAvatar,
                            fallbackType = "personal",
                            label = displayName,
                            size = 24.dp
                        )
                        val firstName = displayName.substringBefore(' ').ifEmpty { t.topBar.profileSync }
                        Text(
                            text = if (isSynced) firstName else t.topBar.syncing,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.accentText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 88.dp)
                        )
                    }
                }

                FluidIconButton(
                    onClick = onOpenPrivacy,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(colors.glassInset)
                        .border(1.dp, colors.glassHighlightBorder.copy(alpha = 0.45f), RoundedCornerShape(13.dp))
                        .testTag("topbar_privacy_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = t.modals.privacyTitle,
                        tint = colors.textMuted,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun OfflineBanner(text: String) {
    val colors = MoneyTrackThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.warningBg,
        border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = colors.warning,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = colors.warning
            )
        }
    }
}
