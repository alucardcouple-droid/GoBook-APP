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

enum class IconGroup(val label: String) {
    ALL("All"),
    FOOD("Food & Drink"),
    TRANSPORT("Transport"),
    HOME("Home & Bills"),
    TECH("Tech"),
    SHOPPING("Shopping"),
    HEALTH("Health & Family"),
    FUN("Fun & Travel"),
    FINANCE("Finance")
}

data class CustomIconOption(
    val id: CategoryIconId,
    val label: String,
    val group: IconGroup,
    val keywords: String = ""
)

val CUSTOM_ICON_OPTIONS = listOf(
    // Food & Drink
    CustomIconOption(CategoryIconId.COFFEE, "Coffee", IconGroup.FOOD, "cafe espresso latte drink"),
    CustomIconOption(CategoryIconId.TEA, "Tea", IconGroup.FOOD, "boba matcha beverage cup"),
    CustomIconOption(CategoryIconId.UTENSILS, "Dining", IconGroup.FOOD, "restaurant meal dinner"),
    CustomIconOption(CategoryIconId.PIZZA, "Pizza", IconGroup.FOOD, "slice italian"),
    CustomIconOption(CategoryIconId.BURGER, "Burger", IconGroup.FOOD, "lunch sandwich"),
    CustomIconOption(CategoryIconId.BAKERY, "Bakery", IconGroup.FOOD, "bread croissant pastry"),
    CustomIconOption(CategoryIconId.ICECREAM, "Ice Cream", IconGroup.FOOD, "dessert gelato"),
    CustomIconOption(CategoryIconId.RAMEN, "Noodles", IconGroup.FOOD, "ramen pasta pho"),
    CustomIconOption(CategoryIconId.CAKE, "Cake", IconGroup.FOOD, "birthday pastry dessert"),
    CustomIconOption(CategoryIconId.COCKTAIL, "Drinks", IconGroup.FOOD, "bar juice soda"),
    CustomIconOption(CategoryIconId.WINE, "Wine", IconGroup.FOOD, "bottle beverage"),
    CustomIconOption(CategoryIconId.GROCERY, "Groceries", IconGroup.FOOD, "supermarket veggies market"),
    CustomIconOption(CategoryIconId.TAKEOUT, "Takeout", IconGroup.FOOD, "delivery box food"),
    CustomIconOption(CategoryIconId.BENTO, "Lunchbox", IconGroup.FOOD, "meal prep box"),
    CustomIconOption(CategoryIconId.COOKIE, "Snacks", IconGroup.FOOD, "biscuit chips"),
    CustomIconOption(CategoryIconId.RICE, "Rice Bowl", IconGroup.FOOD, "asian bowl"),
    CustomIconOption(CategoryIconId.FASTFOOD, "Combo Meal", IconGroup.FOOD, "fries soda"),
    CustomIconOption(CategoryIconId.FRIDGE, "Fridge", IconGroup.FOOD, "pantry kitchen"),
    CustomIconOption(CategoryIconId.BLENDER, "Smoothie", IconGroup.FOOD, "juice protein shake"),
    CustomIconOption(CategoryIconId.EGG, "Eggs", IconGroup.FOOD, "breakfast dairy"),
    CustomIconOption(CategoryIconId.SOUP, "Soup", IconGroup.FOOD, "hotpot broth"),

    // Transport & Vehicle
    CustomIconOption(CategoryIconId.CAR, "Car", IconGroup.TRANSPORT, "auto vehicle drive"),
    CustomIconOption(CategoryIconId.FUEL, "Fuel", IconGroup.TRANSPORT, "gas petrol diesel"),
    CustomIconOption(CategoryIconId.EV_CHARGE, "EV Charge", IconGroup.TRANSPORT, "electric charger"),
    CustomIconOption(CategoryIconId.BIKE, "Bicycle", IconGroup.TRANSPORT, "cycling"),
    CustomIconOption(CategoryIconId.MOTORCYCLE, "Motorbike", IconGroup.TRANSPORT, "scooter vespa"),
    CustomIconOption(CategoryIconId.BUS, "Bus", IconGroup.TRANSPORT, "transit"),
    CustomIconOption(CategoryIconId.TRAIN, "Train", IconGroup.TRANSPORT, "rail commuter"),
    CustomIconOption(CategoryIconId.SUBWAY, "Metro", IconGroup.TRANSPORT, "mrt subway"),
    CustomIconOption(CategoryIconId.TAXI, "Taxi", IconGroup.TRANSPORT, "cab grab uber"),
    CustomIconOption(CategoryIconId.PARKING, "Parking", IconGroup.TRANSPORT, "garage ticket"),
    CustomIconOption(CategoryIconId.CAR_WASH, "Car Wash", IconGroup.TRANSPORT, "detailing"),
    CustomIconOption(CategoryIconId.BOAT, "Ferry", IconGroup.TRANSPORT, "ship boat"),
    CustomIconOption(CategoryIconId.SCOOTER, "E-Scooter", IconGroup.TRANSPORT, "kick scooter"),
    CustomIconOption(CategoryIconId.CAR_REPAIR, "Auto Repair", IconGroup.TRANSPORT, "mechanic service"),
    CustomIconOption(CategoryIconId.TIRE, "Tires", IconGroup.TRANSPORT, "wheel"),
    CustomIconOption(CategoryIconId.COMMUTE, "Commute", IconGroup.TRANSPORT, "pass ticket"),

    // Home, Utilities & Living
    CustomIconOption(CategoryIconId.HOME, "Home", IconGroup.HOME, "house mortgage"),
    CustomIconOption(CategoryIconId.APARTMENT, "Rent", IconGroup.HOME, "apartment condo"),
    CustomIconOption(CategoryIconId.ELECTRICITY, "Electricity", IconGroup.HOME, "power pln bill"),
    CustomIconOption(CategoryIconId.WATER, "Water", IconGroup.HOME, "utilities pipe"),
    CustomIconOption(CategoryIconId.WIFI, "Wi-Fi", IconGroup.HOME, "internet fiber broadband"),
    CustomIconOption(CategoryIconId.LIGHTBULB, "Lighting", IconGroup.HOME, "lamp bulb"),
    CustomIconOption(CategoryIconId.AC, "Cooling / AC", IconGroup.HOME, "aircon heater"),
    CustomIconOption(CategoryIconId.BED, "Bedroom", IconGroup.HOME, "mattress pillow"),
    CustomIconOption(CategoryIconId.CHAIR, "Chair", IconGroup.HOME, "desk furniture"),
    CustomIconOption(CategoryIconId.LAUNDRY, "Laundry", IconGroup.HOME, "washer detergent"),
    CustomIconOption(CategoryIconId.CLEANING, "Cleaning", IconGroup.HOME, "maid supplies"),
    CustomIconOption(CategoryIconId.TOOLS, "Tools", IconGroup.HOME, "hardware repair"),
    CustomIconOption(CategoryIconId.KEY, "Keys / Lock", IconGroup.HOME, "security"),
    CustomIconOption(CategoryIconId.SOFA, "Sofa", IconGroup.HOME, "living room"),
    CustomIconOption(CategoryIconId.YARD, "Garden", IconGroup.HOME, "plants flowers"),
    CustomIconOption(CategoryIconId.TRASH, "Waste Fee", IconGroup.HOME, "sanitation"),

    // Tech, Gadgets & Subscriptions
    CustomIconOption(CategoryIconId.PHONE, "Phone", IconGroup.TECH, "mobile data topup"),
    CustomIconOption(CategoryIconId.LAPTOP, "Laptop", IconGroup.TECH, "macbook notebook"),
    CustomIconOption(CategoryIconId.DESKTOP, "Desktop PC", IconGroup.TECH, "monitor computer"),
    CustomIconOption(CategoryIconId.HEADPHONES, "Headphones", IconGroup.TECH, "airpods audio"),
    CustomIconOption(CategoryIconId.WATCH, "Smartwatch", IconGroup.TECH, "wearable"),
    CustomIconOption(CategoryIconId.CAMERA, "Camera", IconGroup.TECH, "lens photo"),
    CustomIconOption(CategoryIconId.TV, "TV", IconGroup.TECH, "television screen"),
    CustomIconOption(CategoryIconId.SPEAKER, "Speaker", IconGroup.TECH, "soundbar"),
    CustomIconOption(CategoryIconId.CLOUD, "Cloud Plan", IconGroup.TECH, "storage backup"),
    CustomIconOption(CategoryIconId.KEYBOARD, "Keyboard", IconGroup.TECH, "desk setup"),
    CustomIconOption(CategoryIconId.MOUSE, "Mouse", IconGroup.TECH, "accessories"),
    CustomIconOption(CategoryIconId.ROUTER, "Router", IconGroup.TECH, "modem network"),
    CustomIconOption(CategoryIconId.CHARGER, "Charger", IconGroup.TECH, "cable powerbank"),
    CustomIconOption(CategoryIconId.PRINTER, "Printer", IconGroup.TECH, "ink paper"),
    CustomIconOption(CategoryIconId.SUBSCRIPTIONS, "Streaming", IconGroup.TECH, "netflix youtube spotify"),

    // Shopping, Fashion & Personal items
    CustomIconOption(CategoryIconId.SHOPPING, "Bag", IconGroup.SHOPPING, "shopping retail"),
    CustomIconOption(CategoryIconId.CART, "Cart", IconGroup.SHOPPING, "online checkout"),
    CustomIconOption(CategoryIconId.CLOTHES, "Clothes", IconGroup.SHOPPING, "shirt jacket outfit"),
    CustomIconOption(CategoryIconId.DIAMOND, "Jewelry", IconGroup.SHOPPING, "ring luxury"),
    CustomIconOption(CategoryIconId.GIFT, "Gift", IconGroup.SHOPPING, "present birthday"),
    CustomIconOption(CategoryIconId.BACKPACK, "Backpack", IconGroup.SHOPPING, "school bag"),
    CustomIconOption(CategoryIconId.LUGGAGE, "Suitcase", IconGroup.SHOPPING, "baggage"),
    CustomIconOption(CategoryIconId.STORE, "Store", IconGroup.SHOPPING, "boutique shop"),
    CustomIconOption(CategoryIconId.PRICE_TAG, "Price Tag", IconGroup.SHOPPING, "sale deal"),
    CustomIconOption(CategoryIconId.COUPON, "Coupon", IconGroup.SHOPPING, "voucher promo"),
    CustomIconOption(CategoryIconId.HAIRCUT, "Haircut", IconGroup.SHOPPING, "salon barber"),
    CustomIconOption(CategoryIconId.TAILOR, "Dry Clean", IconGroup.SHOPPING, "suit laundry"),
    CustomIconOption(CategoryIconId.UMBRELLA, "Umbrella", IconGroup.SHOPPING, "rain gear"),
    CustomIconOption(CategoryIconId.MALL, "Mall", IconGroup.SHOPPING, "department store"),
    CustomIconOption(CategoryIconId.COSMETICS, "Skincare", IconGroup.SHOPPING, "makeup beauty"),
    CustomIconOption(CategoryIconId.FASHION, "Accessories", IconGroup.SHOPPING, "style"),

    // Health, Wellness & Family
    CustomIconOption(CategoryIconId.HEART, "Health", IconGroup.HEALTH, "care wellness"),
    CustomIconOption(CategoryIconId.MEDICINE, "Medicine", IconGroup.HEALTH, "pharmacy pills vitamins"),
    CustomIconOption(CategoryIconId.CLINIC, "Clinic", IconGroup.HEALTH, "hospital doctor"),
    CustomIconOption(CategoryIconId.FIRST_AID, "First Aid", IconGroup.HEALTH, "medical kit"),
    CustomIconOption(CategoryIconId.DUMBBELL, "Gym", IconGroup.HEALTH, "fitness workout"),
    CustomIconOption(CategoryIconId.RUNNING, "Running", IconGroup.HEALTH, "shoes cardio"),
    CustomIconOption(CategoryIconId.SPA, "Spa", IconGroup.HEALTH, "massage relax"),
    CustomIconOption(CategoryIconId.BABY, "Baby Care", IconGroup.HEALTH, "diapers milk"),
    CustomIconOption(CategoryIconId.STROLLER, "Stroller", IconGroup.HEALTH, "kids baby"),
    CustomIconOption(CategoryIconId.PAW, "Pets", IconGroup.HEALTH, "dog cat vet food"),
    CustomIconOption(CategoryIconId.FAMILY, "Family", IconGroup.HEALTH, "parents kids"),
    CustomIconOption(CategoryIconId.THERMOMETER, "Checkup", IconGroup.HEALTH, "fever care"),
    CustomIconOption(CategoryIconId.EYE_CARE, "Eye Care", IconGroup.HEALTH, "glasses optician"),
    CustomIconOption(CategoryIconId.VACCINE, "Vaccine", IconGroup.HEALTH, "shot lab"),
    CustomIconOption(CategoryIconId.YOGA, "Meditation", IconGroup.HEALTH, "yoga mindfulness"),
    CustomIconOption(CategoryIconId.CARDIO, "Cardio", IconGroup.HEALTH, "health tracker"),

    // Fun, Hobbies, Education & Travel
    CustomIconOption(CategoryIconId.GAMEPAD, "Gaming", IconGroup.FUN, "console steam ps5"),
    CustomIconOption(CategoryIconId.MUSIC, "Music", IconGroup.FUN, "concert vinyl"),
    CustomIconOption(CategoryIconId.MOVIE, "Cinema", IconGroup.FUN, "film theater"),
    CustomIconOption(CategoryIconId.BOOK, "Books", IconGroup.FUN, "reading study"),
    CustomIconOption(CategoryIconId.GRAD, "Tuition", IconGroup.FUN, "school course"),
    CustomIconOption(CategoryIconId.PLANE, "Flight", IconGroup.FUN, "airline travel"),
    CustomIconOption(CategoryIconId.HOTEL, "Hotel", IconGroup.FUN, "stay vacation"),
    CustomIconOption(CategoryIconId.BEACH, "Beach", IconGroup.FUN, "resort holiday"),
    CustomIconOption(CategoryIconId.NATURE, "Nature", IconGroup.FUN, "park camping"),
    CustomIconOption(CategoryIconId.TICKET, "Ticket", IconGroup.FUN, "event show"),
    CustomIconOption(CategoryIconId.ART, "Art Paint", IconGroup.FUN, "craft hobby"),
    CustomIconOption(CategoryIconId.PIANO, "Instrument", IconGroup.FUN, "piano guitar"),
    CustomIconOption(CategoryIconId.SOCCER, "Sports", IconGroup.FUN, "football match"),
    CustomIconOption(CategoryIconId.HIKING, "Hiking", IconGroup.FUN, "trail mountain"),
    CustomIconOption(CategoryIconId.FILM, "Photos", IconGroup.FUN, "album print"),
    CustomIconOption(CategoryIconId.TOYS, "Toys", IconGroup.FUN, "games kids"),
    CustomIconOption(CategoryIconId.PARTY, "Party", IconGroup.FUN, "celebration"),
    CustomIconOption(CategoryIconId.COMPASS, "Explore", IconGroup.FUN, "trip map"),
    CustomIconOption(CategoryIconId.SPARKLES, "Self Care", IconGroup.FUN, "special treat"),

    // Work, Finance & Documents
    CustomIconOption(CategoryIconId.WALLET, "Wallet", IconGroup.FINANCE, "allowance cash"),
    CustomIconOption(CategoryIconId.BRIEFCASE, "Work", IconGroup.FINANCE, "office freelance"),
    CustomIconOption(CategoryIconId.TRENDING, "Stocks", IconGroup.FINANCE, "invest crypto"),
    CustomIconOption(CategoryIconId.PIGGY, "Piggy Bank", IconGroup.FINANCE, "savings"),
    CustomIconOption(CategoryIconId.BANK, "Bank", IconGroup.FINANCE, "transfer fee"),
    CustomIconOption(CategoryIconId.CARD, "Card", IconGroup.FINANCE, "credit debit"),
    CustomIconOption(CategoryIconId.CASH, "Cash", IconGroup.FINANCE, "bills atm"),
    CustomIconOption(CategoryIconId.COIN, "Coins", IconGroup.FINANCE, "change tips"),
    CustomIconOption(CategoryIconId.RECEIPT, "Receipt", IconGroup.FINANCE, "bill invoice"),
    CustomIconOption(CategoryIconId.INVOICE, "Invoice", IconGroup.FINANCE, "billing"),
    CustomIconOption(CategoryIconId.INSURANCE, "Insurance", IconGroup.FINANCE, "protection"),
    CustomIconOption(CategoryIconId.CHARITY, "Charity", IconGroup.FINANCE, "donation"),
    CustomIconOption(CategoryIconId.AWARD, "Bonus", IconGroup.FINANCE, "prize reward"),
    CustomIconOption(CategoryIconId.CONTRACT, "Document", IconGroup.FINANCE, "paperwork"),
    CustomIconOption(CategoryIconId.TAX, "Tax", IconGroup.FINANCE, "accounting"),
    CustomIconOption(CategoryIconId.QR_PAY, "QR Pay", IconGroup.FINANCE, "scan qris"),
    CustomIconOption(CategoryIconId.DIVIDEND, "Dividend", IconGroup.FINANCE, "profit payout"),
    CustomIconOption(CategoryIconId.LAYERS, "General", IconGroup.FINANCE, "misc item")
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
