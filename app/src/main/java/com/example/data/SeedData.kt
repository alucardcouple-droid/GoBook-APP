package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.BudgetMap
import com.example.model.CategoryColorId
import com.example.model.CategoryIconId
import com.example.model.CustomCategory
import com.example.model.SavingsGoal
import com.example.model.Transaction
import com.example.model.TransactionType

val EXPENSE_CATEGORIES = listOf("Food", "Transport", "Shopping", "Bills", "Other")
val INCOME_CATEGORIES = listOf("Salary", "Business", "Other")
val ALL_CATEGORIES = listOf("Food", "Transport", "Shopping", "Bills", "Salary", "Business", "Other")

data class CategoryColorSpec(
    val id: CategoryColorId,
    val label: String,
    val accentHex: Color
)

data class CategoryMeta(
    val id: String,
    val label: String,
    val accentColor: Color,
    val icon: CategoryIconId,
    val isCustom: Boolean = false
)

val CATEGORY_COLOR_PALETTE: Map<CategoryColorId, CategoryColorSpec> = mapOf(
    CategoryColorId.EMERALD to CategoryColorSpec(CategoryColorId.EMERALD, "Emerald", Color(0xFF10B981)),
    CategoryColorId.SKY to CategoryColorSpec(CategoryColorId.SKY, "Sky", Color(0xFF38BDF8)),
    CategoryColorId.VIOLET to CategoryColorSpec(CategoryColorId.VIOLET, "Violet", Color(0xFFA78BFA)),
    CategoryColorId.AMBER to CategoryColorSpec(CategoryColorId.AMBER, "Amber", Color(0xFFF59E0B)),
    CategoryColorId.ROSE to CategoryColorSpec(CategoryColorId.ROSE, "Rose", Color(0xFFFB7185)),
    CategoryColorId.TEAL to CategoryColorSpec(CategoryColorId.TEAL, "Teal", Color(0xFF2DD4BF)),
    CategoryColorId.INDIGO to CategoryColorSpec(CategoryColorId.INDIGO, "Indigo", Color(0xFF818CF8)),
    CategoryColorId.ORANGE to CategoryColorSpec(CategoryColorId.ORANGE, "Orange", Color(0xFFFB923C)),
    CategoryColorId.PINK to CategoryColorSpec(CategoryColorId.PINK, "Pink", Color(0xFFF472B6)),
    CategoryColorId.SLATE to CategoryColorSpec(CategoryColorId.SLATE, "Slate", Color(0xFF94A3B8))
)

data class CustomIconOption(val id: CategoryIconId, val label: String)

val CUSTOM_ICON_OPTIONS = listOf(
    CustomIconOption(CategoryIconId.COFFEE, "Coffee"),
    CustomIconOption(CategoryIconId.HEART, "Health"),
    CustomIconOption(CategoryIconId.HOME, "Home"),
    CustomIconOption(CategoryIconId.GRAD, "Study"),
    CustomIconOption(CategoryIconId.GAMEPAD, "Fun"),
    CustomIconOption(CategoryIconId.PLANE, "Travel"),
    CustomIconOption(CategoryIconId.GIFT, "Gift"),
    CustomIconOption(CategoryIconId.TRENDING, "Invest"),
    CustomIconOption(CategoryIconId.SPARKLES, "Self"),
    CustomIconOption(CategoryIconId.DUMBBELL, "Fitness"),
    CustomIconOption(CategoryIconId.MUSIC, "Music"),
    CustomIconOption(CategoryIconId.PAW, "Pets"),
    CustomIconOption(CategoryIconId.PIGGY, "Savings")
)

val BUILTIN_CATEGORY_META: Map<String, CategoryMeta> = mapOf(
    "Food" to CategoryMeta("Food", "Food", Color(0xFF10B981), CategoryIconId.UTENSILS),
    "Transport" to CategoryMeta("Transport", "Transport", Color(0xFF38BDF8), CategoryIconId.CAR),
    "Shopping" to CategoryMeta("Shopping", "Shopping", Color(0xFFA78BFA), CategoryIconId.SHOPPING),
    "Bills" to CategoryMeta("Bills", "Bills", Color(0xFFF59E0B), CategoryIconId.RECEIPT),
    "Salary" to CategoryMeta("Salary", "Salary", Color(0xFF34D399), CategoryIconId.WALLET),
    "Business" to CategoryMeta("Business", "Business", Color(0xFF2DD4BF), CategoryIconId.BRIEFCASE),
    "Other" to CategoryMeta("Other", "Other", Color(0xFF94A3B8), CategoryIconId.LAYERS)
)

fun resolveCategoryMeta(
    category: String,
    customCategories: List<CustomCategory> = emptyList()
): CategoryMeta {
    BUILTIN_CATEGORY_META[category]?.let { return it }
    val custom = customCategories.firstOrNull { it.name == category }
    if (custom != null) {
        val colorSpec = CATEGORY_COLOR_PALETTE[custom.colorId]
            ?: CATEGORY_COLOR_PALETTE.getValue(CategoryColorId.EMERALD)
        return CategoryMeta(
            id = custom.name,
            label = custom.name,
            accentColor = colorSpec.accentHex,
            icon = custom.iconId,
            isCustom = true
        )
    }
    return CategoryMeta(
        id = category,
        label = category,
        accentColor = Color(0xFF94A3B8),
        icon = CategoryIconId.LAYERS
    )
}

fun getCategoriesForType(
    type: TransactionType,
    customCategories: List<CustomCategory> = emptyList()
): List<String> {
    val base = if (type == TransactionType.EXPENSE) EXPENSE_CATEGORIES else INCOME_CATEGORIES
    val customNames = customCategories
        .filter { it.transactionType == type }
        .map { it.name }
        .filter { name -> !base.contains(name) }
    return base + customNames
}

fun getAllFilterCategories(customCategories: List<CustomCategory> = emptyList()): List<String> {
    val seen = ALL_CATEGORIES.toMutableSet()
    val extras = mutableListOf<String>()
    for (cat in customCategories) {
        if (seen.add(cat.name)) {
            extras.add(cat.name)
        }
    }
    return ALL_CATEGORIES + extras
}

val DEFAULT_BUDGETS: BudgetMap = mapOf(
    "Food" to 2_500_000L,
    "Transport" to 1_000_000L,
    "Shopping" to 1_500_000L,
    "Bills" to 2_000_000L,
    "Other" to 750_000L
)

val SEED_SAVINGS_GOALS = listOf(
    SavingsGoal(
        id = "goal-emergency-fund",
        name = "Emergency Fund",
        targetAmount = 25_000_000L,
        savedAmount = 14_500_000L,
        targetDate = "2027-06-30",
        icon = "piggy",
        color = "emerald",
        createdAt = 1793491200000L
    ),
    SavingsGoal(
        id = "goal-family-trip",
        name = "Family Holiday",
        targetAmount = 10_000_000L,
        savedAmount = 4_250_000L,
        targetDate = "2027-04-15",
        icon = "plane",
        color = "sky",
        createdAt = 1793577600000L
    )
)

val SEED_TRANSACTIONS = listOf(
    Transaction("tx-202611-1", "income", 11_500_000L, "Salary", "Monthly Net Salary", "2026-11-01", 1793491200000L),
    Transaction("tx-202611-2", "expense", 1_450_000L, "Bills", "PLN Electricity & Fiber Internet", "2026-11-03", 1793664000000L),
    Transaction("tx-202611-3", "expense", 685_000L, "Food", "Weekly Groceries Grand Lucky", "2026-11-06", 1793923200000L),
    Transaction("tx-202611-4", "expense", 240_000L, "Transport", "MRT Card Top-up & GoRide", "2026-11-09", 1794182400000L),
    Transaction("tx-202611-5", "income", 2_750_000L, "Business", "Product Design Consulting", "2026-11-12", 1794441600000L),
    Transaction("tx-202611-6", "expense", 920_000L, "Shopping", "Running Shoes & Workout Socks", "2026-11-15", 1794700800000L),
    Transaction("tx-202611-7", "expense", 540_000L, "Food", "Dinner at Senopati & Coffee", "2026-11-19", 1795046400000L),
    Transaction("tx-202611-8", "expense", 325_000L, "Bills", "Mobile Postpaid & Cloud Storage", "2026-11-22", 1795305600000L),
    Transaction("tx-202611-9", "expense", 410_000L, "Transport", "Fuel Shell V-Power & Toll", "2026-11-25", 1795564800000L),
    Transaction("tx-202611-10", "expense", 485_000L, "Food", "Fresh Produce & Kopi Susu", "2026-11-28", 1795824000000L),
    Transaction("tx-202611-11", "expense", 290_000L, "Other", "Pharmacy Vitamins & Skincare", "2026-11-29", 1795910400000L),
    Transaction("tx-202610-1", "income", 11_500_000L, "Salary", "Monthly Net Salary", "2026-10-01", 1790812800000L),
    Transaction("tx-202610-2", "income", 1_800_000L, "Business", "Landing Page Audit", "2026-10-14", 1791936000000L),
    Transaction("tx-202610-3", "expense", 1_750_000L, "Bills", "Electricity, Water & Internet", "2026-10-04", 1791072000000L),
    Transaction("tx-202610-4", "expense", 2_180_000L, "Food", "Groceries & Dining Out", "2026-10-18", 1792281600000L),
    Transaction("tx-202610-5", "expense", 1_350_000L, "Shopping", "Mechanical Keyboard Keycaps", "2026-10-21", 1792540800000L),
    Transaction("tx-202610-6", "expense", 790_000L, "Transport", "Commuter & Fuel", "2026-10-27", 1793059200000L),
    Transaction("tx-202609-1", "income", 11_500_000L, "Salary", "Monthly Net Salary", "2026-09-01", 1788220800000L),
    Transaction("tx-202609-2", "expense", 1_690_000L, "Bills", "Utilities & Broadband", "2026-09-05", 1788566400000L),
    Transaction("tx-202609-3", "expense", 2_350_000L, "Food", "Monthly Meal Prep & Cafes", "2026-09-16", 1789516800000L),
    Transaction("tx-202609-4", "expense", 1_100_000L, "Shopping", "Home Office Desk Lamp", "2026-09-20", 1789862400000L),
    Transaction("tx-202609-5", "expense", 820_000L, "Transport", "Fuel & Airport Shuttle", "2026-09-26", 1790380800000L),
    Transaction("tx-202608-1", "income", 11_000_000L, "Salary", "Monthly Net Salary", "2026-08-01", 1785542400000L),
    Transaction("tx-202608-2", "income", 3_200_000L, "Business", "Mobile App Prototype", "2026-08-15", 1786752000000L),
    Transaction("tx-202608-3", "expense", 1_720_000L, "Bills", "Electricity & Apartment Dues", "2026-08-04", 1785801600000L),
    Transaction("tx-202608-4", "expense", 2_450_000L, "Food", "Groceries & Family Lunch", "2026-08-19", 1787097600000L),
    Transaction("tx-202608-5", "expense", 950_000L, "Transport", "Car Service & Fuel", "2026-08-24", 1787529600000L)
)
