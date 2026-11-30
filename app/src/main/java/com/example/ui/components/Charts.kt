package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.resolveCategoryMeta
import com.example.model.CategoryBreakdownItem
import com.example.model.CurrencyId
import com.example.model.CustomCategory
import com.example.model.LanguageId
import com.example.model.MonthlyChartPoint
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoneyTrackThemeTokens
import com.example.util.formatMoney
import com.example.util.formatMonthLabel
import com.example.util.translateCategory
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

@Composable
fun IncomeExpenseChart(
    data: List<MonthlyChartPoint>,
    currencyId: CurrencyId,
    languageId: LanguageId,
    incomeLabel: String,
    expenseLabel: String,
    tapHint: String,
    compact: Boolean = false,
    onSelectMonth: ((String) -> Unit)? = null
) {
    val colors = MoneyTrackThemeTokens.colors
    var selectedIdx by remember(data) { mutableStateOf<Int?>(null) }

    val maxVal = remember(data) {
        max(1L, data.maxOfOrNull { max(it.income, it.expense) } ?: 1L)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val chartHeight = if (compact) 150.dp else 200.dp

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(colors.income)
                    )
                    Text(
                        text = incomeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(colors.expense)
                    )
                    Text(
                        text = expenseLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                }
            }

            Text(
                text = tapHint,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
        }

        val activePoint = selectedIdx?.let { data.getOrNull(it) }
        if (activePoint != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.glassInset,
                border = BorderStroke(1.dp, colors.accentTintBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatMonthLabel(activePoint.monthKey, short = false, lang = languageId),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "+${formatMoney(activePoint.income, currencyId, compact = true)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = colors.income
                        )
                        Text(
                            text = "-${formatMoney(activePoint.expense, currencyId, compact = true)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = colors.expense
                        )
                    }
                }
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
                .pointerInput(data) {
                    detectTapGestures { offset ->
                        if (data.isEmpty()) return@detectTapGestures
                        val groupW = size.width.toFloat() / data.size.toFloat()
                        val idx = (offset.x / groupW).toInt().coerceIn(0, data.lastIndex)
                        selectedIdx = if (selectedIdx == idx) null else idx
                        onSelectMonth?.invoke(data[idx].monthKey)
                    }
                }
        ) {
            if (data.isEmpty()) return@Canvas
            val w = size.width
            val h = size.height
            val bottomPad = 6f
            val usableH = (h - bottomPad).coerceAtLeast(10f)

            // Dashed horizontal grid lines
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            for (step in 1..3) {
                val y = usableH * (step / 4f)
                drawLine(
                    color = colors.divider,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.5f,
                    pathEffect = dashEffect
                )
            }

            val groupW = w / data.size.toFloat()
            val barW = min(groupW * 0.28f, 26f)
            val gap = max(4f, barW * 0.28f)

            data.forEachIndexed { idx, pt ->
                val centerX = groupW * idx + groupW / 2f
                val isSelected = selectedIdx == idx
                if (isSelected) {
                    drawRoundRect(
                        color = colors.accent.copy(alpha = 0.12f),
                        topLeft = Offset(groupW * idx + 4f, 0f),
                        size = Size(groupW - 8f, usableH),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                }

                val incRatio = (pt.income.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val expRatio = (pt.expense.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val incH = max(if (pt.income > 0) 6f else 2f, usableH * 0.9f * incRatio)
                val expH = max(if (pt.expense > 0) 6f else 2f, usableH * 0.9f * expRatio)

                val radius = CornerRadius(barW / 2f, barW / 2f)
                drawRoundRect(
                    color = if (selectedIdx == null || isSelected) colors.income else colors.income.copy(alpha = 0.45f),
                    topLeft = Offset(centerX - gap / 2f - barW, usableH - incH),
                    size = Size(barW, incH),
                    cornerRadius = radius
                )
                drawRoundRect(
                    color = if (selectedIdx == null || isSelected) colors.expense else colors.expense.copy(alpha = 0.45f),
                    topLeft = Offset(centerX + gap / 2f, usableH - expH),
                    size = Size(barW, expH),
                    cornerRadius = radius
                )
            }
        }

        // Month labels row aligned evenly with Canvas bars
        Row(modifier = Modifier.fillMaxWidth()) {
            data.forEachIndexed { idx, pt ->
                val isSelected = selectedIdx == idx
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isSelected) colors.accentText else colors.textMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            selectedIdx = if (selectedIdx == idx) null else idx
                            onSelectMonth?.invoke(pt.monthKey)
                        }
                )
            }
        }
    }
}

@Composable
fun CategoryDonutChart(
    items: List<CategoryBreakdownItem>,
    customCategories: List<CustomCategory>,
    currencyId: CurrencyId,
    languageId: LanguageId,
    totalLabel: String
) {
    val colors = MoneyTrackThemeTokens.colors
    var selectedCategory by remember(items) { mutableStateOf<String?>(null) }

    val totalAmount = remember(items) { items.sumOf { it.amount }.coerceAtLeast(1L) }
    val selectedItem = remember(items, selectedCategory) {
        items.firstOrNull { it.category == selectedCategory }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(196.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(190.dp)
                    .pointerInput(items) {
                        detectTapGestures { offset ->
                            if (items.isEmpty()) return@detectTapGestures
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val dx = offset.x - cx
                            val dy = offset.y - cy
                            val dist = sqrt(dx * dx + dy * dy)
                            val outerR = kotlin.math.min(size.width, size.height) / 2f
                            if (dist < outerR * 0.42f || dist > outerR) {
                                selectedCategory = null
                                return@detectTapGestures
                            }
                            var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                            angle = (angle + 90f + 360f) % 360f
                            var acc = 0f
                            for (item in items) {
                                val sweep = (item.amount.toFloat() / totalAmount.toFloat()) * 360f
                                if (angle in acc..(acc + sweep)) {
                                    selectedCategory = if (selectedCategory == item.category) null else item.category
                                    return@detectTapGestures
                                }
                                acc += sweep
                            }
                        }
                    }
            ) {
                val strokeBase = size.minDimension * 0.19f
                val pad = strokeBase * 0.7f
                val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                var startAngle = -90f
                items.forEach { item ->
                    val sweep = (item.amount.toFloat() / totalAmount.toFloat()) * 360f
                    val meta = resolveCategoryMeta(item.category, customCategories)
                    val isSelected = selectedCategory == item.category
                    val alpha = if (selectedCategory == null || isSelected) 1f else 0.35f
                    val strokeW = if (isSelected) strokeBase * 1.18f else strokeBase
                    val adjustedSweep = (sweep - if (items.size > 1) 2.5f else 0f).coerceAtLeast(1.5f)
                    drawArc(
                        color = meta.accentColor.copy(alpha = alpha),
                        startAngle = startAngle,
                        sweepAngle = adjustedSweep,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Text(
                    text = selectedItem?.let { translateCategory(it.category, languageId) } ?: totalLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatMoney(selectedItem?.amount ?: totalAmount, currencyId, compact = true),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    maxLines = 1
                )
                if (selectedItem != null) {
                    Text(
                        text = "${selectedItem.percentage}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.accentText
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEach { item ->
                val meta = resolveCategoryMeta(item.category, customCategories)
                val isSelected = selectedCategory == item.category
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) colors.accentTintBg else colors.glassInset)
                        .border(
                            1.dp,
                            if (isSelected) colors.accentTintBorder else Color.Transparent,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            selectedCategory = if (selectedCategory == item.category) null else item.category
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(meta.accentColor)
                        )
                        Text(
                            text = translateCategory(item.category, languageId),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${item.count}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatMoney(item.amount, currencyId, compact = false),
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${item.percentage}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textMuted,
                            modifier = Modifier.width(34.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }
}
