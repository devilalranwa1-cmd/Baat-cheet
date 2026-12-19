package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.CallRecord
import com.example.data.HostProfile
import com.example.data.VirtualGift
import com.example.ui.components.CoinBalancePill
import com.example.ui.components.HostAvatar
import com.example.ui.components.avatarDrawableFor
import com.example.ui.components.formatDuration
import com.example.ui.components.formatFullDateTime
import com.example.ui.components.monogramColorsFor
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
import com.example.viewmodel.ActiveCallState

@Composable
fun CallsHistoryScreen(
    calls: List<CallRecord>,
    hosts: List<HostProfile>,
    coinBalance: Int,
    onOpenWallet: () -> Unit,
    onCallAgain: (HostProfile, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf("All") }
    val hostMap = remember(hosts) { hosts.associateBy { it.id } }
    val filtered = remember(calls, filter) {
        when (filter) {
            "Voice" -> calls.filter { it.callType == "VOICE" }
            "Video" -> calls.filter { it.callType == "VIDEO" }
            else -> calls
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepPlumCanvas)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.nav_calls),
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite
                )
                Text(
                    text = "Voice & video call history",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavenderText
                )
            }
            CoinBalancePill(coins = coinBalance, onClick = onOpenWallet)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Voice", "Video").forEach { tab ->
                val selected = filter == tab
                FilterChip(
                    selected = selected,
                    onClick = { filter = tab },
                    label = { Text(tab, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (tab == "Video") ElectricViolet else RoseCoral,
                        selectedLabelColor = PureWhite,
                        containerColor = ElevatedPlumCard,
                        labelColor = MutedLavenderText
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = SubtlePlumOutline,
                        selectedBorderColor = if (tab == "Video") ElectricViolet else RoseCoral
                    )
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = DimLavenderText,
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = stringResource(R.string.empty_calls_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )
                    Text(
                        text = stringResource(R.string.empty_calls_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLavenderText
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { record ->
                    val isVideo = record.callType == "VIDEO"
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ElevatedPlumCard,
                        border = BorderStroke(1.dp, SubtlePlumOutline.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HostAvatar(
                                name = record.hostName,
                                avatarKey = record.hostAvatarKey,
                                size = 50.dp
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = record.hostName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isVideo) Icons.Rounded.Videocam else Icons.Rounded.Call,
                                        contentDescription = null,
                                        tint = if (isVideo) ElectricViolet else EmeraldMint,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${if (isVideo) "Video" else "Voice"} • ${formatDuration(record.durationSeconds)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedLavenderText
                                    )
                                }
                                Text(
                                    text = "${formatFullDateTime(record.timestamp)} • -${record.coinsSpent} coins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (record.status == "ENDED_LOW_COINS") DangerRed else SunsetGold
                                )
                            }
                            val host = hostMap[record.hostId]
                            if (host != null && !host.blocked) {
                                IconButton(
                                    onClick = { onCallAgain(host, record.callType) },
                                    modifier = Modifier.testTag("call_again_${record.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(if (isVideo) ElectricViolet.copy(alpha = 0.2f) else EmeraldMint.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isVideo) Icons.Rounded.Videocam else Icons.Rounded.Call,
                                            contentDescription = "Call again",
                                            tint = if (isVideo) ElectricViolet else EmeraldMint,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveCallScreen(
    callState: ActiveCallState,
    coinBalance: Int,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleVideo: () -> Unit,
    onFlipCamera: () -> Unit,
    onSendGift: (VirtualGift) -> Unit,
    onOpenWallet: () -> Unit,
    onEndCall: () -> Unit
) {
    BackHandler { onEndCall() }

    val context = LocalContext.current
    val isVideo = callState.callType == "VIDEO"
    var showGiftSheet by remember { mutableStateOf(false) }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasCameraPermission by remember {
        mutableStateOf(
            !isVideo || ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasMicPermission = result[Manifest.permission.RECORD_AUDIO] ?: hasMicPermission
        if (isVideo) {
            hasCameraPermission = result[Manifest.permission.CAMERA] ?: hasCameraPermission
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "callPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "scale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "alpha"
    )

    val hostDrawable = avatarDrawableFor(callState.host.avatarKey)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0814))
    ) {
        // Video stage backdrop / ambient blurred portrait
        if (hostDrawable != null) {
            Image(
                painter = painterResource(id = hostDrawable),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .let { if (isVideo) it else it.blur(26.dp).alpha(0.32f) }
            )
        } else {
            val (start, end) = monogramColorsFor(callState.host.avatarKey)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(start.copy(alpha = 0.55f), DeepPlumCanvas, end.copy(alpha = 0.35f))))
            )
        }

        // Gradient readability scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xCC0D0814),
                            if (isVideo) Color(0x220D0814) else Color(0x990D0814),
                            Color(0xEC0D0814)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top metered status row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xBB1B1228),
                    border = BorderStroke(1.dp, SubtlePlumOutline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(EmeraldMint)
                        )
                        Text(
                            text = formatDuration(callState.elapsedSeconds),
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite
                        )
                    }
                }
                CoinBalancePill(coins = coinBalance, onClick = onOpenWallet)
            }

            Spacer(Modifier.height(10.dp))

            // Rate + demo disclosure chip
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xBB1F152D)
            ) {
                Text(
                    text = "Demo ${if (isVideo) "Video" else "Voice"} Call • ${callState.ratePerMinute} coins/min • Charged: ${callState.coinsCharged}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SunsetGoldBright,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            if (!hasMicPermission || (isVideo && !hasCameraPermission)) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    onClick = {
                        val perms = buildList {
                            add(Manifest.permission.RECORD_AUDIO)
                            if (isVideo) add(Manifest.permission.CAMERA)
                        }.toTypedArray()
                        permLauncher.launch(perms)
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = ElectricViolet.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, ElectricViolet)
                ) {
                    Text(
                        text = if (isVideo) "Tap to grant Camera & Mic permissions" else "Tap to grant Microphone permission",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            if (callState.lowCoinsWarning) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    onClick = onOpenWallet,
                    shape = RoundedCornerShape(14.dp),
                    color = DangerRed.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, DangerRed)
                ) {
                    Text(
                        text = "Low coin balance! Tap to recharge before next minute.",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (!isVideo) {
                // Pulsing voice call centerpiece
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(168.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(RoseCoral.copy(alpha = pulseAlpha))
                    )
                    HostAvatar(
                        name = callState.host.name,
                        avatarKey = callState.host.avatarKey,
                        size = 132.dp,
                        status = "ONLINE"
                    )
                }
                Spacer(Modifier.height(22.dp))
                Text(
                    text = callState.host.name,
                    style = MaterialTheme.typography.displaySmall,
                    color = PureWhite
                )
                Text(
                    text = "${callState.host.city} • ${callState.host.language}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLavenderText
                )
            } else {
                // Video host name badge at lower left + self-view PiP card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = callState.host.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )
                        Text(
                            text = if (callState.videoEnabled) "HD preview • ${callState.host.city}" else "Your camera is off",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavenderText
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ElevatedPlumHigh,
                        border = BorderStroke(1.5.dp, PureWhite.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .width(88.dp)
                            .height(122.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = if (callState.videoEnabled) Icons.Rounded.Person else Icons.Rounded.VideocamOff,
                                    contentDescription = "Your camera preview",
                                    tint = if (callState.videoEnabled) EmeraldMint else DimLavenderText,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = if (callState.videoEnabled) (if (callState.frontCamera) "Front" else "Back") else "Off",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedLavenderText
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Controls dock
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color(0xCC1C1429),
                border = BorderStroke(1.dp, SubtlePlumOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CallControlCircle(
                        icon = if (callState.muted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        label = if (callState.muted) "Unmute" else "Mute",
                        active = callState.muted,
                        onClick = onToggleMute,
                        tag = "call_mute_button"
                    )
                    if (isVideo) {
                        CallControlCircle(
                            icon = if (callState.videoEnabled) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                            label = "Video",
                            active = !callState.videoEnabled,
                            onClick = onToggleVideo,
                            tag = "call_video_toggle"
                        )
                        CallControlCircle(
                            icon = Icons.Rounded.Cameraswitch,
                            label = "Flip",
                            active = false,
                            onClick = onFlipCamera,
                            tag = "call_flip_button"
                        )
                    } else {
                        CallControlCircle(
                            icon = if (callState.speakerOn) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            label = "Speaker",
                            active = callState.speakerOn,
                            onClick = onToggleSpeaker,
                            tag = "call_speaker_button"
                        )
                    }
                    CallControlCircle(
                        icon = Icons.Rounded.CardGiftcard,
                        label = "Gift",
                        active = false,
                        tint = SunsetGold,
                        onClick = { showGiftSheet = true },
                        tag = "call_gift_button"
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = onEndCall,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(DangerRed)
                                .testTag("call_end_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CallEnd,
                                contentDescription = stringResource(R.string.action_end_call),
                                tint = PureWhite,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("End", style = MaterialTheme.typography.labelSmall, color = MutedLavenderText)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.demo_call_note),
                style = MaterialTheme.typography.labelSmall,
                color = DimLavenderText
            )
        }
    }

    if (showGiftSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGiftSheet = false },
            containerColor = ElevatedPlumCard
        ) {
            GiftPickerSheet(
                hostName = callState.host.name,
                coinBalance = coinBalance,
                onSelectGift = { gift ->
                    showGiftSheet = false
                    onSendGift(gift)
                },
                onRecharge = {
                    showGiftSheet = false
                    onOpenWallet()
                }
            )
        }
    }
}

@Composable
private fun CallControlCircle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    tint: Color = PureWhite,
    onClick: () -> Unit,
    tag: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(if (active) RoseCoral else ElevatedPlumHigh)
                .testTag(tag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedLavenderText)
    }
}
