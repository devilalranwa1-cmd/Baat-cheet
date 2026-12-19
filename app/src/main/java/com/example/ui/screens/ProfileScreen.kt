package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.HostProfile
import com.example.data.UserAccount
import com.example.ui.components.HostAvatar
import com.example.ui.components.SafetyGuidelinesDialog
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DarkInk
import com.example.ui.theme.DeepPlumCanvas
import com.example.ui.theme.DimLavenderText
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElevatedPlumCard
import com.example.ui.theme.ElevatedPlumHigh
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.MutedLavenderText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseCoral
import com.example.ui.theme.SubtlePlumOutline
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.SunsetGoldBright

@Composable
fun ProfileScreen(
    account: UserAccount,
    blockedHosts: List<HostProfile>,
    onSaveProfile: (
        displayName: String,
        city: String,
        language: String,
        bio: String,
        photoUri: String?,
        creatorModeEnabled: Boolean,
        hostSharePercent: Int
    ) -> Unit,
    onUnblockHost: (HostProfile) -> Unit,
    onOpenWallet: () -> Unit,
    onResetDemoData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var editing by remember { mutableStateOf(false) }
    var name by remember(account.displayName) { mutableStateOf(account.displayName) }
    var city by remember(account.city) { mutableStateOf(account.city) }
    var language by remember(account.language) { mutableStateOf(account.language) }
    var bio by remember(account.bio) { mutableStateOf(account.bio) }
    var photoUri by remember(account.photoUri) { mutableStateOf(account.photoUri) }
    var creatorMode by remember(account.creatorModeEnabled) { mutableStateOf(account.creatorModeEnabled) }
    var shareSlider by remember(account.hostSharePercent) { mutableFloatStateOf(account.hostSharePercent.toFloat()) }

    var showSafetyDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(account) {
        if (!editing) {
            name = account.displayName
            city = account.city
            language = account.language
            bio = account.bio
            photoUri = account.photoUri
            creatorMode = account.creatorModeEnabled
            shareSlider = account.hostSharePercent.toFloat()
        }
    }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Some providers grant session access only; still usable
            }
            photoUri = uri.toString()
            onSaveProfile(name, city, language, bio, photoUri, creatorMode, shareSlider.toInt())
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepPlumCanvas),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.nav_profile),
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite
                )
                TextButton(
                    onClick = { editing = !editing },
                    modifier = Modifier.testTag("edit_profile_toggle")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (editing) "Cancel" else "Edit")
                }
            }
        }

        // Avatar & summary card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ElevatedPlumCard,
                border = BorderStroke(1.dp, SubtlePlumOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("pick_profile_photo")
                    ) {
                        if (photoUri != null) {
                            AsyncImage(
                                model = photoUri,
                                contentDescription = "Your profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .border(2.dp, RoseCoral, CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(ElevatedPlumHigh)
                                    .border(2.dp, RoseCoral, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "Default profile icon",
                                    tint = MutedLavenderText,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(RoseCoral),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = "Change photo",
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (!editing) {
                        Text(
                            text = account.displayName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite
                        )
                        Text(
                            text = "${account.city} • ${account.language}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SunsetGoldBright
                        )
                        Text(
                            text = account.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLavenderText
                        )
                        Button(
                            onClick = onOpenWallet,
                            colors = ButtonDefaults.buttonColors(containerColor = SunsetGold, contentColor = DarkInk),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${account.coinBalance} Coins • Open Wallet & Earnings")
                        }
                    } else {
                        val fieldColors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoseCoral,
                            unfocusedBorderColor = SubtlePlumOutline,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Display Name") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                        )
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("City") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = language,
                            onValueChange = { language = it },
                            label = { Text("Preferred Language") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it },
                            label = { Text("About You") },
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onSaveProfile(name, city, language, bio, photoUri, creatorMode, shareSlider.toInt())
                                editing = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoseCoral),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_profile_button")
                        ) {
                            Text(stringResource(R.string.save))
                        }
                    }
                }
            }
        }

        // Monetization / Creator Mode & Commission Settings
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ElevatedPlumCard,
                border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = ElectricViolet)
                            Column {
                                Text("Host / Creator Mode", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Text(
                                    text = "Configure platform commission split",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedLavenderText
                                )
                            }
                        }
                        Switch(
                            checked = creatorMode,
                            onCheckedChange = { checked ->
                                creatorMode = checked
                                onSaveProfile(name, city, language, bio, photoUri, checked, shareSlider.toInt())
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PureWhite,
                                checkedTrackColor = ElectricViolet
                            )
                        )
                    }

                    val hostPct = shareSlider.toInt()
                    val platformPct = 100 - hostPct
                    Text(
                        text = "Revenue Split: Host $hostPct%  •  App Owner $platformPct%",
                        style = MaterialTheme.typography.labelMedium,
                        color = SunsetGoldBright
                    )
                    Slider(
                        value = shareSlider,
                        onValueChange = { shareSlider = it },
                        onValueChangeFinished = {
                            onSaveProfile(name, city, language, bio, photoUri, creatorMode, shareSlider.toInt())
                        },
                        valueRange = 50f..85f,
                        steps = 6,
                        colors = SliderDefaults.colors(
                            thumbColor = SunsetGold,
                            activeTrackColor = SunsetGold,
                            inactiveTrackColor = ElevatedPlumHigh
                        )
                    )
                    Text(
                        text = "Adjusting this updates your Platform Earnings Dashboard in the Coins tab immediately.",
                        style = MaterialTheme.typography.labelSmall,
                        color = DimLavenderText
                    )
                }
            }
        }

        // Blocked hosts section
        item {
            Text(
                text = "Blocked Hosts (${blockedHosts.size})",
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite
            )
        }
        if (blockedHosts.isEmpty()) {
            item {
                Text(
                    text = "No blocked profiles.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DimLavenderText
                )
            }
        } else {
            items(blockedHosts, key = { it.id }) { host ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ElevatedPlumCard,
                    border = BorderStroke(1.dp, SubtlePlumOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HostAvatar(name = host.name, avatarKey = host.avatarKey, size = 40.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(host.name, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                            Text(host.city, style = MaterialTheme.typography.labelSmall, color = DimLavenderText)
                        }
                        OutlinedButton(onClick = { onUnblockHost(host) }) {
                            Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.action_unblock))
                        }
                    }
                }
            }
        }

        // Safety & Reset Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showSafetyDialog = true },
                    border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Safety", color = PureWhite)
                }
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset Demo", color = DangerRed)
                }
            }
        }
    }

    if (showSafetyDialog) {
        SafetyGuidelinesDialog(onDismiss = { showSafetyDialog = false })
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = ElevatedPlumHigh,
            title = { Text("Reset Local Demo Data?") },
            text = { Text("This clears chats, call history, transactions, and resets your balance to 150 welcome bonus coins.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetDemoData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
