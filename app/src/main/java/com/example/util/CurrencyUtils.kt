package com.example.util

import com.example.model.CurrencyId
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToLong

data class CurrencyQuickPreset(
    val label: String,
    val value: Long
)

data class CurrencyConfig(
    val id: CurrencyId,
    val code: String,
    val name: String,
    val symbol: String,
    val thousandsSep: Char,
    val decimalSep: Char,
    val decimals: Int,
    val ratePerUSD: Double,
    val quickTxAmounts: List<CurrencyQuickPreset>,
    val quickGoalAmounts: List<CurrencyQuickPreset>,
    val defaultCustomBudget: Long,
    val defaultGoalTarget: String
)

val CURRENCY_OPTIONS = listOf(
    CurrencyConfig(
        id = CurrencyId.IDR,
        code = "IDR",
        name = "Indonesian Rupiah",
        symbol = "Rp",
        thousandsSep = '.',
        decimalSep = ',',
        decimals = 0,
        ratePerUSD = 15850.0,
        quickTxAmounts = listOf(
            CurrencyQuickPreset("+50rb", 50_000L),
            CurrencyQuickPreset("+100rb", 100_000L),
            CurrencyQuickPreset("+500rb", 500_000L),
            CurrencyQuickPreset("+1jt", 1_000_000L)
        ),
        quickGoalAmounts = listOf(
            CurrencyQuickPreset("+100rb", 100_000L),
            CurrencyQuickPreset("+500rb", 500_000L),
            CurrencyQuickPreset("+1jt", 1_000_000L),
            CurrencyQuickPreset("+2,5jt", 2_500_000L)
        ),
        defaultCustomBudget = 500_000L,
        defaultGoalTarget = "10.000.000"
    ),
    CurrencyConfig(
        id = CurrencyId.USD,
        code = "USD",
        name = "US Dollar",
        symbol = "$",
        thousandsSep = ',',
        decimalSep = '.',
        decimals = 2,
        ratePerUSD = 1.0,
        quickTxAmounts = listOf(
            CurrencyQuickPreset("+\$10", 10L),
            CurrencyQuickPreset("+\$25", 25L),
            CurrencyQuickPreset("+\$50", 50L),
            CurrencyQuickPreset("+\$100", 100L)
        ),
        quickGoalAmounts = listOf(
            CurrencyQuickPreset("+\$50", 50L),
            CurrencyQuickPreset("+\$100", 100L),
            CurrencyQuickPreset("+\$250", 250L),
            CurrencyQuickPreset("+\$500", 500L)
        ),
        defaultCustomBudget = 200L,
        defaultGoalTarget = "1,000"
    ),
    CurrencyConfig(
        id = CurrencyId.EUR,
        code = "EUR",
        name = "Euro",
        symbol = "€",
        thousandsSep = ',',
        decimalSep = '.',
        decimals = 2,
        ratePerUSD = 0.92,
        quickTxAmounts = listOf(
            CurrencyQuickPreset("+€10", 10L),
            CurrencyQuickPreset("+€25", 25L),
            CurrencyQuickPreset("+€50", 50L),
            CurrencyQuickPreset("+€100", 100L)
        ),
        quickGoalAmounts = listOf(
            CurrencyQuickPreset("+€50", 50L),
            CurrencyQuickPreset("+€100", 100L),
            CurrencyQuickPreset("+€250", 250L),
            CurrencyQuickPreset("+€500", 500L)
        ),
        defaultCustomBudget = 200L,
        defaultGoalTarget = "1,000"
    ),
    CurrencyConfig(
        id = CurrencyId.GBP,
        code = "GBP",
        name = "British Pound",
        symbol = "£",
        thousandsSep = ',',
        decimalSep = '.',
        decimals = 2,
        ratePerUSD = 0.79,
        quickTxAmounts = listOf(
            CurrencyQuickPreset("+£10", 10L),
            CurrencyQuickPreset("+£25", 25L),
            CurrencyQuickPreset("+£50", 50L),
            CurrencyQuickPreset("+£100", 100L)
        ),
        quickGoalAmounts = listOf(
            CurrencyQuickPreset("+£50", 50L),
            CurrencyQuickPreset("+£100", 100L),
            CurrencyQuickPreset("+£250", 250L),
            CurrencyQuickPreset("+£500", 500L)
        ),
        defaultCustomBudget = 180L,
        defaultGoalTarget = "1,000"
    ),
    CurrencyConfig(
        id = CurrencyId.SGD,
        code = "SGD",
        name = "Singapore Dollar",
        symbol = "S$",
        thousandsSep = ',',
        decimalSep = '.',
        decimals = 2,
        ratePerUSD = 1.34,
        quickTxAmounts = listOf(
            CurrencyQuickPreset("+S\$10", 10L),
            CurrencyQuickPreset("+S\$25", 25L),
            CurrencyQuickPreset("+S\$50", 50L),
            CurrencyQuickPreset("+S\$100", 100L)
        ),
        quickGoalAmounts = listOf(
            CurrencyQuickPreset("+S\$50", 50L),
            CurrencyQuickPreset("+S\$100", 100L),
            CurrencyQuickPreset("+S\$250", 250L),
            CurrencyQuickPreset("+S\$500", 500L)
        ),
        defaultCustomBudget = 250L,
        defaultGoalTarget = "1,500"
    ),
    CurrencyConfig(
        id = CurrencyId.MYR,
        code = "MYR",
        name = "Malaysian Ringgit",
        symbol = "RM",
        thousandsSep = ',',
        decimalSep = '.',
        decimals = 2,
        ratePerUSD = 4.45,
        quickTxAmounts = listOf(
            CurrencyQuickPreset("+RM20", 20L),
            CurrencyQuickPreset("+RM50", 50L),
            CurrencyQuickPreset("+RM100", 100L),
            CurrencyQuickPreset("+RM500", 500L)
        ),
        quickGoalAmounts = listOf(
            CurrencyQuickPreset("+RM100", 100L),
            CurrencyQuickPreset("+RM250", 250L),
            CurrencyQuickPreset("+RM500", 500L),
            CurrencyQuickPreset("+RM1k", 1000L)
        ),
        defaultCustomBudget = 400L,
        defaultGoalTarget = "3,000"
    ),
    CurrencyConfig(
        id = CurrencyId.JPY,
        code = "JPY",
        name = "Japanese Yen",
        symbol = "¥",
        thousandsSep = ',',
        decimalSep = '.',
        decimals = 0,
        ratePerUSD = 152.0,
        quickTxAmounts = listOf(
            CurrencyQuickPreset("+¥1k", 1_000L),
            CurrencyQuickPreset("+¥3k", 3_000L),
            CurrencyQuickPreset("+¥5k", 5_000L),
            CurrencyQuickPreset("+¥10k", 10_000L)
        ),
        quickGoalAmounts = listOf(
            CurrencyQuickPreset("+¥5k", 5_000L),
            CurrencyQuickPreset("+¥10k", 10_000L),
            CurrencyQuickPreset("+¥50k", 50_000L),
            CurrencyQuickPreset("+¥100k", 100_000L)
        ),
        defaultCustomBudget = 25_000L,
        defaultGoalTarget = "150,000"
    ),
    CurrencyConfig(
        id = CurrencyId.AUD,
        code = "AUD",
        name = "Australian Dollar",
        symbol = "A$",
        thousandsSep = ',',
        decimalSep = '.',
        decimals = 2,
        ratePerUSD = 1.54,
        quickTxAmounts = listOf(
            CurrencyQuickPreset("+A\$10", 10L),
            CurrencyQuickPreset("+A\$25", 25L),
            CurrencyQuickPreset("+A\$50", 50L),
            CurrencyQuickPreset("+A\$100", 100L)
        ),
        quickGoalAmounts = listOf(
            CurrencyQuickPreset("+A\$50", 50L),
            CurrencyQuickPreset("+A\$100", 100L),
            CurrencyQuickPreset("+A\$250", 250L),
            CurrencyQuickPreset("+A\$500", 500L)
        ),
        defaultCustomBudget = 250L,
        defaultGoalTarget = "1,500"
    )
)

fun getCurrencyConfig(currencyId: CurrencyId = CurrencyId.IDR): CurrencyConfig =
    CURRENCY_OPTIONS.firstOrNull { it.id == currencyId } ?: CURRENCY_OPTIONS.first()

private fun groupThousands(digits: Long, separator: Char): String {
    val raw = digits.toString()
    val sb = StringBuilder()
    var count = 0
    for (i in raw.length - 1 downTo 0) {
        sb.append(raw[i])
        count++
        if (count % 3 == 0 && i > 0) {
            sb.append(separator)
        }
    }
    return sb.reverse().toString()
}

fun formatMoney(
    amount: Double,
    currencyId: CurrencyId = CurrencyId.IDR,
    showSign: Boolean = false,
    compact: Boolean = false
): String {
    val cfg = getCurrencyConfig(currencyId)
    val safeAmount = if (amount.isFinite()) amount else 0.0
    val isNegative = safeAmount < 0
    val absVal = abs(safeAmount)
    val rounded = if (cfg.decimals == 0) {
        absVal.roundToLong().toDouble()
    } else {
        (absVal * 100.0).roundToLong() / 100.0
    }

    if (compact) {
        val compactStr = if (currencyId == CurrencyId.IDR) {
            when {
                rounded >= 1_000_000_000.0 -> {
                    val v = String.format(Locale.US, "%.1f", rounded / 1_000_000_000.0)
                        .removeSuffix(".0").replace('.', ',')
                    "${cfg.symbol}${v}M"
                }
                rounded >= 1_000_000.0 -> {
                    val v = String.format(Locale.US, "%.1f", rounded / 1_000_000.0)
                        .removeSuffix(".0").replace('.', ',')
                    "${cfg.symbol}${v}jt"
                }
                rounded >= 1_000.0 -> {
                    "${cfg.symbol}${(rounded / 1_000.0).roundToLong()}rb"
                }
                else -> "${cfg.symbol}${rounded.roundToLong()}"
            }
        } else {
            when {
                rounded >= 1_000_000_000.0 -> {
                    val v = String.format(Locale.US, "%.1f", rounded / 1_000_000_000.0).removeSuffix(".0")
                    "${cfg.symbol}${v}B"
                }
                rounded >= 1_000_000.0 -> {
                    val v = String.format(Locale.US, "%.1f", rounded / 1_000_000.0).removeSuffix(".0")
                    "${cfg.symbol}${v}M"
                }
                rounded >= 1_000.0 -> {
                    val v = String.format(Locale.US, "%.1f", rounded / 1_000.0).removeSuffix(".0")
                    "${cfg.symbol}${v}K"
                }
                cfg.decimals == 0 -> "${cfg.symbol}${rounded.roundToLong()}"
                else -> {
                    val hasFrac = abs(rounded - rounded.roundToLong()) > 0.001
                    val v = if (hasFrac) String.format(Locale.US, "%.2f", rounded) else "${rounded.roundToLong()}"
                    "${cfg.symbol}$v"
                }
            }
        }
        return when {
            isNegative -> "-$compactStr"
            showSign && rounded > 0 -> "+$compactStr"
            else -> compactStr
        }
    }

    val wholePart = floor(rounded).toLong()
    val fracVal = ((rounded - wholePart) * 100.0).roundToLong().toInt()
    val wholeStr = groupThousands(wholePart, cfg.thousandsSep)
    val formattedNumber = if (cfg.decimals > 0 && fracVal > 0) {
        "$wholeStr${cfg.decimalSep}${fracVal.toString().padStart(2, '0')}"
    } else {
        wholeStr
    }

    return when {
        isNegative -> "-${cfg.symbol}$formattedNumber"
        showSign && rounded > 0 -> "+${cfg.symbol}$formattedNumber"
        else -> "${cfg.symbol}$formattedNumber"
    }
}

fun formatMoney(
    amount: Long,
    currencyId: CurrencyId = CurrencyId.IDR,
    showSign: Boolean = false,
    compact: Boolean = false
): String = formatMoney(amount.toDouble(), currencyId, showSign, compact)

fun parseMoneyInput(raw: String, currencyId: CurrencyId = CurrencyId.IDR): Long {
    val digits = raw.filter { it.isDigit() }
    if (digits.isEmpty()) return 0L
    return digits.toLongOrNull() ?: 0L
}

fun parseDecimalMoneyInput(raw: String, currencyId: CurrencyId = CurrencyId.IDR): Double {
    val cfg = getCurrencyConfig(currencyId)
    if (cfg.decimals == 0) {
        return parseMoneyInput(raw, currencyId).toDouble()
    }
    val cleaned = buildString {
        for (c in raw) {
            if (c.isDigit() || c == cfg.decimalSep || c == '.') {
                append(if (c == cfg.decimalSep) '.' else c)
            }
        }
    }
    if (cleaned.isEmpty()) return 0.0
    val parsed = cleaned.toDoubleOrNull() ?: return 0.0
    return (parsed * 100.0).roundToLong() / 100.0
}

fun formatMoneyInputString(raw: String, currencyId: CurrencyId = CurrencyId.IDR): String {
    val cfg = getCurrencyConfig(currencyId)
    val digits = raw.filter { it.isDigit() }
    if (digits.isEmpty()) return ""
    val num = digits.toLongOrNull() ?: return ""
    return groupThousands(num, cfg.thousandsSep)
}

fun convertCurrencyAmount(amount: Double, from: CurrencyId, to: CurrencyId): Double {
    if (!amount.isFinite() || amount == 0.0) return 0.0
    if (from == to) return amount
    val fromCfg = getCurrencyConfig(from)
    val toCfg = getCurrencyConfig(to)
    val inUsd = amount / fromCfg.ratePerUSD
    val converted = inUsd * toCfg.ratePerUSD
    return if (toCfg.decimals == 0) {
        converted.roundToLong().toDouble()
    } else {
        (converted * 100.0).roundToLong() / 100.0
    }
}
