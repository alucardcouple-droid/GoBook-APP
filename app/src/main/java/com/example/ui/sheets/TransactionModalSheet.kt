package com.example.ui.sheets

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.getCategoriesForType
import com.example.data.resolveCategoryMeta
import com.example.model.CurrencyId
import com.example.model.CustomCategory
import com.example.model.LanguageId
import com.example.model.Transaction
import com.example.model.TransactionType
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.FluidButton
import com.example.ui.components.FluidIconButton
import com.example.ui.components.FluidOutlinedButton
import com.example.ui.components.FluidSurface
import com.example.ui.components.ImagePreviewDialog
import com.example.ui.components.fluidPressScale
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoneyTrackThemeTokens
import com.example.util.UITranslations
import com.example.util.decodeAvatarBitmap
import com.example.util.formatMoneyInputString
import com.example.util.getCurrencyConfig
import com.example.util.getTodayIso
import com.example.util.parseMoneyInput
import com.example.util.translateCategory
import com.example.util.validateTransactionInput
import kotlinx.coroutines.launch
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
    onCompressImage: suspend (Uri) -> Result<String>,
    onSave: (Long, TransactionType, String, String, String, String?, Transaction?) -> Unit,
    onDelete: (Transaction) -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    val cfg = remember(currencyId) { getCurrencyConfig(currencyId) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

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
    var attachedImageData by remember(editing) { mutableStateOf(editing?.imageData) }
    var isCompressingImage by remember { mutableStateOf(false) }
    var imageError by remember { mutableStateOf<String?>(null) }
    var showImagePreview by remember { mutableStateOf(false) }
    var fieldErrors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var confirmDelete by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isCompressingImage = true
            imageError = null
            onCompressImage(uri)
                .onSuccess { encoded ->
                    attachedImageData = encoded
                }
                .onFailure { err ->
                    imageError = err.message ?: "Could not attach image."
                }
            isCompressingImage = false
        }
    }

    val attachedBitmap = remember(attachedImageData) {
        attachedImageData?.let { decodeAvatarBitmap(it) }
    }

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
                Text(
                    text = if (editing != null) t.modals.editTransaction else t.modals.addTransaction,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                FluidIconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textMuted)
                }
            }

            // Type Toggle with fluid animated colors & tactile spring press
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .background(colors.glassInset)
                    .border(1.dp, colors.glassBorder, RoundedCornerShape(15.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    TransactionType.EXPENSE to t.transactions.expense,
                    TransactionType.INCOME to t.transactions.income
                ).forEach { (typeOption, label) ->
                    val active = txType == typeOption
                    val targetBg = if (active) {
                        if (typeOption == TransactionType.EXPENSE) colors.expense else colors.income
                    } else {
                        colors.glassInset
                    }
                    val animBg by animateColorAsState(
                        targetValue = targetBg,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "txTypeToggleBg"
                    )
                    val animText by animateColorAsState(
                        targetValue = if (active) colors.onAccent else colors.textSecondary,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "txTypeToggleText"
                    )

                    FluidSurface(
                        onClick = {
                            txType = typeOption
                            val list = getCategoriesForType(typeOption, customCategories)
                            if (!list.contains(selectedCategory)) {
                                selectedCategory = list.firstOrNull() ?: "Other"
                            }
                        },
                        shape = RoundedCornerShape(11.dp),
                        color = animBg,
                        border = null,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = animText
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
                        FluidSurface(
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
                        val chipBg by animateColorAsState(
                            targetValue = if (active) meta.accentColor.copy(alpha = 0.18f) else colors.glassInset,
                            animationSpec = spring(stiffness = Spring.StiffnessMedium),
                            label = "catChipBg"
                        )
                        val chipBorder by animateColorAsState(
                            targetValue = if (active) meta.accentColor else colors.glassBorder,
                            animationSpec = spring(stiffness = Spring.StiffnessMedium),
                            label = "catChipBorder"
                        )

                        FluidSurface(
                            onClick = { selectedCategory = cat },
                            shape = RoundedCornerShape(14.dp),
                            color = chipBg,
                            border = BorderStroke(1.dp, chipBorder)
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
                        FluidIconButton(onClick = { showDatePicker = true }) {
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

            // Photo / Receipt Attachment Section (Zero-permission Android Photo Picker)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = t.modals.receiptPhoto,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )

                AnimatedContent(
                    targetState = Triple(isCompressingImage, attachedBitmap != null, attachedImageData),
                    label = "txAttachmentState"
                ) { (compressing, hasBitmap, encodedData) ->
                    when {
                        compressing -> {
                            FluidSurface(
                                onClick = {},
                                enabled = false,
                                shape = RoundedCornerShape(18.dp),
                                color = colors.glassInset,
                                border = BorderStroke(1.dp, colors.accentTintBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = colors.accent,
                                        strokeWidth = 2.4.dp
                                    )
                                    Text(
                                        text = t.modals.compressingImage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }

                        hasBitmap && attachedBitmap != null && encodedData != null -> {
                            FluidSurface(
                                onClick = { showImagePreview = true },
                                shape = RoundedCornerShape(18.dp),
                                color = colors.glassInset,
                                border = BorderStroke(1.dp, colors.glassHighlightBorder.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tx_attached_image_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val thumbInteraction = remember { MutableInteractionSource() }
                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .fluidPressScale(thumbInteraction, pressedScale = 0.92f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(1.dp, colors.accentTintBorder, RoundedCornerShape(14.dp))
                                            .clickable(interactionSource = thumbInteraction, indication = null) {
                                                showImagePreview = true
                                            }
                                    ) {
                                        Image(
                                            bitmap = attachedBitmap.asImageBitmap(),
                                            contentDescription = t.modals.receiptPhoto,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(3.dp)
                                                .size(20.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(colors.background.copy(alpha = 0.72f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ZoomIn,
                                                contentDescription = t.modals.tapToPreview,
                                                tint = colors.accentText,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = t.modals.receiptPhoto,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = t.modals.tapToPreview,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.accentText
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FluidSurface(
                                            onClick = {
                                                imagePicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            color = colors.accentTintBg,
                                            border = BorderStroke(1.dp, colors.accentTintBorder),
                                            modifier = Modifier.testTag("tx_change_image_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PhotoCamera,
                                                    contentDescription = t.modals.changeImage,
                                                    tint = colors.accentText,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = t.modals.changeImage,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = colors.accentText
                                                )
                                            }
                                        }

                                        FluidIconButton(
                                            onClick = {
                                                attachedImageData = null
                                                imageError = null
                                            },
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(colors.expenseBg)
                                                .border(1.dp, colors.expense.copy(alpha = 0.35f), RoundedCornerShape(11.dp))
                                                .testTag("tx_remove_image_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = t.modals.removeImage,
                                                tint = colors.expense,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            FluidSurface(
                                onClick = {
                                    imagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(18.dp),
                                color = colors.glassInset,
                                border = BorderStroke(1.dp, colors.glassHighlightBorder.copy(alpha = 0.48f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tx_attach_image_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(colors.accentTintBg)
                                            .border(1.dp, colors.accentTintBorder, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AddPhotoAlternate,
                                            contentDescription = null,
                                            tint = colors.accentText,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = t.modals.attachImage,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = t.modals.attachmentHint,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                imageError?.let { err ->
                    Text(err, style = MaterialTheme.typography.labelSmall, color = colors.expense)
                }
            }

            // Submit Button
            FluidButton(
                onClick = {
                    val amountVal = parseMoneyInput(amountText, currencyId)
                    val errors = validateTransactionInput(amountVal, description, dateText, languageId)
                    if (errors.isNotEmpty()) {
                        fieldErrors = errors
                    } else {
                        onSave(
                            amountVal,
                            txType,
                            selectedCategory,
                            description.trim(),
                            dateText,
                            attachedImageData,
                            editing
                        )
                    }
                },
                enabled = !isCompressingImage,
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
                        FluidOutlinedButton(
                            onClick = { confirmDelete = false },
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Text(t.modals.keepRecord)
                        }
                        FluidButton(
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
                    FluidOutlinedButton(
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

    if (showImagePreview && attachedImageData != null) {
        ImagePreviewDialog(
            imageData = attachedImageData!!,
            title = description.ifBlank { t.modals.receiptPhoto },
            onDismiss = { showImagePreview = false }
        )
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
