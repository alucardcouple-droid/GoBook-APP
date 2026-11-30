package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CATEGORY_COLOR_PALETTE
import com.example.data.DEFAULT_BUDGETS
import com.example.model.BudgetHealthStatus
import com.example.model.CurrencyId
import com.example.model.CustomCategory
import com.example.model.LanguageId
import com.example.model.NavTab
import com.example.model.SavingsGoal
import com.example.model.SharedLedger
import com.example.model.Transaction
import com.example.model.TransactionFilters
import com.example.model.TransactionType
import com.example.ui.components.AnimatedMoneyText
import com.example.ui.components.AvatarBadge
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.FluidButton
import com.example.ui.components.FluidIconButton
import com.example.ui.components.FluidOutlinedButton
import com.example.ui.components.FluidSurface
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeroCard
import com.example.ui.components.IncomeExpenseChart
import com.example.ui.components.MonthSelector
import com.example.ui.components.TransactionRow
import com.example.ui.components.fluidPressScale
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoneyTrackThemeTokens
import com.example.util.UITranslations
import com.example.util.calculateBudgetProgress
import com.example.util.calculateDailyBudgetAllowance
import com.example.util.calculateDashboardSummary
import com.example.util.calculateGoalProgress
import com.example.util.calculateMonthlySeries
import com.example.util.filterTransactions
import com.example.util.formatDisplayDate
import com.example.util.formatMoney
import com.example.util.formatMonthLabel
import com.example.util.getAvailableMonths
import kotlin.math.roundToLong

@Composable
fun HomeScreen(
    ledger: SharedLedger,
    transactions: List<Transaction>,
    activeMonth: String,
    currencyId: CurrencyId,
    languageId: LanguageId,
    familyAvatar: String?,
    t: UITranslations,
    onSelectMonth: (String) -> Unit,
    onAddTransaction: (TransactionType) -> Unit,
    onEditTransaction: (Transaction) -> Unit,
    onPreviewImage: (String, String) -> Unit,
    onOpenGoal: (SavingsGoal?) -> Unit,
    onOpenAccountSync: () -> Unit,
    onNavigateTab: (NavTab) -> Unit,
    onInspectMonthInTransactions: (String) -> Unit,
    onShareSnapshot: () -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    val customCategories = remember(ledger.customCategories) {
        ledger.customCategories.values.sortedBy { it.createdAt }
    }
    val savingsGoals = remember(ledger.savingsGoals) {
        ledger.savingsGoals.values.sortedBy { it.createdAt }
    }
    val availableMonths = remember(transactions, activeMonth) {
        getAvailableMonths(transactions, activeMonth)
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
    val dailyPace = remember(budgetProgress.totalRemaining, activeMonth) {
        calculateDailyBudgetAllowance(budgetProgress.totalRemaining, activeMonth)
    }
    val monthlySeries = remember(transactions, activeMonth, languageId) {
        calculateMonthlySeries(transactions, activeMonth, 6, languageId)
    }
    val recentTransactions = remember(transactions, activeMonth) {
        filterTransactions(transactions, TransactionFilters(month = activeMonth)).take(5)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 920.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Overview Header + Month Selector
                item(key = "home_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = t.home.overview,
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = ledger.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                                .testTag("home_share_snapshot_button")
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

                // Hero Total Balance Card
                item(key = "home_hero") {
                    GlassHeroCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = t.home.totalBalance,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textSecondary
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (summary.savingsRate >= 0) colors.incomeBg else colors.expenseBg
                            ) {
                                Text(
                                    text = "${t.home.savingsRate}: ${summary.savingsRate}%",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (summary.savingsRate >= 0) colors.income else colors.expense,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        AnimatedMoneyText(
                            targetAmount = summary.totalBalance,
                            currencyId = currencyId,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.textPrimary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MiniStatTile(
                                label = t.home.income,
                                amount = summary.monthlyIncome,
                                currencyId = currencyId,
                                valueColor = colors.income,
                                modifier = Modifier.weight(1f)
                            )
                            MiniStatTile(
                                label = t.home.expenses,
                                amount = summary.monthlyExpenses,
                                currencyId = currencyId,
                                valueColor = colors.expense,
                                modifier = Modifier.weight(1f)
                            )
                            MiniStatTile(
                                label = t.home.savings,
                                amount = summary.monthlySavings,
                                currencyId = currencyId,
                                showSign = true,
                                valueColor = if (summary.monthlySavings >= 0) colors.accentText else colors.expense,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FluidOutlinedButton(
                                onClick = { onAddTransaction(TransactionType.EXPENSE) },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, colors.expense.copy(alpha = 0.35f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = colors.expenseBg,
                                    contentColor = colors.expense
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("add_expense_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = t.home.addExpense,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            FluidButton(
                                onClick = { onAddTransaction(TransactionType.INCOME) },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.accent,
                                    contentColor = colors.onAccent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("add_income_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = t.home.addIncome,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Family Wallet Sync Banner
                item(key = "home_family_sync") {
                    val memberCount = ledger.memberUids.size
                    val isSingleMember = memberCount <= 1
                    val syncTitle = if (isSingleMember) t.home.syncInviteTitle else ledger.name
                    val syncDesc = if (isSingleMember) {
                        t.home.syncInviteDesc.replace("{code}", ledger.inviteCode)
                    } else {
                        val word = if (memberCount == 1) t.home.memberSynced else t.home.membersSynced
                        "$memberCount $word • ${ledger.inviteCode}"
                    }

                    GlassCard(
                        onClick = onOpenAccountSync,
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_family_sync_banner")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AvatarBadge(
                                value = familyAvatar,
                                fallbackType = "family",
                                label = ledger.name,
                                size = 44.dp,
                                isCircle = false
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = syncTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = syncDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = colors.accentTintBg
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Group,
                                    contentDescription = "Open family sync",
                                    tint = colors.accentText,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Savings Goals Section
                item(key = "home_savings_goals") {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = t.home.savingsGoals,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.textPrimary
                                )
                                val subtitle = if (savingsGoals.isEmpty()) {
                                    t.home.goalSubtitleEmpty
                                } else {
                                    val totalSavedGoals = savingsGoals.sumOf { it.savedAmount }
                                    val goalWord = if (savingsGoals.size == 1) t.home.goalWordSingular else t.home.goalWordPlural
                                    "${formatMoney(totalSavedGoals, currencyId, compact = true)} ${t.home.goalsSavedLabel} ${savingsGoals.size} $goalWord"
                                }
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted
                                )
                            }
                            FluidSurface(
                                onClick = { onOpenGoal(null) },
                                shape = RoundedCornerShape(12.dp),
                                color = colors.accentTintBg,
                                border = BorderStroke(1.dp, colors.accentTintBorder),
                                modifier = Modifier.testTag("home_new_goal_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = colors.accentText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = t.home.newGoal,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.accentText
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (savingsGoals.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(colors.glassInset)
                                    .border(1.dp, colors.glassBorder, RoundedCornerShape(18.dp))
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Savings,
                                    contentDescription = null,
                                    tint = colors.accentText,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = t.home.noGoals,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textMuted
                                )
                                FluidOutlinedButton(onClick = { onOpenGoal(null) }) {
                                    Text(t.home.createFirstGoal)
                                }
                            }
                        } else {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(savingsGoals, key = { it.id }) { goal ->
                                    SavingsGoalCard(
                                        goal = goal,
                                        currencyId = currencyId,
                                        languageId = languageId,
                                        t = t,
                                        onClick = { onOpenGoal(goal) },
                                        modifier = Modifier.animateItem()
                                    )
                                }
                            }
                        }
                    }
                }

                // Cashflow Chart + Monthly Budget (Side-by-Side on Wide Screens, Stacked on Compact)
                item(key = "home_cashflow_budget") {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            HomeCashflowCard(
                                monthlySeries = monthlySeries,
                                currencyId = currencyId,
                                languageId = languageId,
                                t = t,
                                onViewStats = { onNavigateTab(NavTab.STATISTICS) },
                                onSelectMonth = onInspectMonthInTransactions,
                                modifier = Modifier.weight(1f)
                            )
                            HomeBudgetOverviewCard(
                                totalSpent = budgetProgress.totalSpent,
                                totalLimit = budgetProgress.totalLimit,
                                totalRemaining = budgetProgress.totalRemaining,
                                overallPercentage = budgetProgress.overallPercentage,
                                overallStatus = budgetProgress.overallStatus,
                                dailyAmount = dailyPace.dailyAmount,
                                showDailyPace = dailyPace.isCurrentOrFuture,
                                currencyId = currencyId,
                                t = t,
                                onManageBudget = { onNavigateTab(NavTab.BUDGET) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            HomeCashflowCard(
                                monthlySeries = monthlySeries,
                                currencyId = currencyId,
                                languageId = languageId,
                                t = t,
                                onViewStats = { onNavigateTab(NavTab.STATISTICS) },
                                onSelectMonth = onInspectMonthInTransactions,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HomeBudgetOverviewCard(
                                totalSpent = budgetProgress.totalSpent,
                                totalLimit = budgetProgress.totalLimit,
                                totalRemaining = budgetProgress.totalRemaining,
                                overallPercentage = budgetProgress.overallPercentage,
                                overallStatus = budgetProgress.overallStatus,
                                dailyAmount = dailyPace.dailyAmount,
                                showDailyPace = dailyPace.isCurrentOrFuture,
                                currencyId = currencyId,
                                t = t,
                                onManageBudget = { onNavigateTab(NavTab.BUDGET) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Recent Activity Card
                item(key = "home_recent_activity") {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = t.home.recentActivity,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                            val viewAllInteraction = remember { MutableInteractionSource() }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fluidPressScale(viewAllInteraction, pressedScale = 0.94f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(interactionSource = viewAllInteraction, indication = androidx.compose.material3.ripple()) {
                                        onNavigateTab(NavTab.TRANSACTIONS)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = t.home.viewAll,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.accentText
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = colors.accentText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (recentTransactions.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(colors.glassInset)
                                    .border(1.dp, colors.glassBorder, RoundedCornerShape(18.dp))
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "${t.home.noTransactionsMonth} ${formatMonthLabel(activeMonth, false, languageId)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textMuted
                                )
                                FluidOutlinedButton(onClick = { onAddTransaction(TransactionType.EXPENSE) }) {
                                    Text(t.home.addFirstTransaction)
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                recentTransactions.forEach { tx ->
                                    key(tx.id) {
                                        TransactionRow(
                                            tx = tx,
                                            customCategories = customCategories,
                                            currencyId = currencyId,
                                            languageId = languageId,
                                            onClick = { onEditTransaction(tx) },
                                            onPreviewImage = onPreviewImage
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "home_bottom_spacer") { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun MiniStatTile(
    label: String,
    amount: Long,
    currencyId: CurrencyId,
    valueColor: Color,
    modifier: Modifier = Modifier,
    showSign: Boolean = false
) {
    val colors = MoneyTrackThemeTokens.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.glassSurface.copy(alpha = 0.65f))
            .border(1.dp, colors.glassBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        AnimatedMoneyText(
            targetAmount = amount,
            currencyId = currencyId,
            showSign = showSign,
            compact = true,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = valueColor
        )
    }
}

@Composable
private fun SavingsGoalCard(
    goal: SavingsGoal,
    currencyId: CurrencyId,
    languageId: LanguageId,
    t: UITranslations,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MoneyTrackThemeTokens.colors
    val progress = remember(goal) { calculateGoalProgress(goal) }
    val animProgress by animateFloatAsState(
        targetValue = (progress.percentage / 100f).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "goalCardProgress"
    )
    val palette = CATEGORY_COLOR_PALETTE[goal.colorId]?.accentHex ?: colors.accent

    FluidSurface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = colors.glassInset,
        border = BorderStroke(1.dp, colors.glassHighlightBorder.copy(alpha = 0.45f)),
        modifier = modifier.width(236.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    CategoryIconBadge(
                        iconOverride = goal.iconId,
                        colorOverride = goal.colorId,
                        size = 34.dp
                    )
                    Column {
                        Text(
                            text = goal.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val td = goal.targetDate
                        if (!td.isNullOrBlank()) {
                            Text(
                                text = "${t.home.byDatePrefix} ${formatDisplayDate(td, languageId)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = palette.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (progress.isCompleted) t.home.completed else t.home.topUp,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LinearProgressIndicator(
                    progress = { animProgress },
                    color = palette,
                    trackColor = colors.divider,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatMoney(goal.savedAmount, currencyId, compact = true),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "${progress.percentage}% • ${formatMoney(goal.targetAmount, currencyId, compact = true)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = colors.textMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeCashflowCard(
    monthlySeries: List<com.example.model.MonthlyChartPoint>,
    currencyId: CurrencyId,
    languageId: LanguageId,
    t: UITranslations,
    onViewStats: () -> Unit,
    onSelectMonth: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MoneyTrackThemeTokens.colors
    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = t.home.incomeVsExpenses,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = t.home.cashflowTrend,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )
            }
            val statsLinkInteraction = remember { MutableInteractionSource() }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fluidPressScale(statsLinkInteraction, pressedScale = 0.94f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = statsLinkInteraction,
                        indication = androidx.compose.material3.ripple(),
                        onClick = onViewStats
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = t.home.statistics,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.accentText
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.accentText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        IncomeExpenseChart(
            data = monthlySeries,
            currencyId = currencyId,
            languageId = languageId,
            incomeLabel = t.home.income,
            expenseLabel = t.home.expenses,
            tapHint = t.home.tapMonthHint,
            compact = true,
            onSelectMonth = onSelectMonth
        )
    }
}

@Composable
private fun HomeBudgetOverviewCard(
    totalSpent: Long,
    totalLimit: Long,
    totalRemaining: Long,
    overallPercentage: Int,
    overallStatus: BudgetHealthStatus,
    dailyAmount: Double,
    showDailyPace: Boolean,
    currencyId: CurrencyId,
    t: UITranslations,
    onManageBudget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MoneyTrackThemeTokens.colors
    val statusColor = when (overallStatus) {
        BudgetHealthStatus.OK -> colors.income
        BudgetHealthStatus.NEAR -> colors.warning
        BudgetHealthStatus.OVER -> colors.expense
    }
    val statusText = when (overallStatus) {
        BudgetHealthStatus.OK -> t.budgetStatus.onTrack
        BudgetHealthStatus.NEAR -> t.budgetStatus.nearLimit
        BudgetHealthStatus.OVER -> t.budgetStatus.overBudget
    }

    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = t.home.monthlyBudget,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor
                )
            }
            val manageLinkInteraction = remember { MutableInteractionSource() }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fluidPressScale(manageLinkInteraction, pressedScale = 0.94f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = manageLinkInteraction,
                        indication = androidx.compose.material3.ripple(),
                        onClick = onManageBudget
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = t.home.manage,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.accentText
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.accentText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = formatMoney(totalSpent, currencyId),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary
            )
            Text(
                text = "${t.home.of} ${formatMoney(totalLimit, currencyId, compact = true)}",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = colors.textMuted
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val animOverall by animateFloatAsState(
            targetValue = (overallPercentage / 100f).coerceIn(0f, 1f),
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "homeBudgetProgress"
        )
        LinearProgressIndicator(
            progress = { animOverall },
            color = statusColor,
            trackColor = colors.divider,
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(999.dp))
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (totalRemaining >= 0) {
                    "${formatMoney(totalRemaining, currencyId)} ${t.home.left}"
                } else {
                    "${formatMoney(-totalRemaining, currencyId)} ${t.home.over}"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = if (totalRemaining >= 0) colors.textSecondary else colors.expense
            )
            Text(
                text = "$overallPercentage%",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = colors.textMuted
            )
        }

        if (showDailyPace && totalRemaining > 0L) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.glassInset,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = t.home.dailyPace,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textMuted
                    )
                    Text(
                        text = "${formatMoney(dailyAmount.roundToLong(), currencyId, compact = true)}${t.home.perDayLeft}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colors.accentText
                    )
                }
            }
        }
    }
}
