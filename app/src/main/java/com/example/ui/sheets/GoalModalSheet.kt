package com.example.ui.sheets

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import com.example.data.CATEGORY_COLOR_PALETTE
import com.example.model.CategoryColorId
import com.example.model.CurrencyId
import com.example.model.SavingsGoal
import com.example.ui.components.FluidButton
import com.example.ui.components.FluidIconButton
import com.example.ui.components.FluidOutlinedButton
import com.example.ui.components.FluidSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoneyTrackThemeTokens
import com.example.util.UITranslations
import com.example.util.calculateGoalProgress
import com.example.util.formatMoney
import com.example.util.formatMoneyInputString
import com.example.util.getCurrencyConfig
import com.example.util.parseMoneyInput
import com.example.util.validateSavingsGoalInput
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GoalModalSheet(
    editing: SavingsGoal?,
    currencyId: CurrencyId,
    t: UITranslations,
    onDismiss: () -> Unit,
    onSaveGoal: (String, Long, Long, String?, CategoryColorId, SavingsGoal?) -> Unit,
    onContribute: (SavingsGoal, String, Long, Boolean) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    val cfg = remember(currencyId) { getCurrencyConfig(currencyId) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var activeTab by remember(editing) {
        mutableStateOf(if (editing != null) "contribute" else "edit")
    }
    var contributeMode by remember(editing) { mutableStateOf("add") }
    var deltaInput by remember(editing) { mutableStateOf("") }
    var alsoRecordTx by remember(editing) { mutableStateOf(true) }
    var contributeError by remember { mutableStateOf<String?>(null) }

    var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
    var targetInput by remember(editing, currencyId) {
        mutableStateOf(
            if (editing != null) {
                formatMoneyInputString(editing.targetAmount.toString(), currencyId)
            } else {
                cfg.defaultGoalTarget
            }
        )
    }
    var savedInput by remember(editing, currencyId) {
        mutableStateOf(
            if (editing != null && editing.savedAmount > 0L) {
                formatMoneyInputString(editing.savedAmount.toString(), currencyId)
            } else {
                ""
            }
        )
    }
    var targetDate by remember(editing) { mutableStateOf(editing?.targetDate ?: "") }
    var selectedColor by remember(editing) { mutableStateOf(editing?.colorId ?: CategoryColorId.EMERALD) }
    var fieldErrors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var confirmDelete by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.glassSurfaceElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = editing?.name ?: t.modals.newGoal,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = if (editing != null) t.modals.goalSubtitleEdit else t.modals.goalSubtitleNew,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted
                    )
                }
                FluidIconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textMuted)
                }
            }

            if (editing != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.glassInset)
                        .border(1.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "contribute" to t.modals.addWithdraw,
                        "edit" to t.modals.editTarget
                    ).forEach { (tabKey, label) ->
                        val active = activeTab == tabKey
                        val tabBg by animateColorAsState(
                            targetValue = if (active) colors.accent else colors.glassInset,
                            animationSpec = spring(stiffness = Spring.StiffnessMedium),
                            label = "goalTabBg"
                        )
                        FluidSurface(
                            onClick = { activeTab = tabKey },
                            shape = RoundedCornerShape(11.dp),
                            color = tabBg,
                            border = null,
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (active) colors.onAccent else colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            if (editing != null && activeTab == "contribute") {
                val progress = remember(editing) { calculateGoalProgress(editing) }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.glassInset,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(t.modals.currentSaved, style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
                            Text(
                                text = "${progress.percentage}%",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = colors.accentText
                            )
                        }
                        Text(
                            text = "${formatMoney(editing.savedAmount, currencyId)} ${t.home.of} ${formatMoney(editing.targetAmount, currencyId, compact = true)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = colors.textPrimary
                        )
                        val animProgress by animateFloatAsState(
                            targetValue = (progress.percentage / 100f).coerceIn(0f, 1f),
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "goalSheetProgress"
                        )
                        LinearProgressIndicator(
                            progress = { animProgress },
                            color = colors.accent,
                            trackColor = colors.divider,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "add" to t.modals.addSavings,
                        "withdraw" to t.modals.withdraw
                    ).forEach { (mKey, label) ->
                        val active = contributeMode == mKey
                        FluidSurface(
                            onClick = {
                                contributeMode = mKey
                                contributeError = null
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) {
                                if (mKey == "add") colors.incomeBg else colors.expenseBg
                            } else {
                                colors.glassInset
                            },
                            border = BorderStroke(
                                1.dp,
                                if (active) (if (mKey == "add") colors.income else colors.expense) else colors.glassBorder
                            ),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) {
                                        if (mKey == "add") colors.income else colors.expense
                                    } else {
                                        colors.textSecondary
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = deltaInput,
                    onValueChange = { raw ->
                        deltaInput = formatMoneyInputString(raw, currencyId)
                        contributeError = null
                    },
                    label = { Text(t.modals.amount) },
                    prefix = { Text("${cfg.symbol} ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = contributeError != null,
                    modifier = Modifier.fillMaxWidth()
                )
                contributeError?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = colors.expense)
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cfg.quickGoalAmounts.forEach { preset ->
                        FluidSurface(
                            onClick = {
                                val next = parseMoneyInput(deltaInput, currencyId) + preset.value
                                deltaInput = formatMoneyInputString(next.toString(), currencyId)
                                contributeError = null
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

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { alsoRecordTx = !alsoRecordTx }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = alsoRecordTx,
                        onCheckedChange = { alsoRecordTx = it }
                    )
                    Text(
                        text = t.modals.alsoRecordTx,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }

                FluidButton(
                    onClick = {
                        val delta = parseMoneyInput(deltaInput, currencyId)
                        if (delta <= 0L) {
                            contributeError = t.validation.amountPositive
                        } else if (contributeMode == "withdraw" && delta > editing.savedAmount) {
                            contributeError = t.validation.withdrawExceeds
                        } else {
                            onContribute(editing, contributeMode, delta, alsoRecordTx)
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(
                        text = if (contributeMode == "add") t.modals.saveContribution else t.modals.confirmWithdrawal,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            } else {
                // Create or Edit Target form
                OutlinedTextField(
                    value = name,
                    onValueChange = { raw ->
                        name = raw.take(40)
                        fieldErrors = fieldErrors - "name"
                    },
                    label = { Text(t.modals.goalName) },
                    singleLine = true,
                    isError = fieldErrors.containsKey("name"),
                    modifier = Modifier.fillMaxWidth().testTag("goal_name_input")
                )
                fieldErrors["name"]?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = colors.expense)
                }

                OutlinedTextField(
                    value = targetInput,
                    onValueChange = { raw ->
                        targetInput = formatMoneyInputString(raw, currencyId)
                        fieldErrors = fieldErrors - "targetAmount"
                    },
                    label = { Text(t.modals.target) },
                    prefix = { Text("${cfg.symbol} ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = fieldErrors.containsKey("targetAmount"),
                    modifier = Modifier.fillMaxWidth()
                )
                fieldErrors["targetAmount"]?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = colors.expense)
                }

                OutlinedTextField(
                    value = savedInput,
                    onValueChange = { raw ->
                        savedInput = formatMoneyInputString(raw, currencyId)
                        fieldErrors = fieldErrors - "savedAmount"
                    },
                    label = { Text(t.modals.savedSoFar) },
                    prefix = { Text("${cfg.symbol} ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = fieldErrors.containsKey("savedAmount"),
                    modifier = Modifier.fillMaxWidth()
                )
                fieldErrors["savedAmount"]?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = colors.expense)
                }

                OutlinedTextField(
                    value = targetDate,
                    onValueChange = { targetDate = it.take(10) },
                    label = { Text(t.modals.targetDateOptional) },
                    trailingIcon = {
                        FluidIconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = "Pick target date", tint = colors.accentText)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(t.modals.color, style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CATEGORY_COLOR_PALETTE.values.forEach { spec ->
                            val active = selectedColor == spec.id
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(spec.accentHex)
                                    .border(
                                        width = if (active) 3.dp else 0.dp,
                                        color = if (active) colors.textPrimary else spec.accentHex,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColor = spec.id }
                            )
                        }
                    }
                }

                FluidButton(
                    onClick = {
                        val targetVal = parseMoneyInput(targetInput, currencyId)
                        val savedVal = parseMoneyInput(savedInput, currencyId)
                        val errs = validateSavingsGoalInput(name, targetVal, savedVal)
                        if (errs.isNotEmpty()) {
                            fieldErrors = errs
                        } else {
                            onSaveGoal(name, targetVal, savedVal, targetDate.trim(), selectedColor, editing)
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_goal_button")
                ) {
                    Text(
                        text = if (editing != null) t.modals.saveGoalChanges else t.modals.createSavingsGoal,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                if (editing != null) {
                    if (confirmDelete) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FluidOutlinedButton(
                                onClick = { confirmDelete = false },
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Text(t.modals.keepGoal)
                            }
                            FluidButton(
                                onClick = { onDeleteGoal(editing.id) },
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
                        FluidOutlinedButton(
                            onClick = { confirmDelete = true },
                            border = BorderStroke(1.dp, colors.expense.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.expense),
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(t.modals.deleteGoal)
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = runCatching {
            LocalDate.parse(targetDate).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }.getOrNull()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            targetDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()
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
