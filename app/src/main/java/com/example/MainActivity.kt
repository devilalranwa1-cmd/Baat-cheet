package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.BaatCheetRepository
import com.example.data.CatalogData
import com.example.data.CoinPack
import com.example.ui.components.LowCoinsDialog
import com.example.ui.screens.ActiveCallScreen
import com.example.ui.screens.CallsHistoryScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatsListScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.BaatCheetTheme
import com.example.ui.theme.DarkInk
import com.example.ui.theme.DeepPlumCanvas
import com.example.ui.theme.DimLavenderText
import com.example.ui.theme.ElevatedPlumCard
import com.example.ui.theme.ElevatedPlumHigh
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseCoral
import com.example.ui.theme.RoseCoralSoft
import com.example.ui.theme.SubtlePlumOutline
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.SunsetGoldBright
import com.example.viewmodel.BaatCheetViewModel
import com.example.viewmodel.BaatCheetViewModelFactory

private enum class AppTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DISCOVER("discover", R.string.nav_discover, Icons.Rounded.Explore, Icons.Outlined.Explore),
    CHATS("chats", R.string.nav_chats, Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline),
    CALLS("calls", R.string.nav_calls, Icons.Rounded.Call, Icons.Outlined.Call),
    WALLET("wallet", R.string.nav_wallet, Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    PROFILE("profile", R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.PersonOutline)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        val repository = BaatCheetRepository(AppDatabase.getInstance(applicationContext))

        setContent {
            BaatCheetTheme {
                val vm: BaatCheetViewModel = viewModel(
                    factory = BaatCheetViewModelFactory(repository)
                )
                BaatCheetApp(vm = vm)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BaatCheetApp(vm: BaatCheetViewModel) {
    val hosts by vm.hosts.collectAsStateWithLifecycle()
    val account by vm.account.collectAsStateWithLifecycle()
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val calls by vm.calls.collectAsStateWithLifecycle()
    val conversations by vm.conversations.collectAsStateWithLifecycle()
    val selectedFilter by vm.selectedFilter.collectAsStateWithLifecycle()
    val activeCall by vm.activeCall.collectAsStateWithLifecycle()
    val lowCoinsPrompt by vm.lowCoinsPrompt.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppTab.DISCOVER) }
    var activeChatHostId by remember { mutableStateOf<String?>(null) }
    var showInCallRecharge by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val activeChatHost = activeChatHostId?.let { id -> hosts.firstOrNull { it.id == id } }
    val totalUnread = remember(conversations) { conversations.sumOf { it.unreadCount } }
    val blockedHosts = remember(hosts) { hosts.filter { it.blocked } }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepPlumCanvas)
    ) {
        val isExpanded = maxWidth >= 600.dp

        Scaffold(
            containerColor = DeepPlumCanvas,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ElevatedPlumHigh,
                        contentColor = PureWhite,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            bottomBar = {
                if (!isExpanded && activeChatHost == null && activeCall == null) {
                    NavigationBar(
                        containerColor = ElevatedPlumCard,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    if (tab == AppTab.CHATS && totalUnread > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = RoseCoral, contentColor = PureWhite) {
                                                    Text(totalUnread.toString())
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = if (tab == AppTab.WALLET) SunsetGoldBright else RoseCoral,
                                    selectedTextColor = if (tab == AppTab.WALLET) SunsetGoldBright else PureWhite,
                                    indicatorColor = if (tab == AppTab.WALLET) Color(0xFF3D2A0E) else RoseCoralSoft,
                                    unselectedIconColor = DimLavenderText,
                                    unselectedTextColor = DimLavenderText
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded && activeChatHost == null && activeCall == null) {
                    NavigationRail(
                        containerColor = ElevatedPlumCard,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.weight(1f))
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    if (tab == AppTab.CHATS && totalUnread > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = RoseCoral, contentColor = PureWhite) {
                                                    Text(totalUnread.toString())
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = if (tab == AppTab.WALLET) SunsetGoldBright else RoseCoral,
                                    selectedTextColor = PureWhite,
                                    indicatorColor = RoseCoralSoft,
                                    unselectedIconColor = DimLavenderText,
                                    unselectedTextColor = DimLavenderText
                                )
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when {
                        activeChatHost != null -> {
                            val messages by vm.observeMessages(activeChatHost.id).collectAsStateWithLifecycle()
                            LaunchedEffect(activeChatHost.id) {
                                vm.markThreadRead(activeChatHost.id)
                            }
                            ChatDetailScreen(
                                host = activeChatHost,
                                messages = messages,
                                coinBalance = account.coinBalance,
                                onBack = { activeChatHostId = null },
                                onOpenWallet = {
                                    activeChatHostId = null
                                    currentTab = AppTab.WALLET
                                },
                                onSendMessage = { text -> vm.sendMessage(activeChatHost, text) },
                                onSendGift = { gift -> vm.sendGift(activeChatHost, gift) },
                                onStartVoiceCall = { vm.startCall(activeChatHost, "VOICE") },
                                onStartVideoCall = { vm.startCall(activeChatHost, "VIDEO") }
                            )
                        }

                        else -> when (currentTab) {
                            AppTab.DISCOVER -> DiscoverScreen(
                                hosts = hosts,
                                coinBalance = account.coinBalance,
                                selectedFilter = selectedFilter,
                                onFilterSelected = vm::setFilter,
                                onOpenWallet = { currentTab = AppTab.WALLET },
                                onOpenChat = { host -> activeChatHostId = host.id },
                                onStartVoiceCall = { host -> vm.startCall(host, "VOICE") },
                                onStartVideoCall = { host -> vm.startCall(host, "VIDEO") },
                                onToggleFavorite = vm::toggleFavorite,
                                onBlockHost = vm::blockHost,
                                onReportHost = vm::reportHost
                            )

                            AppTab.CHATS -> ChatsListScreen(
                                conversations = conversations,
                                coinBalance = account.coinBalance,
                                onOpenWallet = { currentTab = AppTab.WALLET },
                                onOpenChat = { host -> activeChatHostId = host.id },
                                onStartVoiceCall = { host -> vm.startCall(host, "VOICE") },
                                onStartVideoCall = { host -> vm.startCall(host, "VIDEO") }
                            )

                            AppTab.CALLS -> CallsHistoryScreen(
                                calls = calls,
                                hosts = hosts,
                                coinBalance = account.coinBalance,
                                onOpenWallet = { currentTab = AppTab.WALLET },
                                onCallAgain = { host, type -> vm.startCall(host, type) }
                            )

                            AppTab.WALLET -> WalletScreen(
                                account = account,
                                transactions = transactions,
                                onRechargePack = vm::rechargePack,
                                onClaimDailyBonus = vm::claimDailyBonus
                            )

                            AppTab.PROFILE -> ProfileScreen(
                                account = account,
                                blockedHosts = blockedHosts,
                                onSaveProfile = vm::updateProfile,
                                onUnblockHost = vm::unblockHost,
                                onOpenWallet = { currentTab = AppTab.WALLET },
                                onResetDemoData = vm::resetDemoData
                            )
                        }
                    }
                }
            }
        }

        // Full-screen Voice / Video Call Overlay
        AnimatedVisibility(
            visible = activeCall != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            activeCall?.let { call ->
                ActiveCallScreen(
                    callState = call,
                    coinBalance = account.coinBalance,
                    onToggleMute = vm::toggleMute,
                    onToggleSpeaker = vm::toggleSpeaker,
                    onToggleVideo = vm::toggleVideo,
                    onFlipCamera = vm::flipCamera,
                    onSendGift = { gift -> vm.sendGift(call.host, gift, triggerReply = false) },
                    onOpenWallet = { showInCallRecharge = true },
                    onEndCall = { vm.endActiveCall() }
                )
            }
        }
    }

    if (showInCallRecharge) {
        ModalBottomSheet(
            onDismissRequest = { showInCallRecharge = false },
            containerColor = ElevatedPlumCard
        ) {
            QuickRechargeSheet(
                onSelectPack = { pack ->
                    vm.rechargePack(pack)
                    showInCallRecharge = false
                }
            )
        }
    }

    lowCoinsPrompt?.let { prompt ->
        LowCoinsDialog(
            prompt = prompt,
            onDismiss = vm::dismissLowCoinsPrompt,
            onGoToWallet = {
                vm.dismissLowCoinsPrompt()
                activeChatHostId = null
                currentTab = AppTab.WALLET
            }
        )
    }
}

@Composable
private fun QuickRechargeSheet(onSelectPack: (CoinPack) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 18.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Quick Coin Top-Up",
            style = MaterialTheme.typography.titleLarge,
            color = PureWhite
        )
        Text(
            text = "Stay connected without ending your call (Demo recharge).",
            style = MaterialTheme.typography.bodySmall,
            color = DimLavenderText
        )
        CatalogData.coinPacks.take(3).forEach { pack ->
            Surface(
                onClick = { onSelectPack(pack) },
                shape = RoundedCornerShape(16.dp),
                color = ElevatedPlumHigh,
                border = BorderStroke(1.dp, SunsetGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = SunsetGold, modifier = Modifier.size(22.dp))
                        Column {
                            Text("${pack.totalCoins} Coins", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                            Text("Includes +${pack.bonusCoins} bonus", style = MaterialTheme.typography.labelSmall, color = EmeraldMint)
                        }
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = SunsetGold) {
                        Text(
                            text = "₹${pack.priceInr}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = DarkInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
