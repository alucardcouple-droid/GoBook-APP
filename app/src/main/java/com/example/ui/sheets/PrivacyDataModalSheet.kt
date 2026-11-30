package com.example.ui.sheets

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.FluidButton
import com.example.ui.components.FluidIconButton
import com.example.ui.components.FluidOutlinedButton
import com.example.ui.components.FluidSurface
import com.example.ui.theme.MoneyTrackThemeTokens
import com.example.util.UITranslations
import com.example.util.getTodayIso

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyDataModalSheet(
    t: UITranslations,
    onDismiss: () -> Unit,
    onCreateBackupJson: () -> String?,
    onImportBackupJson: (String) -> Result<Int>,
    onRestoreSample: () -> Result<Unit>,
    onClearAll: () -> Result<Unit>
) {
    val colors = MoneyTrackThemeTokens.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var confirmClear by remember { mutableStateOf(false) }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val payload = onCreateBackupJson()
        if (payload == null) {
            feedback = false to "Wallet data is still loading."
            return@rememberLauncherForActivityResult
        }
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(payload.toByteArray(Charsets.UTF_8))
            } ?: error("Cannot write to selected destination.")
        }.onSuccess {
            feedback = true to "Backup JSON exported to your device."
        }.onFailure { err ->
            feedback = false to (err.message ?: "Failed to export backup.")
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: error("Could not read selected file.")
        }.onSuccess { text ->
            onImportBackupJson(text)
                .onSuccess { count -> feedback = true to "Restored $count transactions." }
                .onFailure { err -> feedback = false to (err.message ?: "Invalid backup JSON.") }
        }.onFailure { err ->
            feedback = false to (err.message ?: "Could not open selected file.")
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.glassSurfaceElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.accentTintBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.accentText)
                    }
                    Text(t.modals.privacyTitle, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                }
                FluidIconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textMuted)
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.glassInset,
                border = BorderStroke(1.dp, colors.glassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(t.modals.privacyBadge, style = MaterialTheme.typography.titleMedium, color = colors.accentText)
                    Text(t.modals.privacyDesc, style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                }
            }

            feedback?.let { (isOk, msg) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isOk) colors.accentTintBg else colors.expenseBg,
                    border = BorderStroke(1.dp, if (isOk) colors.accentTintBorder else colors.expense.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOk) colors.accentText else colors.expense,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            PrivacyActionRow(
                label = t.modals.exportJson,
                icon = Icons.Rounded.Download,
                onClick = {
                    exportJsonLauncher.launch("moneytrack-backup-${getTodayIso()}.json")
                }
            )

            PrivacyActionRow(
                label = t.modals.importJson,
                icon = Icons.Rounded.Upload,
                onClick = {
                    importJsonLauncher.launch(arrayOf("application/json", "text/plain"))
                }
            )

            PrivacyActionRow(
                label = t.modals.restoreSample,
                icon = Icons.Rounded.Restore,
                onClick = {
                    confirmClear = false
                    onRestoreSample()
                        .onSuccess { feedback = true to "Sample transactions and goals restored." }
                        .onFailure { feedback = false to (it.message ?: "Failed to restore sample data.") }
                }
            )

            if (confirmClear) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FluidOutlinedButton(
                        onClick = { confirmClear = false },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(t.transactions.cancel)
                    }
                    FluidButton(
                        onClick = {
                            confirmClear = false
                            onClearAll()
                                .onSuccess { feedback = true to "All wallet transactions cleared." }
                                .onFailure { feedback = false to (it.message ?: "Failed to clear.") }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.expense,
                            contentColor = colors.onAccent
                        ),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(t.modals.confirmClearAll, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                FluidSurface(
                    onClick = { confirmClear = true },
                    shape = RoundedCornerShape(16.dp),
                    color = colors.expenseBg,
                    border = BorderStroke(1.dp, colors.expense.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(t.modals.clearAllTx, style = MaterialTheme.typography.titleMedium, color = colors.expense)
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = colors.expense)
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyActionRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    FluidSurface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.glassInset,
        border = BorderStroke(1.dp, colors.glassBorder),
        modifier = Modifier.fillMaxWidth().height(50.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Icon(icon, contentDescription = null, tint = colors.accentText)
        }
    }
}
