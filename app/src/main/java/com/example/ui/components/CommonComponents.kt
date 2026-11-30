package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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

fun categoryIconVector(iconId: CategoryIconId): ImageVector = when (iconId) {
    CategoryIconId.UTENSILS -> Icons.Rounded.Restaurant
    CategoryIconId.CAR -> Icons.Rounded.DirectionsCar
    CategoryIconId.SHOPPING -> Icons.Rounded.ShoppingBag
    CategoryIconId.RECEIPT -> Icons.Rounded.ReceiptLong
    CategoryIconId.WALLET -> Icons.Rounded.AccountBalanceWallet
    CategoryIconId.BRIEFCASE -> Icons.Rounded.Work
    CategoryIconId.LAYERS -> Icons.Rounded.Layers
    CategoryIconId.COFFEE -> Icons.Rounded.LocalCafe
    CategoryIconId.HEART -> Icons.Rounded.Favorite
    CategoryIconId.HOME -> Icons.Rounded.Home
    CategoryIconId.GRAD -> Icons.Rounded.School
    CategoryIconId.GAMEPAD -> Icons.Rounded.SportsEsports
    CategoryIconId.PLANE -> Icons.Rounded.Flight
    CategoryIconId.GIFT -> Icons.Rounded.CardGiftcard
    CategoryIconId.TRENDING -> Icons.Rounded.TrendingUp
    CategoryIconId.SPARKLES -> Icons.Rounded.AutoAwesome
    CategoryIconId.DUMBBELL -> Icons.Rounded.FitnessCenter
    CategoryIconId.MUSIC -> Icons.Rounded.MusicNote
    CategoryIconId.PAW -> Icons.Rounded.Pets
    CategoryIconId.PIGGY -> Icons.Rounded.Savings
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    val shape = RoundedCornerShape(24.dp)
    Surface(
        shape = shape,
        color = colors.glassSurface,
        border = BorderStroke(1.dp, colors.glassBorder),
        modifier = modifier.then(
            if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
        )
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
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        colors.heroTint,
                        colors.glassSurface
                    )
                )
            )
            .border(1.dp, colors.heroBorder, shape)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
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
            .background(accent.copy(alpha = 0.16f)),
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
        IconButton(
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
            Surface(
                onClick = { expanded = true },
                shape = RoundedCornerShape(14.dp),
                color = colors.glassSurface,
                border = BorderStroke(1.dp, colors.glassBorder),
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

        IconButton(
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
    modifier: Modifier = Modifier
) {
    val colors = MoneyTrackThemeTokens.colors
    val isIncome = tx.transactionType == TransactionType.INCOME
    val amountColor = if (isIncome) colors.income else colors.expense
    val signedAmount = if (isIncome) tx.amount else -tx.amount

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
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
fun MoneyTrackTopBar(
    displayName: String,
    personalAvatar: String?,
    isSynced: Boolean,
    isCompact: Boolean,
    t: UITranslations,
    onOpenCustomize: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenPrivacy: () -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors

    Surface(
        color = colors.glassSurface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, colors.divider),
        modifier = Modifier.fillMaxWidth()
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
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color(0xFF0A111B))
                        .border(1.dp, colors.accent.copy(alpha = 0.35f), RoundedCornerShape(9.dp)),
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
                    text = "MoneyTrack",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onOpenCustomize,
                    shape = RoundedCornerShape(13.dp),
                    color = colors.glassInset,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(40.dp)
                        .testTag("topbar_customize_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = if (isCompact) 10.dp else 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = t.topBar.themes,
                            tint = colors.accentText,
                            modifier = Modifier.size(18.dp)
                        )
                        if (!isCompact) {
                            Text(
                                text = t.topBar.themes,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                Surface(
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
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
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
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onOpenPrivacy,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(colors.glassInset)
                        .border(1.dp, colors.glassBorder, RoundedCornerShape(13.dp))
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
