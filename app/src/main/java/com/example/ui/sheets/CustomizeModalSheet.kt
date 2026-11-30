package com.example.ui.sheets

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CATEGORY_COLOR_PALETTE
import com.example.data.CUSTOM_ICON_OPTIONS
import com.example.data.IconGroup
import com.example.model.AppPreferences
import com.example.model.CategoryColorId
import com.example.model.CategoryIconId
import com.example.model.ColorMode
import com.example.model.CurrencyId
import com.example.model.CustomCategory
import com.example.model.CustomizeTab
import com.example.model.FontSizeId
import com.example.model.FontWeightId
import com.example.model.LanguageId
import com.example.model.ThemeId
import com.example.model.TransactionType
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.FluidButton
import com.example.ui.components.FluidIconButton
import com.example.ui.components.FluidSurface
import com.example.ui.components.categoryIconVector
import com.example.ui.theme.FONT_SIZE_OPTIONS
import com.example.ui.theme.FONT_WEIGHT_OPTIONS
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoneyTrackThemeTokens
import com.example.ui.theme.THEME_PRESETS
import com.example.util.CURRENCY_OPTIONS
import com.example.util.LANGUAGE_OPTIONS
import com.example.util.UITranslations
import com.example.util.convertCurrencyAmount
import com.example.util.formatMoney
import com.example.util.getCurrencyConfig
import com.example.util.parseDecimalMoneyInput
import com.example.util.validateCustomCategoryInput

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomizeModalSheet(
    initialTab: CustomizeTab,
    preferences: AppPreferences,
    customCategories: List<CustomCategory>,
    t: UITranslations,
    onDismiss: () -> Unit,
    onSetTheme: (ThemeId) -> Unit,
    onSetColorMode: (ColorMode) -> Unit,
    onSetFontSize: (FontSizeId) -> Unit,
    onSetFontWeight: (FontWeightId) -> Unit,
    onResetAppearance: () -> Unit,
    onSetCurrency: (CurrencyId) -> Unit,
    onSetLanguage: (LanguageId) -> Unit,
    onAddCustomCategory: (String, TransactionType, CategoryIconId, CategoryColorId, () -> Unit) -> Unit,
    onDeleteCustomCategory: (String) -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }

    // Converter state
    var convRawAmount by remember(preferences.currencyId) {
        mutableStateOf(if (preferences.currencyId == CurrencyId.IDR) "100000" else "100")
    }
    var convFrom by remember(preferences.currencyId) { mutableStateOf(preferences.currencyId) }
    var convTo by remember(preferences.currencyId) {
        mutableStateOf(if (preferences.currencyId == CurrencyId.USD) CurrencyId.IDR else CurrencyId.USD)
    }
    var fromMenuOpen by remember { mutableStateOf(false) }
    var toMenuOpen by remember { mutableStateOf(false) }

    // Custom category state
    var catName by remember { mutableStateOf("") }
    var catType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var catIcon by remember { mutableStateOf(CategoryIconId.COFFEE) }
    var catColor by remember { mutableStateOf(CategoryColorId.EMERALD) }
    var catError by remember { mutableStateOf<String?>(null) }
    var iconQuery by remember { mutableStateOf("") }
    var selectedIconGroup by remember { mutableStateOf(IconGroup.ALL) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.glassSurfaceElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.accentTintBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = colors.accentText)
                    }
                    Column {
                        Text(t.customize.title, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        Text(t.customize.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                    }
                }
                FluidIconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textMuted)
                }
            }

            // 4 Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.glassInset)
                    .border(1.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    CustomizeTab.THEMES to t.customize.tabThemes,
                    CustomizeTab.FONTS to t.customize.tabFonts,
                    CustomizeTab.REGION to t.customize.tabRegion,
                    CustomizeTab.TAGS to t.customize.tabTags
                ).forEach { (tab, label) ->
                    val active = activeTab == tab
                    val tabBg by animateColorAsState(
                        targetValue = if (active) colors.accent else colors.glassInset,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "customizeTabBg"
                    )
                    FluidSurface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(11.dp),
                        color = tabBg,
                        border = null,
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (active) colors.onAccent else colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            when (activeTab) {
                CustomizeTab.THEMES -> {
                    Text(t.customize.appearanceMode, style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            ColorMode.DARK to Pair(t.customize.darkMode, Icons.Rounded.DarkMode),
                            ColorMode.LIGHT to Pair(t.customize.lightMode, Icons.Rounded.LightMode)
                        ).forEach { (mode, info) ->
                            val active = preferences.colorMode == mode
                            FluidSurface(
                                onClick = { onSetColorMode(mode) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) colors.accentTintBg else colors.glassInset,
                                border = BorderStroke(1.dp, if (active) colors.accentTintBorder else colors.glassBorder),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = info.second,
                                        contentDescription = null,
                                        tint = if (active) colors.accentText else colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = info.first,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) colors.accentText else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(t.customize.themeColors, style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                        TextButton(onClick = onResetAppearance) {
                            Text(t.customize.reset, color = colors.accentText)
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        THEME_PRESETS.forEach { preset ->
                            val active = preferences.themeId == preset.id
                            FluidSurface(
                                onClick = { onSetTheme(preset.id) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (active) colors.accentTintBg else colors.glassInset,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (active) preset.accentDark else colors.glassBorder
                                ),
                                modifier = Modifier.fillMaxWidth(0.48f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(preset.accentDark),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (active) {
                                            Icon(
                                                Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = preset.onAccentDark,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = preset.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (preferences.colorMode == ColorMode.LIGHT) preset.lightTagline else preset.tagline,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Live Preview Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.heroTint,
                        border = BorderStroke(1.dp, colors.heroBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(t.customize.livePreview, style = MaterialTheme.typography.labelSmall, color = colors.accentText)
                            Text(
                                text = formatMoney(12_450_000L, preferences.currencyId),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colors.textPrimary
                            )
                        }
                    }
                }

                CustomizeTab.FONTS -> {
                    Text(t.customize.fontSize, style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FONT_SIZE_OPTIONS.forEach { opt ->
                            val active = preferences.fontSize == opt.id
                            FluidSurface(
                                onClick = { onSetFontSize(opt.id) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) colors.accentTintBg else colors.glassInset,
                                border = BorderStroke(1.dp, if (active) colors.accentTintBorder else colors.glassBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(opt.label, style = MaterialTheme.typography.labelMedium, color = colors.textPrimary, maxLines = 1)
                                    Text(opt.scaleLabel, style = MaterialTheme.typography.labelSmall, color = colors.accentText)
                                }
                            }
                        }
                    }

                    Text(t.customize.fontThickness, style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FONT_WEIGHT_OPTIONS.forEach { opt ->
                            val active = preferences.fontWeight == opt.id
                            FluidSurface(
                                onClick = { onSetFontWeight(opt.id) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) colors.accentTintBg else colors.glassInset,
                                border = BorderStroke(1.dp, if (active) colors.accentTintBorder else colors.glassBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(opt.label, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                        Text(opt.description, style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                                    }
                                    if (active) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.accentText)
                                    }
                                }
                            }
                        }
                    }
                }

                CustomizeTab.REGION -> {
                    Text(t.customize.languageTitle, style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LANGUAGE_OPTIONS.forEach { langOpt ->
                            val active = preferences.languageId == langOpt.id
                            FluidSurface(
                                onClick = { onSetLanguage(langOpt.id) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (active) colors.accentTintBg else colors.glassInset,
                                border = BorderStroke(1.dp, if (active) colors.accentTintBorder else colors.glassBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = langOpt.code,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = colors.accentText
                                    )
                                    Text(
                                        text = langOpt.nativeName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }

                    Text(t.customize.currencyTitle, style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CURRENCY_OPTIONS.forEach { currOpt ->
                            val active = preferences.currencyId == currOpt.id
                            FluidSurface(
                                onClick = { onSetCurrency(currOpt.id) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (active) colors.accentTintBg else colors.glassInset,
                                border = BorderStroke(1.dp, if (active) colors.accentTintBorder else colors.glassBorder)
                            ) {
                                Text(
                                    text = "${currOpt.symbol} ${currOpt.code}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = if (active) colors.accentText else colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }

                    // Interactive Quick Currency Converter
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.glassInset,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val numericInput = parseDecimalMoneyInput(convRawAmount, convFrom)
                        val convertedResult = convertCurrencyAmount(numericInput, convFrom, convTo)
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(t.customize.converterTitle, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)

                            OutlinedTextField(
                                value = convRawAmount,
                                onValueChange = { convRawAmount = it.take(18) },
                                label = { Text(t.customize.converterAmount) },
                                prefix = { Text("${getCurrencyConfig(convFrom).symbol} ") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    FluidSurface(
                                        onClick = { fromMenuOpen = true },
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.glassSurface,
                                        border = BorderStroke(1.dp, colors.glassBorder),
                                        modifier = Modifier.fillMaxWidth().height(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("${t.customize.converterFrom}: ${convFrom.value}", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                                        }
                                    }
                                    DropdownMenu(expanded = fromMenuOpen, onDismissRequest = { fromMenuOpen = false }) {
                                        CURRENCY_OPTIONS.forEach { opt ->
                                            DropdownMenuItem(
                                                text = { Text("${opt.code} — ${opt.name}") },
                                                onClick = {
                                                    convFrom = opt.id
                                                    fromMenuOpen = false
                                                }
                                            )
                                        }
                                    }
                                }

                                FluidIconButton(
                                    onClick = {
                                        val tmp = convFrom
                                        convFrom = convTo
                                        convTo = tmp
                                    }
                                ) {
                                    Icon(Icons.Rounded.SwapHoriz, contentDescription = t.customize.converterSwap, tint = colors.accentText)
                                }

                                Box(modifier = Modifier.weight(1f)) {
                                    FluidSurface(
                                        onClick = { toMenuOpen = true },
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.glassSurface,
                                        border = BorderStroke(1.dp, colors.glassBorder),
                                        modifier = Modifier.fillMaxWidth().height(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("${t.customize.converterTo}: ${convTo.value}", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                                        }
                                    }
                                    DropdownMenu(expanded = toMenuOpen, onDismissRequest = { toMenuOpen = false }) {
                                        CURRENCY_OPTIONS.forEach { opt ->
                                            DropdownMenuItem(
                                                text = { Text("${opt.code} — ${opt.name}") },
                                                onClick = {
                                                    convTo = opt.id
                                                    toMenuOpen = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = formatMoney(convertedResult, convTo),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colors.accentText
                            )
                            Text(t.customize.converterRateNote, style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                        }
                    }
                }

                CustomizeTab.TAGS -> {
                    Text(t.customize.newCustomCategory, style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.glassInset)
                            .border(1.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            TransactionType.EXPENSE to t.transactions.expense,
                            TransactionType.INCOME to t.transactions.income
                        ).forEach { (typeOpt, label) ->
                            val active = catType == typeOpt
                            val pillBg by animateColorAsState(
                                targetValue = if (active) colors.accent else colors.glassInset,
                                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                                label = "customCatTypeBg"
                            )
                            FluidSurface(
                                onClick = { catType = typeOpt },
                                shape = RoundedCornerShape(11.dp),
                                color = pillBg,
                                border = null,
                                modifier = Modifier.weight(1f).height(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) colors.onAccent else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = catName,
                        onValueChange = { raw ->
                            catName = raw.take(24)
                            catError = null
                        },
                        placeholder = {
                            Text(
                                if (catType == TransactionType.EXPENSE) {
                                    t.customize.categoryNamePlaceholderExpense
                                } else {
                                    t.customize.categoryNamePlaceholderIncome
                                }
                            )
                        },
                        singleLine = true,
                        isError = catError != null,
                        modifier = Modifier.fillMaxWidth().testTag("custom_category_name_input")
                    )

                    val filteredIcons = remember(iconQuery, selectedIconGroup) {
                        val q = iconQuery.trim().lowercase()
                        CUSTOM_ICON_OPTIONS.filter { opt ->
                            val matchesGroup = selectedIconGroup == IconGroup.ALL || opt.group == selectedIconGroup
                            val matchesQuery = q.isEmpty() ||
                                opt.label.lowercase().contains(q) ||
                                opt.keywords.lowercase().contains(q)
                            matchesGroup && matchesQuery
                        }
                    }
                    val selectedIconOption = remember(catIcon) {
                        CUSTOM_ICON_OPTIONS.firstOrNull { it.id == catIcon }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(t.customize.icon, style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
                        Text(
                            text = "${selectedIconOption?.label ?: catIcon.value} • ${filteredIcons.size} icons",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.accentText
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.glassInset,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CategoryIconBadge(
                                    iconOverride = catIcon,
                                    colorOverride = catColor,
                                    size = 42.dp
                                )
                                OutlinedTextField(
                                    value = iconQuery,
                                    onValueChange = { iconQuery = it.take(28) },
                                    placeholder = {
                                        Text(
                                            text = "Search items (coffee, pizza, fuel, laptop...)",
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null,
                                            tint = colors.textMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        if (iconQuery.isNotEmpty()) {
                                            FluidIconButton(onClick = { iconQuery = "" }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Clear icon search",
                                                    tint = colors.textMuted,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = colors.accent,
                                        unfocusedBorderColor = colors.glassBorder,
                                        focusedContainerColor = colors.glassSurface,
                                        unfocusedContainerColor = colors.glassSurface
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(vertical = 2.dp)
                            ) {
                                items(IconGroup.entries, key = { it.name }) { group ->
                                    val active = selectedIconGroup == group
                                    FluidSurface(
                                        onClick = { selectedIconGroup = group },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (active) colors.accentTintBg else colors.glassSurface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) colors.accentTintBorder else colors.glassBorder
                                        )
                                    ) {
                                        Text(
                                            text = group.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (active) colors.accentText else colors.textSecondary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            if (filteredIcons.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(112.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No matching item icons",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textMuted
                                    )
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 50.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(236.dp)
                                        .testTag("custom_icon_grid")
                                ) {
                                    items(filteredIcons, key = { it.id.value }) { opt ->
                                        val active = catIcon == opt.id
                                        FluidSurface(
                                            onClick = { catIcon = opt.id },
                                            shape = RoundedCornerShape(13.dp),
                                            color = if (active) colors.accentTintBg else colors.glassSurface,
                                            border = BorderStroke(
                                                if (active) 1.5.dp else 1.dp,
                                                if (active) colors.accent else colors.glassBorder
                                            ),
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = categoryIconVector(opt.id),
                                                    contentDescription = opt.label,
                                                    tint = if (active) colors.accentText else colors.textSecondary,
                                                    modifier = Modifier.size(21.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Text(t.customize.badgeColor, style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CATEGORY_COLOR_PALETTE.values.forEach { spec ->
                            val active = catColor == spec.id
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(spec.accentHex)
                                    .border(
                                        width = if (active) 3.dp else 0.dp,
                                        color = if (active) colors.textPrimary else spec.accentHex,
                                        shape = CircleShape
                                    )
                                    .clickable { catColor = spec.id }
                            )
                        }
                    }

                    catError?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = colors.expense)
                    }

                    FluidButton(
                        onClick = {
                            val err = validateCustomCategoryInput(catName, customCategories)
                            if (err != null) {
                                catError = err
                            } else {
                                onAddCustomCategory(catName.trim(), catType, catIcon, catColor) {
                                    catName = ""
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent
                        ),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(t.customize.addCustomCategoryBtn)
                    }

                    Text(t.customize.yourCustomCategories, style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                    if (customCategories.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.glassInset,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = t.customize.noCustomCategories,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            customCategories.forEach { cat ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.glassInset,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CategoryIconBadge(
                                            iconOverride = cat.iconId,
                                            colorOverride = cat.colorId,
                                            size = 34.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(cat.name, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                            Text(
                                                text = if (cat.transactionType == TransactionType.EXPENSE) t.transactions.expense else t.transactions.income,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.textMuted
                                            )
                                        }
                                        FluidIconButton(onClick = { onDeleteCustomCategory(cat.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete ${cat.name}",
                                                tint = colors.expense
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
