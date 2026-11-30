package com.example.ui.sheets

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DEFAULT_BUDGETS
import com.example.data.resolveCategoryMeta
import com.example.model.CategoryBreakdownItem
import com.example.model.CurrencyId
import com.example.model.CustomCategory
import com.example.model.LanguageId
import com.example.model.SharedLedger
import com.example.model.ThemeId
import com.example.model.Transaction
import com.example.model.TransactionType
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.FluidButton
import com.example.ui.components.FluidIconButton
import com.example.ui.components.FluidSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoneyTrackThemeTokens
import com.example.ui.theme.getThemePreset
import com.example.util.UITranslations
import com.example.util.calculateBudgetProgress
import com.example.util.calculateCategoryBreakdown
import com.example.util.calculateDashboardSummary
import com.example.util.formatMoney
import com.example.util.formatMonthLabel
import com.example.util.shareBitmapAsPng
import com.example.util.translateCategory
import kotlinx.coroutines.launch

private enum class SnapshotCardMode {
    OVERVIEW,
    BREAKDOWN
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareSnapshotModalSheet(
    ledger: SharedLedger,
    transactions: List<Transaction>,
    activeMonth: String,
    currencyId: CurrencyId,
    languageId: LanguageId,
    t: UITranslations,
    onDismiss: () -> Unit,
    onShareError: (String) -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val graphicsLayer = rememberGraphicsLayer()

    var cardMode by remember { mutableStateOf(SnapshotCardMode.OVERVIEW) }
    var hideBalance by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }

    val customCategories = remember(ledger.customCategories) {
        ledger.customCategories.values.sortedBy { it.createdAt }
    }
    val summary = remember(transactions, activeMonth) {
        calculateDashboardSummary(transactions, activeMonth)
    }
    val monthBudgets = remember(ledger.budgetsByMonth, activeMonth) {
        ledger.budgetsByMonth[activeMonth] ?: DEFAULT_BUDGETS
    }
    val budgetProgress = remember(transactions, monthBudgets, activeMonth, customCategories, currencyId) {
        calculateBudgetProgress(transactions, monthBudgets, activeMonth, customCategories, currencyId)
    }
    val topExpenses = remember(transactions, activeMonth) {
        calculateCategoryBreakdown(transactions, activeMonth, TransactionType.EXPENSE).take(4)
    }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = colors.accentText)
                    }
                    Column {
                        Text(
                            text = "Share Summary Snapshot",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Export a clean Emerald Dark card for ${formatMonthLabel(activeMonth, false, languageId)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted
                        )
                    }
                }
                FluidIconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textMuted)
                }
            }

            // Card Layout Mode Switcher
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
                    SnapshotCardMode.OVERVIEW to t.home.overview,
                    SnapshotCardMode.BREAKDOWN to t.statistics.categoryBreakdown
                ).forEach { (mode, label) ->
                    val active = cardMode == mode
                    val tabBg by animateColorAsState(
                        targetValue = if (active) colors.accent else colors.glassInset,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "snapshotModeTabBg"
                    )
                    FluidSurface(
                        onClick = { cardMode = mode },
                        shape = RoundedCornerShape(11.dp),
                        color = tabBg,
                        border = null,
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .testTag("snapshot_mode_${mode.name.lowercase()}")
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

            // Capturable Emerald Dark Snapshot Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawWithContent {
                        graphicsLayer.record {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(graphicsLayer)
                    }
            ) {
                GoBookSnapshotCard(
                    walletName = ledger.name,
                    monthLabel = formatMonthLabel(activeMonth, short = false, lang = languageId),
                    memberCount = ledger.memberUids.size,
                    mode = cardMode,
                    hideBalance = hideBalance,
                    totalBalance = summary.totalBalance,
                    monthlyIncome = summary.monthlyIncome,
                    monthlyExpenses = summary.monthlyExpenses,
                    monthlySavings = summary.monthlySavings,
                    savingsRate = summary.savingsRate,
                    budgetPercentage = budgetProgress.overallPercentage,
                    topExpenses = topExpenses,
                    customCategories = customCategories,
                    currencyId = currencyId,
                    languageId = languageId,
                    t = t
                )
            }

            // Privacy Toggle Row
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.glassInset,
                border = BorderStroke(1.dp, colors.glassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (hideBalance) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = colors.accentText,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Hide Exact Total Balance",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Mask total wallet balance before sharing",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                        }
                    }
                    Switch(
                        checked = hideBalance,
                        onCheckedChange = { hideBalance = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onAccent,
                            checkedTrackColor = colors.accent
                        ),
                        modifier = Modifier.testTag("snapshot_hide_balance_switch")
                    )
                }
            }

            // Primary Share Action
            FluidButton(
                onClick = {
                    if (isExporting) return@FluidButton
                    isExporting = true
                    scope.launch {
                        runCatching {
                            val bmp = graphicsLayer.toImageBitmap().asAndroidBitmap()
                            shareBitmapAsPng(
                                context = context,
                                bitmap = bmp,
                                fileNamePrefix = "gobook-$activeMonth"
                            ).getOrThrow()
                        }.onSuccess {
                            isExporting = false
                            onDismiss()
                        }.onFailure { err ->
                            isExporting = false
                            onShareError(err.message ?: "Could not share snapshot image.")
                        }
                    }
                },
                enabled = !isExporting,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.onAccent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("snapshot_share_image_button")
            ) {
                if (isExporting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = colors.onAccent,
                        strokeWidth = 2.2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Preparing PNG...")
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Share Snapshot Image",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun GoBookSnapshotCard(
    walletName: String,
    monthLabel: String,
    memberCount: Int,
    mode: SnapshotCardMode,
    hideBalance: Boolean,
    totalBalance: Long,
    monthlyIncome: Long,
    monthlyExpenses: Long,
    monthlySavings: Long,
    savingsRate: Int,
    budgetPercentage: Int,
    topExpenses: List<CategoryBreakdownItem>,
    customCategories: List<CustomCategory>,
    currencyId: CurrencyId,
    languageId: LanguageId,
    t: UITranslations
) {
    val emerald = remember { getThemePreset(ThemeId.EMERALD) }
    val bgObsidian = Color(0xFF06090D)
    val glassSurface = Color(0xFF10161E).copy(alpha = 0.88f)
    val glassInset = Color(0xFF18212C).copy(alpha = 0.78f)
    val glassBorder = Color.White.copy(alpha = 0.14f)
    val textPrimary = Color(0xFFF8FAFC)
    val textSecondary = Color(0xFFCBD5E1)
    val textMuted = Color(0xFF94A3B8)
    val incomeColor = Color(0xFF34D399)
    val expenseColor = Color(0xFFFB7185)
    val accent = emerald.accentDark
    val accentText = emerald.accentLightHex
    val shape = remember { RoundedCornerShape(24.dp) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgObsidian)
            .drawWithCache {
                val topGlow = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.86f, size.height * 0.10f),
                    radius = (size.width * 0.75f).coerceAtLeast(1f)
                )
                val bottomGlow = Brush.radialGradient(
                    colors = listOf(emerald.secondaryGlow.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width * 0.14f, size.height * 0.90f),
                    radius = (size.width * 0.72f).coerceAtLeast(1f)
                )
                onDrawBehind {
                    drawRect(brush = topGlow)
                    drawRect(brush = bottomGlow)
                }
            }
            .border(
                1.2.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.26f),
                        accent.copy(alpha = 0.42f),
                        glassBorder
                    )
                ),
                shape
            )
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Card Header with GoBook emblem & month pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color(0xFF0A111B))
                            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(17.dp)) {
                            val w = size.width
                            val h = size.height
                            drawRoundRect(
                                color = Color(0xFF2A3640),
                                topLeft = Offset(w * 0.12f, h * 0.56f),
                                size = Size(w * 0.19f, h * 0.34f),
                                cornerRadius = CornerRadius(3f, 3f)
                            )
                            drawRoundRect(
                                color = accent.copy(alpha = 0.7f),
                                topLeft = Offset(w * 0.405f, h * 0.40f),
                                size = Size(w * 0.19f, h * 0.50f),
                                cornerRadius = CornerRadius(3f, 3f)
                            )
                            drawRoundRect(
                                color = accent,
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
                                color = accentText,
                                style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "GoBook",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = textPrimary
                        )
                        Text(
                            text = walletName,
                            style = MaterialTheme.typography.labelSmall,
                            color = textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.36f))
                ) {
                    Text(
                        text = monthLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = accentText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            AnimatedContent(
                targetState = mode,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "snapshotCardContent"
            ) { currentMode ->
                if (currentMode == SnapshotCardMode.OVERVIEW) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Hero Balance Glass Panel
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(glassSurface)
                                .border(1.dp, glassBorder, RoundedCornerShape(18.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = t.home.totalBalance,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = textSecondary
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (savingsRate >= 0) incomeColor.copy(alpha = 0.16f) else expenseColor.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "${t.home.savingsRate}: $savingsRate%",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (savingsRate >= 0) incomeColor else expenseColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = if (hideBalance) "••••••" else formatMoney(totalBalance, currencyId),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // 3 Mini KPI Tiles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SnapshotMiniTile(
                                label = t.home.income,
                                value = formatMoney(monthlyIncome, currencyId, compact = true),
                                color = incomeColor,
                                bg = glassInset,
                                border = glassBorder,
                                labelColor = textMuted,
                                modifier = Modifier.weight(1f)
                            )
                            SnapshotMiniTile(
                                label = t.home.expenses,
                                value = formatMoney(monthlyExpenses, currencyId, compact = true),
                                color = expenseColor,
                                bg = glassInset,
                                border = glassBorder,
                                labelColor = textMuted,
                                modifier = Modifier.weight(1f)
                            )
                            SnapshotMiniTile(
                                label = t.home.savings,
                                value = formatMoney(monthlySavings, currencyId, compact = true, showSign = true),
                                color = if (monthlySavings >= 0) accentText else expenseColor,
                                bg = glassInset,
                                border = glassBorder,
                                labelColor = textMuted,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Budget Progress Bar
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(glassInset)
                                .border(1.dp, glassBorder, RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = t.home.monthlyBudget,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = textSecondary
                                )
                                Text(
                                    text = "$budgetPercentage%",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (budgetPercentage > 100) expenseColor else accentText
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (budgetPercentage / 100f).coerceIn(0f, 1f) },
                                color = if (budgetPercentage > 100) expenseColor else accent,
                                trackColor = Color.White.copy(alpha = 0.10f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(glassSurface)
                            .border(1.dp, glassBorder, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = t.statistics.categoryBreakdown,
                                style = MaterialTheme.typography.titleMedium,
                                color = textPrimary
                            )
                            Text(
                                text = formatMoney(monthlyExpenses, currencyId, compact = true),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = expenseColor
                            )
                        }

                        if (topExpenses.isEmpty()) {
                            Text(
                                text = "${t.statistics.emptyBreakdownExpense} $monthLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = textMuted,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            topExpenses.forEach { item ->
                                val meta = resolveCategoryMeta(item.category, customCategories)
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            CategoryIconBadge(
                                                category = item.category,
                                                customCategories = customCategories,
                                                size = 28.dp
                                            )
                                            Text(
                                                text = translateCategory(item.category, languageId),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "${formatMoney(item.amount, currencyId, compact = true)} • ${item.percentage}%",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily
                                            ),
                                            color = textSecondary
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (item.percentage / 100f).coerceIn(0f, 1f) },
                                        color = meta.accentColor,
                                        trackColor = Color.White.copy(alpha = 0.08f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Footer strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = if (memberCount > 1) "$memberCount ${t.home.membersSynced}" else "Emerald Dark",
                        style = MaterialTheme.typography.labelSmall,
                        color = textMuted
                    )
                }
                Text(
                    text = "GoBook Ledger",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = accentText
                )
            }
        }
    }
}

@Composable
private fun SnapshotMiniTile(
    label: String,
    value: String,
    color: Color,
    bg: Color,
    border: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
