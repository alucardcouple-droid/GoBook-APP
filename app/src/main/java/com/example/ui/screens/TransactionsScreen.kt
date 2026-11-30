package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.getAllFilterCategories
import com.example.model.CurrencyId
import com.example.model.CustomCategory
import com.example.model.LanguageId
import com.example.model.Transaction
import com.example.model.TransactionFilters
import com.example.model.TransactionType
import com.example.ui.components.FluidButton
import com.example.ui.components.FluidIconButton
import com.example.ui.components.FluidOutlinedButton
import com.example.ui.components.FluidSurface
import com.example.ui.components.GlassCard
import com.example.ui.components.TransactionRow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoneyTrackThemeTokens
import com.example.util.UITranslations
import com.example.util.filterTransactions
import com.example.util.formatMoney
import com.example.util.formatMonthLabel
import com.example.util.getAvailableMonths
import com.example.util.translateCategory

@Composable
fun TransactionsScreen(
    transactions: List<Transaction>,
    customCategories: List<CustomCategory>,
    activeMonth: String,
    filters: TransactionFilters,
    currencyId: CurrencyId,
    languageId: LanguageId,
    t: UITranslations,
    onUpdateFilters: ((TransactionFilters) -> TransactionFilters) -> Unit,
    onResetFilters: () -> Unit,
    onExportCsv: (List<Transaction>) -> Unit,
    onNewTransaction: () -> Unit,
    onEditTransaction: (Transaction) -> Unit,
    onPreviewImage: (String, String) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    val availableMonths = remember(transactions, activeMonth) {
        getAvailableMonths(transactions, activeMonth)
    }
    val allCategories = remember(customCategories) {
        getAllFilterCategories(customCategories)
    }
    val filtered = remember(transactions, filters) {
        filterTransactions(transactions, filters)
    }
    val netTotal = remember(filtered) {
        filtered.sumOf { if (it.transactionType == TransactionType.INCOME) it.amount else -it.amount }
    }
    val hasActiveFilter = filters.search.isNotBlank() ||
        filters.type != "all" ||
        filters.category != "all" ||
        filters.month != "all"

    var confirmingDeleteId by remember { mutableStateOf<String?>(null) }
    var monthDropdownOpen by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item(key = "tx_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = t.transactions.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = t.transactions.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FluidOutlinedButton(
                            onClick = { onExportCsv(filtered) },
                            enabled = filtered.isNotEmpty(),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.glassBorder),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("export_csv_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FileDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(t.transactions.exportCsv)
                        }

                        FluidButton(
                            onClick = onNewTransaction,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accent,
                                contentColor = colors.onAccent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("transactions_new_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = t.transactions.newTransaction,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // Search + Type + Month Filters Card
            item(key = "tx_filters") {
                GlassCard(
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = filters.search,
                        onValueChange = { q -> onUpdateFilters { it.copy(search = q) } },
                        placeholder = {
                            Text(
                                text = t.transactions.searchPlaceholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = colors.textMuted
                            )
                        },
                        trailingIcon = {
                            if (filters.search.isNotEmpty()) {
                                FluidIconButton(onClick = { onUpdateFilters { it.copy(search = "") } }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = colors.textMuted
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.glassBorder,
                            focusedContainerColor = colors.glassInset,
                            unfocusedContainerColor = colors.glassInset
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("transactions_search_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Type Segmented Pills + Month Filter Dropdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.glassInset)
                                .border(1.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            listOf(
                                "all" to t.transactions.all,
                                "expense" to t.transactions.expense,
                                "income" to t.transactions.income
                            ).forEach { (key, label) ->
                                val active = filters.type == key
                                val bgColor by animateColorAsState(
                                    targetValue = if (active) colors.accent else colors.glassInset,
                                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                                    label = "txFilterTypeBg"
                                )
                                FluidSurface(
                                    onClick = { onUpdateFilters { it.copy(type = key) } },
                                    shape = RoundedCornerShape(11.dp),
                                    color = bgColor,
                                    border = null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (active) colors.onAccent else colors.textSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Box {
                            FluidSurface(
                                onClick = { monthDropdownOpen = true },
                                shape = RoundedCornerShape(14.dp),
                                color = colors.glassInset,
                                border = BorderStroke(1.dp, colors.glassBorder),
                                modifier = Modifier.height(44.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (filters.month == "all") {
                                            t.transactions.allMonths
                                        } else {
                                            formatMonthLabel(filters.month, short = true, lang = languageId)
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.textPrimary,
                                        maxLines = 1
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = monthDropdownOpen,
                                onDismissRequest = { monthDropdownOpen = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(t.transactions.allMonths) },
                                    onClick = {
                                        onUpdateFilters { it.copy(month = "all") }
                                        monthDropdownOpen = false
                                    }
                                )
                                availableMonths.forEach { mKey ->
                                    DropdownMenuItem(
                                        text = { Text(formatMonthLabel(mKey, short = false, lang = languageId)) },
                                        onClick = {
                                            onUpdateFilters { it.copy(month = mKey) }
                                            monthDropdownOpen = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Category Filter Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item(key = "cat_all") {
                            val selected = filters.category == "all"
                            CategoryFilterChip(
                                label = t.transactions.allCategories,
                                selected = selected,
                                onClick = { onUpdateFilters { it.copy(category = "all") } }
                            )
                        }
                        items(allCategories, key = { it }) { cat ->
                            CategoryFilterChip(
                                label = translateCategory(cat, languageId),
                                selected = filters.category == cat,
                                onClick = {
                                    onUpdateFilters {
                                        it.copy(category = if (it.category == cat) "all" else cat)
                                    }
                                },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }

            // Summary Header Bar
            item(key = "tx_summary") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val word = if (filtered.size == 1) {
                        t.transactions.transactionSingular
                    } else {
                        t.transactions.transactionPlural
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${filtered.size} $word",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textSecondary
                        )
                        if (hasActiveFilter) {
                            Text(
                                text = t.transactions.resetFilters,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.accentText,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onResetFilters)
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = "${t.transactions.net}: ${formatMoney(netTotal, currencyId, showSign = true, compact = true)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = if (netTotal >= 0) colors.income else colors.expense
                    )
                }
            }

            if (filtered.isEmpty()) {
                item(key = "tx_empty") {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = t.transactions.noMatches,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textMuted
                            )
                            if (hasActiveFilter) {
                                FluidOutlinedButton(onClick = onResetFilters) {
                                    Text(t.transactions.clearAllFilters)
                                }
                            }
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { tx ->
                    val isConfirming = confirmingDeleteId == tx.id
                    GlassCard(
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
                    ) {
                        TransactionRow(
                            tx = tx,
                            customCategories = customCategories,
                            currencyId = currencyId,
                            languageId = languageId,
                            onClick = { onEditTransaction(tx) },
                            onPreviewImage = onPreviewImage
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isConfirming) {
                                Text(
                                    text = t.transactions.deleteTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.expense,
                                    modifier = Modifier.weight(1f)
                                )
                                FluidSurface(
                                    onClick = { confirmingDeleteId = null },
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.glassInset
                                ) {
                                    Text(
                                        text = t.transactions.cancel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                FluidSurface(
                                    onClick = {
                                        onDeleteTransaction(tx)
                                        confirmingDeleteId = null
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.expense,
                                    border = null
                                ) {
                                    Text(
                                        text = t.transactions.delete,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = colors.onAccent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            } else {
                                FluidIconButton(
                                    onClick = { onEditTransaction(tx) },
                                    modifier = Modifier.minimumInteractiveComponentSize().size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = t.transactions.edit,
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                FluidIconButton(
                                    onClick = { confirmingDeleteId = tx.id },
                                    modifier = Modifier.minimumInteractiveComponentSize().size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = t.transactions.delete,
                                        tint = colors.expense.copy(alpha = 0.85f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "tx_bottom_spacer") { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MoneyTrackThemeTokens.colors
    val bgColor by animateColorAsState(
        targetValue = if (selected) colors.accentTintBg else colors.glassInset,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "catFilterChipBg"
    )
    FluidSurface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
        border = BorderStroke(1.dp, if (selected) colors.accentTintBorder else colors.glassBorder),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) colors.accentText else colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
