package com.example.util

import com.example.data.ALL_CATEGORIES
import com.example.data.EXPENSE_CATEGORIES
import com.example.model.BudgetHealthStatus
import com.example.model.BudgetMap
import com.example.model.BudgetProgressSummary
import com.example.model.CategoryBreakdownItem
import com.example.model.CategoryBudgetStatus
import com.example.model.CurrencyId
import com.example.model.CustomCategory
import com.example.model.DailyBudgetAllowance
import com.example.model.DashboardSummary
import com.example.model.GoalProgress
import com.example.model.LanguageId
import com.example.model.MonthlyChartPoint
import com.example.model.SavingsGoal
import com.example.model.Transaction
import com.example.model.TransactionFilters
import com.example.model.TransactionType
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private val ISO_DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
val MONTH_KEY_REGEX = Regex("^\\d{4}-\\d{2}$")

fun getTodayIso(): String = LocalDate.now().toString()

fun getCurrentMonthKey(): String = getTodayIso().substring(0, 7)

fun getMonthKey(isoDate: String): String =
    if (isoDate.length >= 7) isoDate.substring(0, 7) else isoDate

fun formatMonthLabel(monthKey: String, short: Boolean = false, lang: LanguageId = LanguageId.EN): String =
    formatLocalizedMonthLabel(monthKey, lang, short)

fun formatDisplayDate(isoDate: String, lang: LanguageId = LanguageId.EN): String =
    formatLocalizedDisplayDate(isoDate, lang)

fun shiftMonthKey(monthKey: String, deltaMonths: Int): String = runCatching {
    YearMonth.parse(monthKey).plusMonths(deltaMonths.toLong()).toString()
}.getOrDefault(monthKey)

fun getAvailableMonths(transactions: List<Transaction>, activeMonth: String): List<String> {
    val set = linkedSetOf(activeMonth)
    for (tx in transactions) {
        val mKey = getMonthKey(tx.date)
        if (MONTH_KEY_REGEX.matches(mKey)) {
            set.add(mKey)
        }
    }
    return set.sortedDescending()
}

fun calculateDashboardSummary(
    transactions: List<Transaction>,
    monthKey: String
): DashboardSummary {
    var totalBalance = 0L
    var monthlyIncome = 0L
    var monthlyExpenses = 0L

    for (tx in transactions) {
        if (tx.transactionType == TransactionType.INCOME) {
            totalBalance += tx.amount
        } else {
            totalBalance -= tx.amount
        }

        if (getMonthKey(tx.date) == monthKey) {
            if (tx.transactionType == TransactionType.INCOME) {
                monthlyIncome += tx.amount
            } else {
                monthlyExpenses += tx.amount
            }
        }
    }

    val monthlySavings = monthlyIncome - monthlyExpenses
    val savingsRate = if (monthlyIncome > 0L) {
        ((monthlySavings.toDouble() / monthlyIncome.toDouble()) * 100.0).roundToInt()
    } else {
        0
    }

    return DashboardSummary(
        totalBalance = totalBalance,
        monthlyIncome = monthlyIncome,
        monthlyExpenses = monthlyExpenses,
        monthlySavings = monthlySavings,
        savingsRate = savingsRate
    )
}

fun filterTransactions(
    transactions: List<Transaction>,
    filters: TransactionFilters
): List<Transaction> {
    val query = filters.search.trim().lowercase()

    return transactions
        .filter { tx ->
            if (filters.month != "all" && getMonthKey(tx.date) != filters.month) {
                return@filter false
            }
            if (filters.type != "all" && tx.type != filters.type) {
                return@filter false
            }
            if (filters.category != "all" && tx.category != filters.category) {
                return@filter false
            }
            if (query.isNotEmpty()) {
                val hay = "${tx.description} ${tx.category}".lowercase()
                if (!hay.contains(query)) return@filter false
            }
            true
        }
        .sortedWith(compareByDescending<Transaction> { it.date }.thenByDescending { it.createdAt })
}

fun calculateBudgetProgress(
    transactions: List<Transaction>,
    budgets: BudgetMap,
    monthKey: String,
    customCategories: List<CustomCategory> = emptyList(),
    currency: CurrencyId = CurrencyId.IDR
): BudgetProgressSummary {
    val customExpenseNames = customCategories
        .filter { it.transactionType == TransactionType.EXPENSE }
        .map { it.name }
        .filter { !EXPENSE_CATEGORIES.contains(it) }

    val allExpenseCategories = EXPENSE_CATEGORIES + customExpenseNames
    val expenseSet = allExpenseCategories.toSet()

    val activeExpenseCategories = allExpenseCategories.filter { category ->
        val b = budgets[category]
        b == null || b >= 0L
    }
    val deletedCategories = allExpenseCategories.filter { category ->
        val b = budgets[category]
        b != null && b < 0L
    }

    val spentByCategory = activeExpenseCategories.associateWith { 0L }.toMutableMap()
    for (tx in transactions) {
        if (tx.transactionType == TransactionType.EXPENSE && getMonthKey(tx.date) == monthKey) {
            val key = if (expenseSet.contains(tx.category)) tx.category else "Other"
            if (spentByCategory.containsKey(key)) {
                spentByCategory[key] = (spentByCategory[key] ?: 0L) + tx.amount
            }
        }
    }

    val defaultCustomBudget = getCurrencyConfig(currency).defaultCustomBudget

    val categories = activeExpenseCategories.map { category ->
        val isCustom = !EXPENSE_CATEGORIES.contains(category)
        val defaultLimit = if (isCustom) defaultCustomBudget else 0L
        val limit = max(0L, budgets[category] ?: defaultLimit)
        val spent = spentByCategory[category] ?: 0L
        val remaining = limit - spent
        val percentage = when {
            limit > 0L -> ((spent.toDouble() / limit.toDouble()) * 100.0).roundToInt()
            spent > 0L -> 100
            else -> 0
        }
        val status = when {
            spent > limit && !(limit == 0L && spent == 0L) -> BudgetHealthStatus.OVER
            percentage >= 80 -> BudgetHealthStatus.NEAR
            else -> BudgetHealthStatus.OK
        }
        CategoryBudgetStatus(
            category = category,
            limit = limit,
            spent = spent,
            remaining = remaining,
            percentage = percentage,
            status = status,
            isCustom = isCustom
        )
    }

    val totalLimit = categories.sumOf { it.limit }
    val totalSpent = categories.sumOf { it.spent }
    val totalRemaining = totalLimit - totalSpent
    val overallPercentage = when {
        totalLimit > 0L -> ((totalSpent.toDouble() / totalLimit.toDouble()) * 100.0).roundToInt()
        totalSpent > 0L -> 100
        else -> 0
    }
    val overallStatus = when {
        totalSpent > totalLimit -> BudgetHealthStatus.OVER
        overallPercentage >= 80 -> BudgetHealthStatus.NEAR
        else -> BudgetHealthStatus.OK
    }

    return BudgetProgressSummary(
        categories = categories,
        deletedCategories = deletedCategories,
        totalLimit = totalLimit,
        totalSpent = totalSpent,
        totalRemaining = totalRemaining,
        overallPercentage = overallPercentage,
        overallStatus = overallStatus
    )
}

fun calculateDailyBudgetAllowance(
    remaining: Long,
    monthKey: String,
    referenceDate: LocalDate = LocalDate.now()
): DailyBudgetAllowance {
    val ym = runCatching { YearMonth.parse(monthKey) }.getOrNull()
        ?: return DailyBudgetAllowance(0.0, 0, false)
    val refYm = YearMonth.from(referenceDate)
    if (ym.isBefore(refYm)) {
        return DailyBudgetAllowance(0.0, 0, false)
    }
    val totalDays = ym.lengthOfMonth()
    val daysRemaining = if (ym == refYm) {
        max(1, totalDays - referenceDate.dayOfMonth + 1)
    } else {
        totalDays
    }
    val dailyAmount = if (remaining > 0L) remaining.toDouble() / daysRemaining.toDouble() else 0.0
    return DailyBudgetAllowance(
        dailyAmount = dailyAmount,
        daysRemaining = daysRemaining,
        isCurrentOrFuture = true
    )
}

fun calculateMonthlySeries(
    transactions: List<Transaction>,
    anchorMonth: String,
    count: Int = 6,
    lang: LanguageId = LanguageId.EN
): List<MonthlyChartPoint> {
    val monthKeys = (count - 1 downTo 0).map { shiftMonthKey(anchorMonth, -it) }
    val incomeMap = monthKeys.associateWith { 0L }.toMutableMap()
    val expenseMap = monthKeys.associateWith { 0L }.toMutableMap()

    for (tx in transactions) {
        val mKey = getMonthKey(tx.date)
        if (!incomeMap.containsKey(mKey)) continue
        if (tx.transactionType == TransactionType.INCOME) {
            incomeMap[mKey] = (incomeMap[mKey] ?: 0L) + tx.amount
        } else {
            expenseMap[mKey] = (expenseMap[mKey] ?: 0L) + tx.amount
        }
    }

    return monthKeys.map { mKey ->
        val inc = incomeMap[mKey] ?: 0L
        val exp = expenseMap[mKey] ?: 0L
        val shortLabel = formatMonthLabel(mKey, short = true, lang = lang).substringBefore(' ')
        MonthlyChartPoint(
            monthKey = mKey,
            label = shortLabel,
            income = inc,
            expense = exp,
            savings = inc - exp
        )
    }
}

fun calculateCategoryBreakdown(
    transactions: List<Transaction>,
    monthKey: String,
    type: TransactionType
): List<CategoryBreakdownItem> {
    val totals = linkedMapOf<String, Pair<Long, Int>>()
    var grandTotal = 0L

    for (tx in transactions) {
        if (tx.transactionType == type && getMonthKey(tx.date) == monthKey) {
            grandTotal += tx.amount
            val prev = totals[tx.category] ?: (0L to 0)
            totals[tx.category] = (prev.first + tx.amount) to (prev.second + 1)
        }
    }

    return totals.entries
        .map { (cat, pair) ->
            CategoryBreakdownItem(
                category = cat,
                amount = pair.first,
                count = pair.second,
                percentage = if (grandTotal > 0L) {
                    ((pair.first.toDouble() / grandTotal.toDouble()) * 100.0).roundToInt()
                } else {
                    0
                }
            )
        }
        .sortedByDescending { it.amount }
}

fun calculateGoalProgress(goal: SavingsGoal): GoalProgress {
    val target = max(1L, goal.targetAmount)
    val saved = max(0L, goal.savedAmount)
    val percentage = min(100, ((saved.toDouble() / target.toDouble()) * 100.0).roundToInt())
    val remaining = max(0L, target - saved)
    return GoalProgress(
        percentage = percentage,
        remaining = remaining,
        isCompleted = saved >= target
    )
}

fun createCsvExport(
    transactions: List<Transaction>,
    currency: CurrencyId = CurrencyId.IDR
): String {
    fun escapeCell(value: String): String =
        if (value.any { it == '"' || it == ',' || it == '\n' || it == '\r' }) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }

    val header = listOf("Date", "Type", "Category", "Description", "Amount (${currency.value})").joinToString(",")
    val rows = transactions.map { tx ->
        listOf(
            escapeCell(tx.date),
            escapeCell(tx.type),
            escapeCell(tx.category),
            escapeCell(tx.description),
            escapeCell(tx.amount.toString())
        ).joinToString(",")
    }
    return (listOf(header) + rows).joinToString("\n")
}

fun validateTransactionInput(
    amount: Long,
    description: String,
    date: String,
    lang: LanguageId = LanguageId.EN
): Map<String, String> {
    val t = getTranslations(lang)
    val errors = mutableMapOf<String, String>()
    if (amount <= 0L) {
        errors["amount"] = t.validation.amountPositive
    }
    if (description.trim().isEmpty()) {
        errors["description"] = t.validation.descriptionRequired
    }
    if (!ISO_DATE_REGEX.matches(date)) {
        errors["date"] = t.validation.dateInvalid
    }
    return errors
}

fun validateCustomCategoryInput(
    name: String,
    existingCustomCategories: List<CustomCategory>
): String? {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return "Enter a category name."
    if (trimmed.length > 24) return "Category name must be 24 characters or fewer."
    val normalized = trimmed.lowercase()
    if (ALL_CATEGORIES.any { it.lowercase() == normalized }) {
        return "\"$trimmed\" already exists as a default category."
    }
    if (existingCustomCategories.any { it.name.lowercase() == normalized }) {
        return "\"$trimmed\" already exists."
    }
    if (existingCustomCategories.size >= 24) {
        return "Maximum of 24 custom categories reached."
    }
    return null
}

fun validateSavingsGoalInput(
    name: String,
    targetAmount: Long,
    savedAmount: Long,
    lang: LanguageId = LanguageId.EN
): Map<String, String> {
    val t = getTranslations(lang)
    val errors = mutableMapOf<String, String>()
    val trimmed = name.trim()
    if (trimmed.isEmpty()) {
        errors["name"] = t.validation.goalNameRequired
    } else if (trimmed.length > 40) {
        errors["name"] = t.validation.goalNameTooLong
    }
    if (targetAmount <= 0L) {
        errors["targetAmount"] = t.validation.goalTargetPositive
    }
    if (savedAmount < 0L) {
        errors["savedAmount"] = t.validation.goalSavedNegative
    }
    return errors
}
