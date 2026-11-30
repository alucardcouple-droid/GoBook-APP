package com.example.ui.sheets

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.RotateLeft
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CloudSyncRepository
import com.example.model.CloudUserProfile
import com.example.model.SharedLedger
import com.example.ui.components.AvatarBadge
import com.example.ui.components.FluidButton
import com.example.ui.components.FluidIconButton
import com.example.ui.components.FluidOutlinedButton
import com.example.ui.components.FluidSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoneyTrackThemeTokens
import com.example.util.FAMILY_AVATAR_PRESETS
import com.example.util.PERSONAL_AVATAR_PRESETS
import com.example.util.UITranslations
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSyncModalSheet(
    profile: CloudUserProfile,
    ledger: SharedLedger,
    personalAvatar: String,
    familyAvatar: String,
    t: UITranslations,
    onDismiss: () -> Unit,
    onSignOut: () -> Unit,
    onUpdatePersonalPreset: suspend (String) -> Result<Unit>,
    onUpdatePersonalPhotoUri: suspend (Uri) -> Result<Unit>,
    onUpdateFamilyPreset: suspend (String) -> Result<Unit>,
    onUpdateFamilyPhotoUri: suspend (Uri) -> Result<Unit>,
    onRenameLedger: suspend (String) -> Result<Unit>,
    onRotateInviteCode: suspend () -> Result<String>,
    onJoinByCode: suspend (String) -> Result<Pair<String, String>>,
    onSwitchToPersonal: suspend () -> Result<Unit>,
    onLeaveShared: suspend () -> Result<Unit>
) {
    val colors = MoneyTrackThemeTokens.colors
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var actionBusy by remember { mutableStateOf(false) }
    var actionError by remember { mutableStateOf<String?>(null) }
    var actionSuccess by remember { mutableStateOf<String?>(null) }
    var isEditingName by remember { mutableStateOf(false) }
    var nameInput by remember(ledger.name) { mutableStateOf(ledger.name) }
    var joinInput by remember { mutableStateOf("") }
    var copiedCode by remember { mutableStateOf(false) }

    val personalPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            actionBusy = true
            actionError = null
            actionSuccess = null
            onUpdatePersonalPhotoUri(uri)
                .onSuccess { actionSuccess = "Personal profile picture updated." }
                .onFailure { actionError = it.message ?: "Could not upload photo." }
            actionBusy = false
        }
    }

    val familyPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            actionBusy = true
            actionError = null
            actionSuccess = null
            onUpdateFamilyPhotoUri(uri)
                .onSuccess { actionSuccess = "Family profile picture updated." }
                .onFailure { actionError = it.message ?: "Could not upload photo." }
            actionBusy = false
        }
    }

    val isOwner = ledger.ownerId == profile.uid
    val isViewingExternalShared = profile.activeLedgerId != profile.personalLedgerId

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
                        Icon(Icons.Rounded.Group, contentDescription = null, tint = colors.accentText)
                    }
                    Column {
                        Text(t.modals.profileTitle, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        Text("Real-time cloud sync enabled", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                    }
                }
                FluidIconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textMuted)
                }
            }

            actionError?.let {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.expenseBg,
                    border = BorderStroke(1.dp, colors.expense.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = colors.expense, modifier = Modifier.padding(12.dp))
                }
            }

            actionSuccess?.let {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.accentTintBg,
                    border = BorderStroke(1.dp, colors.accentTintBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = colors.accentText, modifier = Modifier.padding(12.dp))
                }
            }

            // Personal Picture Editor
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.glassInset,
                border = BorderStroke(1.dp, colors.glassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AvatarBadge(value = personalAvatar, fallbackType = "personal", label = profile.displayName, size = 48.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Personal Profile Picture", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Text("Shown on your profile & member badge", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            FluidSurface(
                                onClick = {
                                    personalPhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = colors.glassSurface,
                                border = BorderStroke(1.dp, colors.glassBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(16.dp))
                                    Text("Photo", style = MaterialTheme.typography.labelMedium, color = colors.accentText)
                                }
                            }
                            if (personalAvatar != "preset:p-emerald") {
                                FluidIconButton(
                                    onClick = {
                                        scope.launch {
                                            actionBusy = true
                                            onUpdatePersonalPreset("preset:p-emerald")
                                            actionBusy = false
                                        }
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.RotateLeft, contentDescription = "Reset personal avatar", tint = colors.textMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PERSONAL_AVATAR_PRESETS.forEach { preset ->
                                val active = personalAvatar == preset.id
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .border(
                                            width = if (active) 2.dp else 0.dp,
                                            color = if (active) colors.textPrimary else colors.glassInset,
                                            shape = CircleShape
                                        )
                                        .clickable(enabled = !actionBusy) {
                                            scope.launch {
                                                actionBusy = true
                                                onUpdatePersonalPreset(preset.id)
                                                actionBusy = false
                                            }
                                        }
                                        .padding(2.dp)
                                ) {
                                    AvatarBadge(value = preset.id, size = 28.dp)
                                }
                            }
                        }
                    }
                }
            }

            // Family Picture Editor
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.glassInset,
                border = BorderStroke(1.dp, colors.glassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AvatarBadge(value = familyAvatar, fallbackType = "family", label = ledger.name, size = 48.dp, isCircle = false)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Family Profile Picture", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Text("Shared with everyone in this wallet", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            FluidSurface(
                                onClick = {
                                    familyPhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = colors.glassSurface,
                                border = BorderStroke(1.dp, colors.glassBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(16.dp))
                                    Text("Photo", style = MaterialTheme.typography.labelMedium, color = colors.accentText)
                                }
                            }
                            if (familyAvatar != "preset:f-home") {
                                FluidIconButton(
                                    onClick = {
                                        scope.launch {
                                            actionBusy = true
                                            onUpdateFamilyPreset("preset:f-home")
                                            actionBusy = false
                                        }
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.RotateLeft, contentDescription = "Reset family avatar", tint = colors.textMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FAMILY_AVATAR_PRESETS.forEach { preset ->
                                val active = familyAvatar == preset.id
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .border(
                                            width = if (active) 2.dp else 0.dp,
                                            color = if (active) colors.textPrimary else colors.glassInset,
                                            shape = CircleShape
                                        )
                                        .clickable(enabled = !actionBusy) {
                                            scope.launch {
                                                actionBusy = true
                                                onUpdateFamilyPreset(preset.id)
                                                actionBusy = false
                                            }
                                        }
                                        .padding(2.dp)
                                ) {
                                    AvatarBadge(value = preset.id, size = 28.dp)
                                }
                            }
                        }
                    }
                }
            }

            // Account Summary + Sign Out
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.glassInset,
                border = BorderStroke(1.dp, colors.glassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        AvatarBadge(value = personalAvatar, fallbackType = "personal", label = profile.displayName, size = 40.dp)
                        Column {
                            Text(profile.displayName, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(profile.email, style = MaterialTheme.typography.bodySmall, color = colors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    FluidOutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(t.modals.signOut)
                    }
                }
            }

            // Active Wallet Details, Members, and Invite Code
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.glassInset,
                border = BorderStroke(1.dp, colors.glassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (isEditingName) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it.take(60) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            FluidButton(
                                enabled = !actionBusy && nameInput.trim().isNotEmpty(),
                                onClick = {
                                    scope.launch {
                                        actionBusy = true
                                        actionError = null
                                        onRenameLedger(nameInput.trim())
                                            .onSuccess { isEditingName = false }
                                            .onFailure { actionError = it.message }
                                        actionBusy = false
                                    }
                                }
                            ) {
                                Text("Save")
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                AvatarBadge(value = familyAvatar, fallbackType = "family", label = ledger.name, size = 34.dp, isCircle = false)
                                Column {
                                    Text("Active Wallet", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                                    Text(ledger.name, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            TextButton(onClick = { isEditingName = true }) {
                                Text("Rename", color = colors.accentText)
                            }
                        }
                    }

                    HorizontalDivider(color = colors.divider)

                    Text("Synced Members (${ledger.memberUids.size}/5)", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ledger.memberUids.forEach { mUid ->
                            val memberName = ledger.memberProfiles[mUid] ?: "Member"
                            val roleLabel = if (mUid == ledger.ownerId) "Owner" else "Editor"
                            val isSelf = mUid == profile.uid
                            val memberAvatar = ledger.memberAvatars[mUid] ?: if (isSelf) personalAvatar else null
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    AvatarBadge(value = memberAvatar, fallbackType = "personal", label = memberName, size = 26.dp)
                                    Text(
                                        text = if (isSelf) "$memberName (You)" else memberName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(roleLabel, style = MaterialTheme.typography.labelSmall, color = colors.accentText)
                            }
                        }
                    }

                    HorizontalDivider(color = colors.divider)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Invite Code for Family", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                        if (isOwner) {
                            TextButton(
                                enabled = !actionBusy,
                                onClick = {
                                    scope.launch {
                                        actionBusy = true
                                        actionError = null
                                        onRotateInviteCode()
                                            .onSuccess { actionSuccess = "Generated a fresh invite code." }
                                            .onFailure { actionError = it.message }
                                        actionBusy = false
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Code")
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = ledger.inviteCode,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colors.accentText,
                                modifier = Modifier.testTag("ledger_invite_code")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FluidSurface(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(ledger.inviteCode))
                                        copiedCode = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.glassInset
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (copiedCode) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                            contentDescription = "Copy invite code",
                                            tint = colors.accentText,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(if (copiedCode) "Copied" else "Copy", style = MaterialTheme.typography.labelSmall, color = colors.textPrimary)
                                    }
                                }

                                FluidSurface(
                                    onClick = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "Join our shared MoneyTrack family wallet (${ledger.name}) with invite code: ${ledger.inviteCode}"
                                            )
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share Invite Code"))
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.accentTintBg
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = "Share code", tint = colors.accentText, modifier = Modifier.size(14.dp))
                                        Text("Share", style = MaterialTheme.typography.labelSmall, color = colors.accentText)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Join Another Shared Wallet
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.glassInset,
                border = BorderStroke(1.dp, colors.glassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Join a Family Wallet by Invite Code", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = joinInput,
                            onValueChange = { joinInput = CloudSyncRepository.normalizeInviteCode(it) },
                            placeholder = { Text("MT7X9K2P") },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        FluidButton(
                            enabled = !actionBusy && joinInput.length >= 6,
                            onClick = {
                                scope.launch {
                                    actionBusy = true
                                    actionError = null
                                    actionSuccess = null
                                    onJoinByCode(joinInput)
                                        .onSuccess { (_, name) ->
                                            joinInput = ""
                                            actionSuccess = "Joined \"$name\"! Live sync active."
                                        }
                                        .onFailure { actionError = it.message ?: "Could not join wallet." }
                                    actionBusy = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accent,
                                contentColor = colors.onAccent
                            ),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("Join")
                        }
                    }
                }
            }

            if (isViewingExternalShared) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FluidOutlinedButton(
                        enabled = !actionBusy,
                        onClick = {
                            scope.launch {
                                actionBusy = true
                                onSwitchToPersonal()
                                    .onSuccess { actionSuccess = "Switched to your personal wallet." }
                                    .onFailure { actionError = it.message }
                                actionBusy = false
                            }
                        },
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Text("My Personal Wallet")
                    }
                    FluidOutlinedButton(
                        enabled = !actionBusy,
                        border = BorderStroke(1.dp, colors.expense.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.expense),
                        onClick = {
                            scope.launch {
                                actionBusy = true
                                onLeaveShared()
                                    .onSuccess { actionSuccess = "Left shared wallet." }
                                    .onFailure { actionError = it.message }
                                actionBusy = false
                            }
                        },
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Text("Leave Wallet")
                    }
                }
            }
        }
    }
}
