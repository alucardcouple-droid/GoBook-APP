package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CurrencyId
import com.example.model.CustomCategory
import com.example.model.LanguageId
import com.example.model.Transaction
import com.example.model.TransactionType
import com.example.ui.components.AnimatedMoneyText
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.FluidIconButton
import com.example.ui.components.FluidSurface
import com.example.ui.components.GlassCard
import com.example.ui.components.IncomeExpenseChart
import com.example.ui.components.MonthSelector
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoneyTrackThemeTokens
import com.example.util.UITranslations
import com.example.util.calculateCategoryBreakdown
import com.example.util.calculateDashboardSummary
import com.example.util.calculateMonthlySeries
import com.example.util.formatMoney
import com.example.util.formatMonthLabel
import com.example.util.getAvailableMonths
import com.example.util.translateCategory
import java.time.YearMonth
import kotlin.math.roundToLong

@Composable
fun StatisticsScreen(
    transactions: List<Transaction>,
    customCategories: List<CustomCategory>,
    activeMonth: String,
    currencyId: CurrencyId,
    languageId: LanguageId,
    t: UITranslations,
    onSelectMonth: (String) -> Unit,
    onShareSnapshot: () -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    var breakdownType by remember { mutableStateOf(TransactionType.EXPENSE) }

    val availableMonths = remember(transactions, activeMonth) {
        getAvailableMonths(transactions, activeMonth)
    }
    val summary = remember(transactions, activeMonth) {
        calculateDashboardSummary(transactions, activeMonth)
    }
    val monthlySeries = remember(transactions, activeMonth, languageId) {
        calculateMonthlySeries(transactions, activeMonth, 6, languageId)
    }
    val expenseBreakdown = remember(transactions, activeMonth) {
        calculateCategoryBreakdown(transactions, activeMonth, TransactionType.EXPENSE)
    }
    val incomeBreakdown = remember(transactions, activeMonth) {
        calculateCategoryBreakdown(transactions, activeMonth, TransactionType.INCOME)
    }
    val daysInMonth = remember(activeMonth) {
        runCatching { YearMonth.parse(activeMonth).lengthOfMonth() }.getOrDefault(30)
    }
    val avgDailySpend = remember(summary.monthlyExpenses, daysInMonth) {
        (summary.monthlyExpenses.toDouble() / daysInMonth.toDouble()).roundToLong()
    }
    val topExpense = expenseBreakdown.firstOrNull()
    val currentBreakdown = if (breakdownType == TransactionType.EXPENSE) expenseBreakdown else incomeBreakdown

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
            // Header
            item(key = "stats_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = t.statistics.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = t.statistics.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    FluidIconButton(
                        onClick = onShareSnapshot,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.glassSurface)
                            .border(1.dp, colors.glassBorder, RoundedCornerShape(12.dp))
                            .testTag("stats_share_snapshot_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share summary snapshot",
                            tint = colors.accentText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    MonthSelector(
                        activeMonth = activeMonth,
                        availableMonths = availableMonths,
                        languageId = languageId,
                        onSelectMonth = onSelectMonth
                    )
                }
            }

            // 3 KPI Cards
            item(key = "stats_kpis") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassCard(
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = t.statistics.netCashflow,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        AnimatedMoneyText(
                            targetAmount = summary.monthlySavings,
                            currencyId = currencyId,
                            compact = true,
                            showSign = true,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (summary.monthlySavings >= 0) colors.income else colors.expense
                        )
                        Text(
                            text = "${t.statistics.savingsRateLabel}: ${summary.savingsRate}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }

                    GlassCard(
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = t.statistics.avgDailySpend,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        AnimatedMoneyText(
                            targetAmount = avgDailySpend,
                            currencyId = currencyId,
                            compact = true,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${daysInMonth}d",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }

                    GlassCard(
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = t.statistics.topExpense,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = topExpense?.let { translateCategory(it.category, languageId) }
                                ?: t.statistics.none,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = topExpense?.let { "${it.percentage}%" } ?: t.statistics.noExpenses,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.expense
                        )
                    }
                }
            }

            // 6-Month Cashflow Chart Card
            item(key = "stats_cashflow") {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = t.statistics.incomeVsExpenses,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "${t.statistics.sixMonthEnding} ${formatMonthLabel(activeMonth, false, languageId)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    IncomeExpenseChart(
                        data = monthlySeries,
                        currencyId = currencyId,
                        languageId = languageId,
                        incomeLabel = t.home.income,
                        expenseLabel = t.home.expenses,
                        tapHint = t.home.tapMonthHint,
                        compact = false
                    )
                }
            }

            // Category Breakdown Donut Chart Card
            item(key = "stats_breakdown") {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = t.statistics.categoryBreakdown,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.glassInset)
                                .border(1.dp, colors.glassBorder, RoundedCornerShape(12.dp))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            listOf(
                                TransactionType.EXPENSE to t.statistics.expenses,
                                TransactionType.INCOME to t.statistics.income
                            ).forEach { (typeOpt, label) ->
                                val active = breakdownType == typeOpt
                                val pillBg by animateColorAsState(
                                    targetValue = if (active) colors.accent else colors.glassInset,
                                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                                    label = "statsBreakdownToggle"
                                )
                                FluidSurface(
                                    onClick = { breakdownType = typeOpt },
                                    shape = RoundedCornerShape(9.dp),
                                    color = pillBg,
                                    border = null
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (active) colors.onAccent else colors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (currentBreakdown.isEmpty()) {
                        val emptyPrefix = if (breakdownType == TransactionType.EXPENSE) {
                            t.statistics.emptyBreakdownExpense
                        } else {
                            t.statistics.emptyBreakdownIncome
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.glassInset)
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$emptyPrefix ${formatMonthLabel(activeMonth, false, languageId)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textMuted
                            )
                        }
                    } else {
                        CategoryDonutChart(
                            items = currentBreakdown,
                            customCategories = customCategories,
                            currencyId = currencyId,
                            languageId = languageId,
                            totalLabel = t.statistics.total
                        )
                    }
                }
            }

            item(key = "stats_bottom_spacer") { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}
