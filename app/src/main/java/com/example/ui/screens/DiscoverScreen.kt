package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HostProfile
import com.example.ui.components.CoinBalancePill
import com.example.ui.components.HostAvatar
import com.example.ui.components.SafetyGuidelinesDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.VerifiedIcon
import com.example.ui.components.avatarDrawableFor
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

private val discoverFilters = listOf("All", "Online", "Hindi", "Regional", "New", "Favorites")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    hosts: List<HostProfile>,
    coinBalance: Int,
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    onOpenWallet: () -> Unit,
    onOpenChat: (HostProfile) -> Unit,
    onStartVoiceCall: (HostProfile) -> Unit,
    onStartVideoCall: (HostProfile) -> Unit,
    onToggleFavorite: (HostProfile) -> Unit,
    onBlockHost: (HostProfile) -> Unit,
    onReportHost: (HostProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedHost by remember { mutableStateOf<HostProfile?>(null) }
    var showSafetyDialog by remember { mutableStateOf(false) }

    val filteredHosts = remember(hosts, selectedFilter) {
        hosts.filter { !it.blocked }.filter { host ->
            when (selectedFilter) {
                "Online" -> host.status == "ONLINE"
                "Hindi" -> host.category == "Hindi" || host.language.contains("Hindi", true)
                "Regional" -> host.category == "Regional"
                "New" -> host.category == "New"
                "Favorites" -> host.favorite
                else -> true
            }
        }
    }

    // Keep bottom sheet synced with latest DB state (e.g. favorite toggle)
    val sheetHost = selectedHost?.let { current ->
        hosts.firstOrNull { it.id == current.id && !it.blocked }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepPlumCanvas)
    ) {
        // Sleek top header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_app_logo),
                    contentDescription = "BaatCheet logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )
                    Text(
                        text = "${hosts.count { !it.blocked && it.status == "ONLINE" }} hosts online now",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldMint
                    )
                }
            }
            CoinBalancePill(coins = coinBalance, onClick = onOpenWallet)
            IconButton(
                onClick = { showSafetyDialog = true },
                modifier = Modifier.testTag("safety_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = stringResource(R.string.safety_title),
                    tint = EmeraldMint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                HeroPromoBanner(onRechargeClick = onOpenWallet)
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(discoverFilters) { filter ->
                        val selected = selectedFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { onFilterSelected(filter) },
                            label = {
                                Text(
                                    text = filter,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoseCoral,
                                selectedLabelColor = PureWhite,
                                containerColor = ElevatedPlumCard,
                                labelColor = MutedLavenderText
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SubtlePlumOutline,
                                selectedBorderColor = RoseCoral
                            ),
                            modifier = Modifier.testTag("filter_chip_${filter.lowercase()}")
                        )
                    }
                }
            }

            if (filteredHosts.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = DimLavenderText,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = if (selectedFilter == "Favorites") "No favorite hosts yet" else "No hosts match this filter",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "Tap the heart on any profile or switch back to All.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLavenderText
                        )
                    }
                }
            } else {
                items(filteredHosts, key = { it.id }) { host ->
                    HostDiscoveryCard(
                        host = host,
                        onClick = { selectedHost = host },
                        onToggleFavorite = { onToggleFavorite(host) },
                        onQuickVoice = { onStartVoiceCall(host) },
                        onQuickVideo = { onStartVideoCall(host) }
                    )
                }
            }
        }
    }

    if (sheetHost != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedHost = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ElevatedPlumCard,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 6.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(SubtlePlumOutline)
                )
            }
        ) {
            HostDetailSheetContent(
                host = sheetHost,
                onToggleFavorite = { onToggleFavorite(sheetHost) },
                onChat = {
                    selectedHost = null
                    onOpenChat(sheetHost)
                },
                onVoiceCall = {
                    selectedHost = null
                    onStartVoiceCall(sheetHost)
                },
                onVideoCall = {
                    selectedHost = null
                    onStartVideoCall(sheetHost)
                },
                onBlock = {
                    selectedHost = null
                    onBlockHost(sheetHost)
                },
                onReport = {
                    onReportHost(sheetHost)
                }
            )
        }
    }

    if (showSafetyDialog) {
        SafetyGuidelinesDialog(onDismiss = { showSafetyDialog = false })
    }
}

@Composable
private fun HeroPromoBanner(onRechargeClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onRechargeClick)
            .testTag("hero_recharge_banner")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_banner),
            contentDescription = "Coin recharge bonus banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xF0150B24),
                            Color(0xCC1B0F2E),
                            Color(0x221B0F2E)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SunsetGold.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, SunsetGold.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "BONUS COINS OFFER",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SunsetGoldBright,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Chat, Voice & Video\nWith Friendly Hosts",
                    style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 24.sp),
                    color = PureWhite
                )
                Text(
                    text = "Get up to +1,500 extra coins on VIP packs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavenderText
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SunsetGold,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(14.dp)
        ) {
            Text(
                text = "Recharge",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = DarkInk,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun HostDiscoveryCard(
    host: HostProfile,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onQuickVoice: () -> Unit,
    onQuickVideo: () -> Unit
) {
    val drawableRes = avatarDrawableFor(host.avatarKey)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = ElevatedPlumCard,
        border = BorderStroke(1.dp, SubtlePlumOutline.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("host_card_${host.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.92f)
            ) {
                if (drawableRes != null) {
                    Image(
                        painter = painterResource(id = drawableRes),
                        contentDescription = "${host.name} portrait",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val (start, end) = monogramColorsFor(host.avatarKey)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(start, end))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = host.name.take(1).uppercase(),
                            style = MaterialTheme.typography.displaySmall.copy(fontSize = 54.sp),
                            color = PureWhite.copy(alpha = 0.92f)
                        )
                    }
                }

                // Soft bottom scrim for legible text overlay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xE8120D1A))
                            )
                        )
                )

                StatusPill(
                    status = host.status,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                )

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("favorite_btn_${host.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0x88120D1A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (host.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (host.favorite) "Remove favorite" else "Add favorite",
                            tint = if (host.favorite) RoseCoral else PureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 11.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${host.name}, ${host.age}",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (host.verified) {
                            VerifiedIcon(size = 15.dp)
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${host.city} • ${host.language.substringBefore(" •")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavenderText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = SunsetGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "${host.rating}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SunsetGoldBright
                            )
                        }
                    }
                }
            }

            // Bottom quick call & coin rate row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onQuickVoice,
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF132E24),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .padding(end = 3.dp)
                        .testTag("quick_voice_${host.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = "Voice call ${host.name}",
                            tint = EmeraldMint,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${host.voiceRatePerMin}/m",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldMint
                        )
                    }
                }
                Surface(
                    onClick = onQuickVideo,
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF281C44),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .padding(start = 3.dp)
                        .testTag("quick_video_${host.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = "Video call ${host.name}",
                            tint = ElectricViolet,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${host.videoRatePerMin}/m",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricViolet
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HostDetailSheetContent(
    host: HostProfile,
    onToggleFavorite: () -> Unit,
    onChat: () -> Unit,
    onVoiceCall: () -> Unit,
    onVideoCall: () -> Unit,
    onBlock: () -> Unit,
    onReport: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            HostAvatar(
                name = host.name,
                avatarKey = host.avatarKey,
                size = 78.dp,
                status = host.status
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${host.name}, ${host.age}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite
                    )
                    if (host.verified) VerifiedIcon(size = 18.dp)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = RoseCoral,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${host.city} • ${host.language}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedLavenderText
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "★ ${host.rating}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SunsetGoldBright
                    )
                    Text(
                        text = "${host.followers} followers",
                        style = MaterialTheme.typography.bodySmall,
                        color = DimLavenderText
                    )
                }
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (host.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite host",
                    tint = if (host.favorite) RoseCoral else MutedLavenderText
                )
            }
        }

        Text(
            text = host.bio,
            style = MaterialTheme.typography.bodyLarge,
            color = MutedLavenderText
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ElevatedPlumHigh,
            border = BorderStroke(1.dp, SubtlePlumOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RateStat(label = "Chat", value = "${host.chatRatePerMsg} coins", sub = "per msg", color = RoseCoral)
                RateStat(label = "Voice", value = "${host.voiceRatePerMin} coins", sub = "per min", color = EmeraldMint)
                RateStat(label = "Video", value = "${host.videoRatePerMin} coins", sub = "per min", color = ElectricViolet)
            }
        }

        Text(
            text = host.interests,
            style = MaterialTheme.typography.labelMedium,
            color = SunsetGoldBright
        )

        // Primary Call & Chat actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onChat,
                border = BorderStroke(1.dp, RoseCoral),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("sheet_chat_button")
            ) {
                Icon(Icons.Rounded.ChatBubble, contentDescription = null, tint = RoseCoral, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Chat", color = PureWhite)
            }
            Button(
                onClick = onVoiceCall,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = DarkInk),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("sheet_voice_button")
            ) {
                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Voice")
            }
        }
        Button(
            onClick = onVideoCall,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = PureWhite),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("sheet_video_button")
        ) {
            Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Start Video Call • ${host.videoRatePerMin} coins/min")
        }

        // Safety actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TextButton(onClick = onReport) {
                Icon(Icons.Rounded.Flag, contentDescription = null, tint = SunsetGold, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (host.reported) "Reported" else stringResource(R.string.action_report_host),
                    color = MutedLavenderText
                )
            }
            TextButton(onClick = onBlock) {
                Icon(Icons.Rounded.Block, contentDescription = null, tint = DangerRed, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_block_host), color = DangerRed)
            }
        }
    }
}

@Composable
private fun RateStat(label: String, value: String, sub: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedLavenderText)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Text(text = value, style = MaterialTheme.typography.labelLarge, color = PureWhite)
        }
        Text(text = sub, style = MaterialTheme.typography.labelSmall, color = DimLavenderText)
    }
}
