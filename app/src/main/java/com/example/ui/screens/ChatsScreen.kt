package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CatalogData
import com.example.data.ChatMessage
import com.example.data.ConversationSummary
import com.example.data.HostProfile
import com.example.data.VirtualGift
import com.example.ui.components.CoinBalancePill
import com.example.ui.components.HostAvatar
import com.example.ui.components.VerifiedIcon
import com.example.ui.components.formatRelativeTime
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
fun ChatsListScreen(
    conversations: List<ConversationSummary>,
    coinBalance: Int,
    onOpenWallet: () -> Unit,
    onOpenChat: (HostProfile) -> Unit,
    onStartVoiceCall: (HostProfile) -> Unit,
    onStartVideoCall: (HostProfile) -> Unit,
    modifier: Modifier = Modifier
) {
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
                    text = stringResource(R.string.nav_chats),
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite
                )
                Text(
                    text = "Pay per message • Instant replies",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavenderText
                )
            }
            CoinBalancePill(coins = coinBalance, onClick = onOpenWallet)
        }

        if (conversations.isEmpty()) {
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
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = null,
                        tint = DimLavenderText,
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = stringResource(R.string.empty_chats_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )
                    Text(
                        text = stringResource(R.string.empty_chats_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLavenderText
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(conversations, key = { it.host.id }) { summary ->
                    ConversationRow(
                        summary = summary,
                        onOpen = { onOpenChat(summary.host) },
                        onVoice = { onStartVoiceCall(summary.host) },
                        onVideo = { onStartVideoCall(summary.host) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ConversationRow(
    summary: ConversationSummary,
    onOpen: () -> Unit,
    onVoice: () -> Unit,
    onVideo: () -> Unit
) {
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(18.dp),
        color = ElevatedPlumCard,
        border = BorderStroke(1.dp, SubtlePlumOutline.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("conversation_${summary.host.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HostAvatar(
                name = summary.host.name,
                avatarKey = summary.host.avatarKey,
                size = 54.dp,
                status = summary.host.status
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = summary.host.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (summary.host.verified) VerifiedIcon(size = 14.dp)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = formatRelativeTime(summary.lastMessage.timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = DimLavenderText
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val preview = summary.lastMessage.giftLabel?.let { "Sent $it" } ?: summary.lastMessage.text
                    Text(
                        text = preview,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (summary.unreadCount > 0) PureWhite else MutedLavenderText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (summary.unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(RoseCoral),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = summary.unreadCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                        }
                    }
                }
            }
            Row {
                IconButton(onClick = onVoice) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Voice call ${summary.host.name}",
                        tint = EmeraldMint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onVideo) {
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = "Video call ${summary.host.name}",
                        tint = ElectricViolet,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    host: HostProfile,
    messages: List<ChatMessage>,
    coinBalance: Int,
    onBack: () -> Unit,
    onOpenWallet: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendGift: (VirtualGift) -> Unit,
    onStartVoiceCall: () -> Unit,
    onStartVideoCall: () -> Unit
) {
    BackHandler(onBack = onBack)

    var draft by remember { mutableStateOf("") }
    var showGiftSheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepPlumCanvas)
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Chat top bar
        Surface(
            color = ElevatedPlumCard,
            tonalElevation = 2.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = PureWhite
                        )
                    }
                    HostAvatar(
                        name = host.name,
                        avatarKey = host.avatarKey,
                        size = 42.dp,
                        status = host.status
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = host.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (host.verified) VerifiedIcon(size = 14.dp)
                        }
                        Text(
                            text = "${host.chatRatePerMsg} coins/msg • ${if (host.status == "ONLINE") "Online" else host.status}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (host.status == "ONLINE") EmeraldMint else MutedLavenderText
                        )
                    }
                    IconButton(
                        onClick = onStartVoiceCall,
                        modifier = Modifier.testTag("chat_voice_call_button")
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = "Voice call", tint = EmeraldMint)
                    }
                    IconButton(
                        onClick = onStartVideoCall,
                        modifier = Modifier.testTag("chat_video_call_button")
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = "Video call", tint = ElectricViolet)
                    }
                }
                // Compact demo transparency + coin balance strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ElevatedPlumHigh.copy(alpha = 0.7f))
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Local Demo Chat • Stored on device",
                        style = MaterialTheme.typography.labelSmall,
                        color = DimLavenderText
                    )
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenWallet)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = SunsetGold, modifier = Modifier.size(14.dp))
                        Text(
                            text = "$coinBalance coins +",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SunsetGoldBright
                        )
                    }
                }
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ElevatedPlumCard,
                        border = BorderStroke(1.dp, SubtlePlumOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Say hello to ${host.name}!",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                            Text(
                                text = "Each sent message uses ${host.chatRatePerMsg} coins from your wallet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedLavenderText
                            )
                        }
                    }
                }
            }
            items(messages, key = { it.id }) { msg ->
                ChatBubble(msg = msg)
            }
        }

        // Icebreakers strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CatalogData.quickIcebreakers) { phrase ->
                Surface(
                    onClick = { onSendMessage(phrase) },
                    shape = RoundedCornerShape(18.dp),
                    color = ElevatedPlumHigh,
                    border = BorderStroke(1.dp, SubtlePlumOutline),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = phrase,
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Composer row
        Surface(
            color = ElevatedPlumCard,
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = { showGiftSheet = true },
                    modifier = Modifier.testTag("chat_gift_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(SunsetGold, RoseCoral))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = stringResource(R.string.action_send_gift),
                            tint = DarkInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = {
                        Text(
                            text = "Type a message (${host.chatRatePerMsg} coins)...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DimLavenderText
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoseCoral,
                        unfocusedBorderColor = SubtlePlumOutline,
                        focusedContainerColor = ElevatedPlumHigh,
                        unfocusedContainerColor = ElevatedPlumHigh,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input")
                )

                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendMessage(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier.testTag("chat_send_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(RoseCoral),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = PureWhite,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }

    if (showGiftSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGiftSheet = false },
            containerColor = ElevatedPlumCard
        ) {
            GiftPickerSheet(
                hostName = host.name,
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
private fun ChatBubble(msg: ChatMessage) {
    val isUser = msg.sender == "USER"
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (msg.giftLabel != null) {
                SunsetGold.copy(alpha = 0.2f)
            } else if (isUser) {
                RoseCoral
            } else {
                ElevatedPlumHigh
            },
            border = if (msg.giftLabel != null) BorderStroke(1.dp, SunsetGold.copy(alpha = 0.7f)) else null,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (msg.giftLabel != null) {
                    Text(
                        text = msg.giftLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                        color = SunsetGoldBright
                    )
                }
                Text(
                    text = msg.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = PureWhite
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatRelativeTime(msg.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = DimLavenderText
            )
            if (isUser && msg.coinsSpent > 0) {
                Text(
                    text = "-${msg.coinsSpent} coins",
                    style = MaterialTheme.typography.labelSmall,
                    color = SunsetGold
                )
            }
        }
    }
}

@Composable
fun GiftPickerSheet(
    hostName: String,
    coinBalance: Int,
    onSelectGift: (VirtualGift) -> Unit,
    onRecharge: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Send Gift to $hostName",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite
                )
                Text(
                    text = "Instant appreciation with wallet coins",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavenderText
                )
            }
            CoinBalancePill(coins = coinBalance, onClick = onRecharge)
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.height(210.dp)
        ) {
            items(CatalogData.virtualGifts, key = { it.id }) { gift ->
                Surface(
                    onClick = { onSelectGift(gift) },
                    shape = RoundedCornerShape(16.dp),
                    color = ElevatedPlumHigh,
                    border = BorderStroke(1.dp, SubtlePlumOutline),
                    modifier = Modifier.testTag("gift_${gift.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = gift.emoji, fontSize = 28.sp)
                        Text(
                            text = gift.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            maxLines = 1
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = SunsetGold, modifier = Modifier.size(12.dp))
                            Text(
                                text = "${gift.coins}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SunsetGoldBright
                            )
                        }
                    }
                }
            }
        }
    }
}
