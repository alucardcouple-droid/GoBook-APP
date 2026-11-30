package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.data.DEFAULT_BUDGETS
import com.example.data.resolveCategoryMeta
import com.example.model.BudgetHealthStatus
import com.example.model.BudgetMap
import com.example.model.CurrencyId
import com.example.model.CustomCategory
import com.example.model.LanguageId
import com.example.model.Transaction
import com.example.ui.components.AnimatedMoneyText
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.FluidButton
import com.example.ui.components.FluidIconButton
import com.example.ui.components.FluidOutlinedButton
import com.example.ui.components.FluidSurface
import com.example.ui.components.GlassCard
import com.example.ui.components.MonthSelector
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoneyTrackThemeTokens
import com.example.util.UITranslations
import com.example.util.calculateBudgetProgress
import com.example.util.calculateDailyBudgetAllowance
import com.example.util.formatMoney
import com.example.util.formatMoneyInputString
import com.example.util.formatMonthLabel
import com.example.util.getAvailableMonths
import com.example.util.getCurrencyConfig
import com.example.util.parseMoneyInput
import com.example.util.translateCategory
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetScreen(
    transactions: List<Transaction>,
    budgetsByMonth: Map<String, BudgetMap>,
    customCategories: List<CustomCategory>,
    activeMonth: String,
    currencyId: CurrencyId,
    languageId: LanguageId,
    t: UITranslations,
    onSelectMonth: (String) -> Unit,
    onUpdateBudgetLimit: (String, Long) -> Unit,
    onDeleteCategoryFromMonth: (String) -> Unit,
    onRestoreCategory: (String) -> Unit,
    onRestoreAllDeleted: () -> Unit,
    onResetDefaultBudgets: () -> Unit,
    onOpenAddCustomCategory: () -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    val cfg = remember(currencyId) { getCurrencyConfig(currencyId) }
    val availableMonths = remember(transactions, activeMonth) {
        getAvailableMonths(transactions, activeMonth)
    }
    val monthBudgets = remember(budgetsByMonth, activeMonth) {
        budgetsByMonth[activeMonth] ?: DEFAULT_BUDGETS
    }
    val progress = remember(transactions, monthBudgets, activeMonth, customCategories, currencyId) {
        calculateBudgetProgress(transactions, monthBudgets, activeMonth, customCategories, currencyId)
    }
    val dailyPace = remember(progress.totalRemaining, activeMonth) {
        calculateDailyBudgetAllowance(progress.totalRemaining, activeMonth)
    }

    var editingCategory by remember { mutableStateOf<String?>(null) }
    var limitInput by remember { mutableStateOf("") }
    var limitError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header + Month Selector + Quick Actions
            item(key = "budget_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = t.budget.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${t.budget.subtitle} ${formatMonthLabel(activeMonth, false, languageId)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted
                            )
                        }
                        MonthSelector(
                            activeMonth = activeMonth,
                            availableMonths = availableMonths,
                            languageId = languageId,
                            onSelectMonth = onSelectMonth
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FluidOutlinedButton(
                            onClick = onResetDefaultBudgets,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.glassBorder),
                            modifier = Modifier.height(42.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Restore,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(t.budget.restore)
                        }

                        FluidButton(
                            onClick = onOpenAddCustomCategory,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accent,
                                contentColor = colors.onAccent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("budget_add_custom_category_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(t.budget.customCategory)
                        }
                    }
                }
            }

            // Deleted Budget Categories Restore Bar
            if (progress.deletedCategories.isNotEmpty()) {
                item(key = "budget_deleted_bar") {
                    GlassCard(
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = t.budget.deletedCategories,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textSecondary
                            )
                            TextButton(onClick = onRestoreAllDeleted) {
                                Text(t.budget.restoreAll, color = colors.accentText)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            progress.deletedCategories.forEach { cat ->
                                FluidSurface(
                                    onClick = { onRestoreCategory(cat) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = colors.accentTintBg,
                                    border = BorderStroke(1.dp, colors.accentTintBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            tint = colors.accentText,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = translateCategory(cat, languageId),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.accentText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Overall Budget Summary Card
            item(key = "budget_overall_card") {
                val statusColor = when (progress.overallStatus) {
                    BudgetHealthStatus.OK -> colors.income
                    BudgetHealthStatus.NEAR -> colors.warning
                    BudgetHealthStatus.OVER -> colors.expense
                }
                val statusLabel = when (progress.overallStatus) {
                    BudgetHealthStatus.OK -> t.budgetStatus.onTrack
                    BudgetHealthStatus.NEAR -> t.budgetStatus.nearLimit
                    BudgetHealthStatus.OVER -> t.budgetStatus.overBudget
                }

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = t.budget.totalMonthlyLimit,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textMuted
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = statusColor.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "${t.budget.status}: $statusLabel",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    AnimatedMoneyText(
                        targetAmount = progress.totalLimit,
                        currencyId = currencyId,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val animOverall by animateFloatAsState(
                        targetValue = (progress.overallPercentage / 100f).coerceIn(0f, 1f),
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "budgetOverallProgress"
                    )
                    LinearProgressIndicator(
                        progress = { animOverall },
                        color = statusColor,
                        trackColor = colors.divider,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${t.budget.spent}: ${formatMoney(progress.totalSpent, currencyId)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = colors.textSecondary
                        )
                        Text(
                            text = if (progress.totalRemaining >= 0) {
                                "${t.budget.remaining}: ${formatMoney(progress.totalRemaining, currencyId)}"
                            } else {
                                "${t.budget.overBy}: ${formatMoney(-progress.totalRemaining, currencyId)}"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = if (progress.totalRemaining >= 0) colors.income else colors.expense
                        )
                    }

                    if (dailyPace.isCurrentOrFuture && progress.totalRemaining > 0L) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${t.home.dailyPace}: ${formatMoney(dailyPace.dailyAmount.roundToLong(), currencyId)}${t.home.perDayLeft}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accentText
                        )
                    }
                }
            }

            if (progress.categories.isEmpty()) {
                item(key = "budget_empty") {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${t.budget.noActiveCategories} ${formatMonthLabel(activeMonth, false, languageId)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = t.budget.noActiveCategoriesDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted
                            )
                            FluidButton(onClick = onResetDefaultBudgets) {
                                Text(t.budget.restoreBudgets)
                            }
                        }
                    }
                }
            } else {
                items(progress.categories, key = { it.category }) { status ->
                    val meta = resolveCategoryMeta(status.category, customCategories)
                    val barColor = when (status.status) {
                        BudgetHealthStatus.OK -> meta.accentColor
                        BudgetHealthStatus.NEAR -> colors.warning
                        BudgetHealthStatus.OVER -> colors.expense
                    }
                    val statusText = when (status.status) {
                        BudgetHealthStatus.OK -> t.budgetStatus.onTrack
                        BudgetHealthStatus.NEAR -> t.budgetStatus.nearLimit
                        BudgetHealthStatus.OVER -> t.budgetStatus.overBudget
                    }

                    GlassCard(modifier = Modifier.fillMaxWidth().animateItem()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                CategoryIconBadge(
                                    category = status.category,
                                    customCategories = customCategories,
                                    size = 42.dp
                                )
                                Column {
                                    Text(
                                        text = translateCategory(status.category, languageId),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$statusText • ${status.percentage}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = barColor
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FluidIconButton(
                                    onClick = {
                                        editingCategory = status.category
                                        limitInput = formatMoneyInputString(status.limit.toString(), currencyId)
                                        limitError = null
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize().size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = t.budget.editLimit,
                                        tint = colors.accentText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                FluidIconButton(
                                    onClick = { onDeleteCategoryFromMonth(status.category) },
                                    modifier = Modifier.minimumInteractiveComponentSize().size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove budget category",
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val animCatProgress by animateFloatAsState(
                            targetValue = (status.percentage / 100f).coerceIn(0f, 1f),
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "budgetCatProgress"
                        )
                        LinearProgressIndicator(
                            progress = { animCatProgress },
                            color = barColor,
                            trackColor = colors.divider,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${formatMoney(status.spent, currencyId)} ${t.home.of} ${formatMoney(status.limit, currencyId, compact = true)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = colors.textSecondary
                            )
                            Text(
                                text = if (status.remaining >= 0) {
                                    "${formatMoney(status.remaining, currencyId, compact = true)} ${t.home.left}"
                                } else {
                                    "${formatMoney(-status.remaining, currencyId, compact = true)} ${t.home.over}"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = if (status.remaining >= 0) colors.income else colors.expense
                            )
                        }
                    }
                }
            }

            item(key = "budget_bottom_spacer") { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }

    if (editingCategory != null) {
        val catName = editingCategory!!
        AlertDialog(
            onDismissRequest = { editingCategory = null },
            title = {
                Text("${t.budget.monthlyLimitFor} ${translateCategory(catName, languageId)}")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = limitInput,
                        onValueChange = { raw ->
                            limitInput = formatMoneyInputString(raw, currencyId)
                            limitError = null
                        },
                        prefix = { Text("${cfg.symbol} ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = limitError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (limitError != null) {
                        Text(
                            text = limitError!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.expense
                        )
                    }
                }
            },
            confirmButton = {
                FluidButton(
                    onClick = {
                        val parsed = parseMoneyInput(limitInput, currencyId)
                        if (parsed <= 0L) {
                            limitError = "${t.budget.limitError} ${cfg.symbol}0"
                        } else {
                            onUpdateBudgetLimit(catName, parsed)
                            editingCategory = null
                        }
                    }
                ) {
                    Text(t.modals.saveChanges)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCategory = null }) {
                    Text(t.transactions.cancel)
                }
            }
        )
    }
}
