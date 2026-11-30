package com.example.model

import kotlinx.serialization.Serializable

enum class TransactionType(val value: String) {
    EXPENSE("expense"),
    INCOME("income");

    companion object {
        fun fromValue(raw: String?): TransactionType =
            if (raw == "income") INCOME else EXPENSE
    }
}

enum class ColorMode(val value: String) {
    DARK("dark"),
    LIGHT("light");

    companion object {
        fun fromValue(raw: String?): ColorMode =
            if (raw == "light") LIGHT else DARK
    }
}

enum class ThemeId(val value: String) {
    EMERALD("emerald"),
    OCEAN("ocean"),
    INDIGO("indigo"),
    VIOLET("violet"),
    AMBER("amber"),
    ROSE("rose");

    companion object {
        fun fromValue(raw: String?): ThemeId =
            entries.firstOrNull { it.value == raw } ?: EMERALD
    }
}

enum class FontSizeId(val value: String) {
    SMALL("small"),
    MEDIUM("medium"),
    LARGE("large"),
    XLARGE("xlarge");

    companion object {
        fun fromValue(raw: String?): FontSizeId =
            entries.firstOrNull { it.value == raw } ?: MEDIUM
    }
}

enum class FontWeightId(val value: String) {
    LIGHT("light"),
    REGULAR("regular"),
    MEDIUM("medium"),
    BOLD("bold");

    companion object {
        fun fromValue(raw: String?): FontWeightId =
            entries.firstOrNull { it.value == raw } ?: REGULAR
    }
}

enum class CurrencyId(val value: String) {
    IDR("IDR"),
    USD("USD"),
    EUR("EUR"),
    GBP("GBP"),
    SGD("SGD"),
    MYR("MYR"),
    JPY("JPY"),
    AUD("AUD");

    companion object {
        fun fromValue(raw: String?): CurrencyId =
            entries.firstOrNull { it.value == raw } ?: IDR
    }
}

enum class LanguageId(val value: String) {
    EN("en"),
    ID("id"),
    MS("ms"),
    JA("ja"),
    ES("es"),
    FR("fr");

    companion object {
        fun fromValue(raw: String?): LanguageId =
            entries.firstOrNull { it.value == raw } ?: EN
    }
}

enum class CategoryIconId(val value: String) {
    UTENSILS("utensils"),
    CAR("car"),
    SHOPPING("shopping"),
    RECEIPT("receipt"),
    WALLET("wallet"),
    BRIEFCASE("briefcase"),
    LAYERS("layers"),
    COFFEE("coffee"),
    HEART("heart"),
    HOME("home"),
    GRAD("grad"),
    GAMEPAD("gamepad"),
    PLANE("plane"),
    GIFT("gift"),
    TRENDING("trending"),
    SPARKLES("sparkles"),
    DUMBBELL("dumbbell"),
    MUSIC("music"),
    PAW("paw"),
    PIGGY("piggy"),

    // Food & Drink items
    PIZZA("pizza"),
    BURGER("burger"),
    BAKERY("bakery"),
    ICECREAM("icecream"),
    RAMEN("ramen"),
    CAKE("cake"),
    COCKTAIL("cocktail"),
    WINE("wine"),
    GROCERY("grocery"),
    TAKEOUT("takeout"),
    TEA("tea"),
    BENTO("bento"),
    COOKIE("cookie"),
    RICE("rice"),
    FASTFOOD("fastfood"),
    FRIDGE("fridge"),
    BLENDER("blender"),
    EGG("egg"),
    SOUP("soup"),

    // Transport & Vehicle items
    FUEL("fuel"),
    EV_CHARGE("ev_charge"),
    BIKE("bike"),
    MOTORCYCLE("motorcycle"),
    BUS("bus"),
    TRAIN("train"),
    SUBWAY("subway"),
    TAXI("taxi"),
    PARKING("parking"),
    CAR_WASH("car_wash"),
    BOAT("boat"),
    SCOOTER("scooter"),
    CAR_REPAIR("car_repair"),
    TIRE("tire"),
    COMMUTE("commute"),

    // Home, Utilities & Living items
    APARTMENT("apartment"),
    ELECTRICITY("electricity"),
    WATER("water"),
    WIFI("wifi"),
    LIGHTBULB("lightbulb"),
    AC("ac"),
    BED("bed"),
    CHAIR("chair"),
    LAUNDRY("laundry"),
    CLEANING("cleaning"),
    TOOLS("tools"),
    KEY("key"),
    SOFA("sofa"),
    YARD("yard"),
    TRASH("trash"),

    // Tech, Gadgets & Subscriptions
    PHONE("phone"),
    LAPTOP("laptop"),
    DESKTOP("desktop"),
    HEADPHONES("headphones"),
    WATCH("watch"),
    CAMERA("camera"),
    TV("tv"),
    SPEAKER("speaker"),
    CLOUD("cloud"),
    KEYBOARD("keyboard"),
    MOUSE("mouse"),
    ROUTER("router"),
    CHARGER("charger"),
    PRINTER("printer"),
    SUBSCRIPTIONS("subscriptions"),

    // Shopping, Fashion & Personal items
    CART("cart"),
    CLOTHES("clothes"),
    DIAMOND("diamond"),
    BACKPACK("backpack"),
    LUGGAGE("luggage"),
    STORE("store"),
    PRICE_TAG("price_tag"),
    COUPON("coupon"),
    HAIRCUT("haircut"),
    TAILOR("tailor"),
    UMBRELLA("umbrella"),
    MALL("mall"),
    COSMETICS("cosmetics"),
    FASHION("fashion"),

    // Health, Wellness & Family
    MEDICINE("medicine"),
    CLINIC("clinic"),
    FIRST_AID("first_aid"),
    RUNNING("running"),
    SPA("spa"),
    BABY("baby"),
    STROLLER("stroller"),
    FAMILY("family"),
    THERMOMETER("thermometer"),
    EYE_CARE("eye_care"),
    VACCINE("vaccine"),
    YOGA("yoga"),
    CARDIO("cardio"),

    // Fun, Hobbies, Education & Travel
    MOVIE("movie"),
    BOOK("book"),
    HOTEL("hotel"),
    BEACH("beach"),
    NATURE("nature"),
    TICKET("ticket"),
    ART("art"),
    PIANO("piano"),
    SOCCER("soccer"),
    HIKING("hiking"),
    FILM("film"),
    TOYS("toys"),
    PARTY("party"),
    COMPASS("compass"),

    // Work, Finance & Documents
    BANK("bank"),
    CARD("card"),
    CASH("cash"),
    COIN("coin"),
    INVOICE("invoice"),
    INSURANCE("insurance"),
    CHARITY("charity"),
    AWARD("award"),
    CONTRACT("contract"),
    TAX("tax"),
    QR_PAY("qr_pay"),
    DIVIDEND("dividend");

    companion object {
        fun fromValue(raw: String?): CategoryIconId =
            entries.firstOrNull { it.value == raw } ?: LAYERS
    }
}

enum class CategoryColorId(val value: String) {
    EMERALD("emerald"),
    SKY("sky"),
    VIOLET("violet"),
    AMBER("amber"),
    ROSE("rose"),
    TEAL("teal"),
    INDIGO("indigo"),
    ORANGE("orange"),
    PINK("pink"),
    SLATE("slate");

    companion object {
        fun fromValue(raw: String?): CategoryColorId =
            entries.firstOrNull { it.value == raw } ?: EMERALD
    }
}

enum class NavTab {
    HOME,
    TRANSACTIONS,
    BUDGET,
    STATISTICS
}

enum class CustomizeTab {
    THEMES,
    FONTS,
    REGION,
    TAGS
}

enum class BudgetHealthStatus {
    OK,
    NEAR,
    OVER
}

@Serializable
data class CustomCategory(
    val id: String,
    val name: String,
    val type: String, // "expense" or "income"
    val icon: String,
    val color: String,
    val createdAt: Long
) {
    val transactionType: TransactionType
        get() = TransactionType.fromValue(type)

    val iconId: CategoryIconId
        get() = CategoryIconId.fromValue(icon)

    val colorId: CategoryColorId
        get() = CategoryColorId.fromValue(color)
}

@Serializable
data class SavingsGoal(
    val id: String,
    val name: String,
    val targetAmount: Long,
    val savedAmount: Long,
    val targetDate: String? = null,
    val icon: String = "piggy",
    val color: String = "emerald",
    val createdAt: Long = System.currentTimeMillis()
) {
    val iconId: CategoryIconId
        get() = CategoryIconId.fromValue(icon)

    val colorId: CategoryColorId
        get() = CategoryColorId.fromValue(color)
}

@Serializable
data class Transaction(
    val id: String,
    val type: String, // "expense" or "income"
    val amount: Long,
    val category: String,
    val description: String,
    val date: String, // YYYY-MM-DD
    val createdAt: Long,
    val updatedByUid: String? = null,
    val imageData: String? = null
) {
    val transactionType: TransactionType
        get() = TransactionType.fromValue(type)
}

typealias BudgetMap = Map<String, Long>

data class TransactionFilters(
    val search: String = "",
    val type: String = "all", // "all", "expense", "income"
    val category: String = "all",
    val month: String = "all" // "all" or YYYY-MM
)

data class DashboardSummary(
    val totalBalance: Long,
    val monthlyIncome: Long,
    val monthlyExpenses: Long,
    val monthlySavings: Long,
    val savingsRate: Int
)

data class CategoryBudgetStatus(
    val category: String,
    val limit: Long,
    val spent: Long,
    val remaining: Long,
    val percentage: Int,
    val status: BudgetHealthStatus,
    val isCustom: Boolean
)

data class BudgetProgressSummary(
    val categories: List<CategoryBudgetStatus>,
    val deletedCategories: List<String>,
    val totalLimit: Long,
    val totalSpent: Long,
    val totalRemaining: Long,
    val overallPercentage: Int,
    val overallStatus: BudgetHealthStatus
)

data class DailyBudgetAllowance(
    val dailyAmount: Double,
    val daysRemaining: Int,
    val isCurrentOrFuture: Boolean
)

data class MonthlyChartPoint(
    val monthKey: String,
    val label: String,
    val income: Long,
    val expense: Long,
    val savings: Long
)

data class CategoryBreakdownItem(
    val category: String,
    val amount: Long,
    val count: Int,
    val percentage: Int
)

data class GoalProgress(
    val percentage: Int,
    val remaining: Long,
    val isCompleted: Boolean
)

data class CloudUserProfile(
    val uid: String,
    val displayName: String,
    val email: String,
    val activeLedgerId: String,
    val personalLedgerId: String,
    val photoData: String? = null
)

data class SharedLedger(
    val id: String,
    val name: String,
    val ownerId: String,
    val inviteCode: String,
    val memberUids: List<String>,
    val memberProfiles: Map<String, String>,
    val memberAvatars: Map<String, String>,
    val familyAvatar: String? = null,
    val activeMonths: List<String>,
    val budgetsByMonth: Map<String, BudgetMap>,
    val customCategories: Map<String, CustomCategory>,
    val savingsGoals: Map<String, SavingsGoal>
)

@Serializable
data class BackupPayload(
    val app: String = "GoBook",
    val exportedAt: String = "",
    val transactions: List<Transaction> = emptyList(),
    val budgetsByMonth: Map<String, Map<String, Long>> = emptyMap(),
    val customCategories: List<CustomCategory>? = null,
    val savingsGoals: List<SavingsGoal>? = null
)

data class AppPreferences(
    val themeId: ThemeId = ThemeId.EMERALD,
    val colorMode: ColorMode = ColorMode.DARK,
    val fontSize: FontSizeId = FontSizeId.MEDIUM,
    val fontWeight: FontWeightId = FontWeightId.REGULAR,
    val currencyId: CurrencyId = CurrencyId.IDR,
    val languageId: LanguageId = LanguageId.EN,
    val localPersonalAvatar: String = "preset:p-emerald",
    val localFamilyAvatar: String = "preset:f-home"
)

data class LedgerDashboardData(
    val profile: CloudUserProfile,
    val ledger: SharedLedger,
    val transactions: List<Transaction>
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
