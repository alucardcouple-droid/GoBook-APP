package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.unit.dp
import com.example.data.getCategoriesForType
import com.example.data.resolveCategoryMeta
import com.example.model.CurrencyId
import com.example.model.CustomCategory
import com.example.model.LanguageId
import com.example.model.Transaction
import com.example.model.TransactionType
import com.example.ui.components.CategoryIconBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoneyTrackThemeTokens
import com.example.util.UITranslations
import com.example.util.formatMoneyInputString
import com.example.util.getCurrencyConfig
import com.example.util.getTodayIso
import com.example.util.parseMoneyInput
import com.example.util.translateCategory
import com.example.util.validateTransactionInput
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionModalSheet(
    editing: Transaction?,
    defaultType: TransactionType,
    customCategories: List<CustomCategory>,
    currencyId: CurrencyId,
    languageId: LanguageId,
    t: UITranslations,
    onDismiss: () -> Unit,
    onSave: (Long, TransactionType, String, String, String, Transaction?) -> Unit,
    onDelete: (Transaction) -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    val cfg = remember(currencyId) { getCurrencyConfig(currencyId) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var txType by remember(editing, defaultType) {
        mutableStateOf(editing?.transactionType ?: defaultType)
    }
    var amountText by remember(editing, currencyId) {
        mutableStateOf(
            if (editing != null) formatMoneyInputString(editing.amount.toString(), currencyId) else ""
        )
    }
    val categoriesForType = remember(txType, customCategories) {
        getCategoriesForType(txType, customCategories)
    }
    var selectedCategory by remember(editing, txType, customCategories) {
        mutableStateOf(
            if (editing != null && categoriesForType.contains(editing.category)) {
                editing.category
            } else {
                categoriesForType.firstOrNull() ?: "Other"
            }
        )
    }
    var description by remember(editing) { mutableStateOf(editing?.description ?: "") }
    var dateText by remember(editing) { mutableStateOf(editing?.date ?: getTodayIso()) }
    var fieldErrors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var confirmDelete by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.glassSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editing != null) t.modals.editTransaction else t.modals.addTransaction,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textMuted)
                }
            }

            // Type Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.glassInset)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    TransactionType.EXPENSE to t.transactions.expense,
                    TransactionType.INCOME to t.transactions.income
                ).forEach { (typeOption, label) ->
                    val active = txType == typeOption
                    val activeBg = if (typeOption == TransactionType.EXPENSE) colors.expense else colors.income
                    Surface(
                        onClick = {
                            txType = typeOption
                            val list = getCategoriesForType(typeOption, customCategories)
                            if (!list.contains(selectedCategory)) {
                                selectedCategory = list.firstOrNull() ?: "Other"
                            }
                        },
                        shape = RoundedCornerShape(11.dp),
                        color = if (active) activeBg else colors.glassInset,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (active) colors.onAccent else colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Amount Input + Quick Amount Presets
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        amountText = formatMoneyInputString(raw, currencyId)
                        fieldErrors = fieldErrors - "amount"
                    },
                    label = { Text(t.modals.amount) },
                    prefix = { Text("${cfg.symbol} ") },
                    textStyle = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = fieldErrors.containsKey("amount"),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_amount_input")
                )
                fieldErrors["amount"]?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = colors.expense)
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cfg.quickTxAmounts.forEach { preset ->
                        Surface(
                            onClick = {
                                val current = parseMoneyInput(amountText, currencyId)
                                val next = current + preset.value
                                amountText = formatMoneyInputString(next.toString(), currencyId)
                                fieldErrors = fieldErrors - "amount"
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = colors.accentTintBg,
                            border = BorderStroke(1.dp, colors.accentTintBorder)
                        ) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = colors.accentText,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Category Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = t.modals.category,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoriesForType.forEach { cat ->
                        val active = selectedCategory == cat
                        val meta = resolveCategoryMeta(cat, customCategories)
                        Surface(
                            onClick = { selectedCategory = cat },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) meta.accentColor.copy(alpha = 0.18f) else colors.glassInset,
                            border = BorderStroke(
                                1.dp,
                                if (active) meta.accentColor else colors.glassBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CategoryIconBadge(
                                    category = cat,
                                    customCategories = customCategories,
                                    size = 24.dp
                                )
                                Text(
                                    text = translateCategory(cat, languageId),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (active) colors.textPrimary else colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Description
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = description,
                    onValueChange = { raw ->
                        description = raw.take(80)
                        fieldErrors = fieldErrors - "description"
                    },
                    label = { Text(t.modals.description) },
                    singleLine = true,
                    isError = fieldErrors.containsKey("description"),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_description_input")
                )
                fieldErrors["description"]?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = colors.expense)
                }
            }

            // Date
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { raw ->
                        dateText = raw.take(10)
                        fieldErrors = fieldErrors - "date"
                    },
                    label = { Text(t.modals.date) },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "Pick date",
                                tint = colors.accentText
                            )
                        }
                    },
                    singleLine = true,
                    isError = fieldErrors.containsKey("date"),
                    modifier = Modifier.fillMaxWidth()
                )
                fieldErrors["date"]?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = colors.expense)
                }
            }

            // Submit Button
            Button(
                onClick = {
                    val amountVal = parseMoneyInput(amountText, currencyId)
                    val errors = validateTransactionInput(amountVal, description, dateText, languageId)
                    if (errors.isNotEmpty()) {
                        fieldErrors = errors
                    } else {
                        onSave(amountVal, txType, selectedCategory, description.trim(), dateText, editing)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.onAccent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_transaction_button")
            ) {
                Text(
                    text = if (editing != null) t.modals.saveChanges else t.modals.saveTransaction,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            if (editing != null) {
                if (confirmDelete) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { confirmDelete = false },
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Text(t.modals.keepRecord)
                        }
                        Button(
                            onClick = { onDelete(editing) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.expense,
                                contentColor = colors.onAccent
                            ),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Text(t.modals.confirmDelete)
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = { confirmDelete = true },
                        border = BorderStroke(1.dp, colors.expense.copy(alpha = 0.4f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.expense),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(t.modals.deleteTransaction)
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = runCatching {
            LocalDate.parse(dateText).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }.getOrNull()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            dateText = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()
                            fieldErrors = fieldErrors - "date"
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(t.modals.saveChanges)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(t.transactions.cancel)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
