package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.CoinPack
import com.example.data.UserAccount
import com.example.data.WalletTransaction
import com.example.ui.components.formatCoins
import com.example.ui.components.formatFullDateTime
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
import com.example.ui.theme.SunsetGoldContainer
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    account: UserAccount,
    transactions: List<WalletTransaction>,
    onRechargePack: (CoinPack) -> Unit,
    onClaimDailyBonus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPack by remember { mutableStateOf<CoinPack?>(null) }
    var txFilter by remember { mutableStateOf("All") }

    val today = remember { TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis()) }
    val bonusClaimedToday = account.lastDailyClaimEpochDay >= today

    val filteredTx = remember(transactions, txFilter) {
        when (txFilter) {
            "Recharges" -> transactions.filter { it.type == "RECHARGE" }
            "Spent" -> transactions.filter { it.coinsDelta < 0 }
            "Bonus" -> transactions.filter { it.type == "BONUS" }
            else -> transactions
        }
    }

    // Revenue & burn breakdown
    val chatCoins = remember(transactions) { transactions.filter { it.type == "CHAT" }.sumOf { -it.coinsDelta } }
    val giftCoins = remember(transactions) { transactions.filter { it.type == "GIFT" }.sumOf { -it.coinsDelta } }
    val voiceCoins = remember(transactions) { transactions.filter { it.type == "VOICE_CALL" }.sumOf { -it.coinsDelta } }
    val videoCoins = remember(transactions) { transactions.filter { it.type == "VIDEO_CALL" }.sumOf { -it.coinsDelta } }
    val totalBurn = (chatCoins + giftCoins + voiceCoins + videoCoins).coerceAtLeast(1)

    val hostShareRatio = account.hostSharePercent / 100.0
    val platformSharePercent = 100 - account.hostSharePercent
    val hostPayoutInr = (account.totalRevenueInr * hostShareRatio).toInt()
    val platformProfitInr = account.totalRevenueInr - hostPayoutInr

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepPlumCanvas),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Coin Wallet & Recharge",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite
                )
                Text(
                    text = "Instant top-up for chats, gifts, voice & video calls",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavenderText
                )
            }
        }

        // Hero balance card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF432356),
                                Color(0xFF2B1638),
                                Color(0xFF4A2F0C)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Available Balance",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedLavenderText
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = null,
                                    tint = SunsetGold,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = formatCoins(account.coinBalance),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = SunsetGoldBright
                                )
                                Text(
                                    text = "coins",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SunsetGoldBright.copy(alpha = 0.8f)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SunsetGold.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = SunsetGold,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        WalletMiniStat(label = "Purchased", value = "${account.totalPurchasedCoins}")
                        WalletMiniStat(label = "Bonus", value = "${account.bonusCoins}")
                        WalletMiniStat(label = "Spent", value = "${account.totalSpentCoins}")
                    }
                }
            }
        }

        // Daily check-in card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ElevatedPlumCard,
                border = BorderStroke(1.dp, if (bonusClaimedToday) SubtlePlumOutline else EmeraldMint.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Login Reward",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite
                        )
                        Text(
                            text = if (bonusClaimedToday) "Come back tomorrow for +25 coins" else "Claim +25 free coins right now!",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (bonusClaimedToday) DimLavenderText else EmeraldMint
                        )
                    }
                    Button(
                        onClick = onClaimDailyBonus,
                        enabled = !bonusClaimedToday,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldMint,
                            contentColor = DarkInk,
                            disabledContainerColor = ElevatedPlumHigh,
                            disabledContentColor = DimLavenderText
                        ),
                        modifier = Modifier.testTag("claim_daily_bonus_button")
                    ) {
                        if (bonusClaimedToday) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Claimed")
                        } else {
                            Text("+25 Coins")
                        }
                    }
                }
            }
        }

        // Coin Recharge Packs Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recharge Coin Packs",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite
                )
                Text(
                    text = "Demo Mode",
                    style = MaterialTheme.typography.labelSmall,
                    color = SunsetGoldBright
                )
            }
        }

        items(CatalogData.coinPacks, key = { it.id }) { pack ->
            CoinPackCard(pack = pack, onSelect = { selectedPack = pack })
        }

        // Owner Revenue & Monetization Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ElevatedPlumCard,
                border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = ElectricViolet,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Platform Earnings Dashboard",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                            Text(
                                text = "Live revenue split from recharges (${account.hostSharePercent}% Host / $platformSharePercent% App)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedLavenderText
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EarningsMetricBox(
                            label = "Gross Sales",
                            value = "₹${account.totalRevenueInr}",
                            accent = SunsetGoldBright,
                            modifier = Modifier.weight(1f)
                        )
                        EarningsMetricBox(
                            label = "Host Payout",
                            value = "₹$hostPayoutInr",
                            accent = EmeraldMint,
                            modifier = Modifier.weight(1f)
                        )
                        EarningsMetricBox(
                            label = "Your Profit",
                            value = "₹$platformProfitInr",
                            accent = RoseCoral,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Coin Usage Breakdown",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedLavenderText
                        )
                        UsageBarRow("Video Calls", videoCoins, totalBurn, ElectricViolet)
                        UsageBarRow("Voice Calls", voiceCoins, totalBurn, EmeraldMint)
                        UsageBarRow("Chat Messages", chatCoins, totalBurn, RoseCoral)
                        UsageBarRow("Virtual Gifts", giftCoins, totalBurn, SunsetGold)
                    }
                }
            }
        }

        // Demo disclosure notice
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SunsetGoldContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, SunsetGold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.demo_billing_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = SunsetGoldBright,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Transaction Ledger Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Wallet History",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Recharges", "Spent", "Bonus").forEach { tab ->
                        val selected = txFilter == tab
                        FilterChip(
                            selected = selected,
                            onClick = { txFilter = tab },
                            label = { Text(tab, style = MaterialTheme.typography.labelSmall) },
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
                            )
                        )
                    }
                }
            }
        }

        if (filteredTx.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = DimLavenderText, modifier = Modifier.size(40.dp))
                    Text(stringResource(R.string.empty_tx_title), style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    Text(stringResource(R.string.empty_tx_subtitle), style = MaterialTheme.typography.bodySmall, color = MutedLavenderText)
                }
            }
        } else {
            items(filteredTx, key = { it.id }) { tx ->
                TransactionRow(tx = tx)
            }
        }
    }

    selectedPack?.let { pack ->
        ModalBottomSheet(
            onDismissRequest = { selectedPack = null },
            containerColor = ElevatedPlumCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Confirm Coin Recharge",
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ElevatedPlumHigh,
                    border = BorderStroke(1.dp, SubtlePlumOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CheckoutRow("Base Coins", "${pack.coins}")
                        CheckoutRow("Bonus Coins", "+${pack.bonusCoins}", EmeraldMint)
                        CheckoutRow("Total Credited", "${pack.totalCoins} coins", SunsetGoldBright)
                        CheckoutRow("Pack Price", "₹${pack.priceInr}")
                    }
                }
                Text(
                    text = stringResource(R.string.demo_billing_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavenderText
                )
                Button(
                    onClick = {
                        onRechargePack(pack)
                        selectedPack = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetGold, contentColor = DarkInk),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("confirm_recharge_button")
                ) {
                    Text(
                        text = "Add ${pack.totalCoins} Coins (Demo • ₹${pack.priceInr})",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletMiniStat(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedLavenderText)
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = PureWhite)
    }
}

@Composable
private fun CoinPackCard(pack: CoinPack, onSelect: () -> Unit) {
    val isFeatured = pack.badge != null
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(18.dp),
        color = ElevatedPlumCard,
        border = BorderStroke(
            width = if (isFeatured) 1.4.dp else 1.dp,
            color = if (isFeatured) SunsetGold.copy(alpha = 0.65f) else SubtlePlumOutline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("coin_pack_${pack.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SunsetGoldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = null,
                    tint = SunsetGold,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${pack.coins} Coins",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                    if (pack.badge != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = RoseCoral
                        ) {
                            Text(
                                text = pack.badge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "+${pack.bonusCoins} bonus • ${pack.subtitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldMint
                )
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SunsetGold
            ) {
                Text(
                    text = "₹${pack.priceInr}",
                    style = MaterialTheme.typography.labelLarge,
                    color = DarkInk,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun EarningsMetricBox(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ElevatedPlumHigh,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedLavenderText)
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = accent)
        }
    }
}

@Composable
private fun UsageBarRow(label: String, coins: Int, total: Int, color: Color) {
    val progress = (coins.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = PureWhite)
            Text(text = "$coins coins", style = MaterialTheme.typography.labelSmall, color = MutedLavenderText)
        }
        LinearProgressIndicator(
            progress = { progress },
            color = color,
            trackColor = ElevatedPlumHigh,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
private fun CheckoutRow(label: String, value: String, valueColor: Color = PureWhite) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MutedLavenderText)
        Text(text = value, style = MaterialTheme.typography.titleSmall, color = valueColor)
    }
}

@Composable
private fun TransactionRow(tx: WalletTransaction) {
    val isCredit = tx.coinsDelta >= 0
    val icon = when (tx.type) {
        "RECHARGE" -> Icons.Rounded.AccountBalanceWallet
        "BONUS" -> Icons.Rounded.CardGiftcard
        "CHAT" -> Icons.Rounded.ChatBubble
        "GIFT" -> Icons.Rounded.CardGiftcard
        "VOICE_CALL" -> Icons.Rounded.Call
        "VIDEO_CALL" -> Icons.Rounded.Videocam
        else -> Icons.Rounded.MonetizationOn
    }
    val tint = when {
        isCredit -> EmeraldMint
        tx.type == "VIDEO_CALL" -> ElectricViolet
        tx.type == "GIFT" -> SunsetGold
        else -> RoseCoral
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ElevatedPlumCard,
        border = BorderStroke(1.dp, SubtlePlumOutline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = tx.title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                Text(
                    text = "${tx.subtitle} • ${formatFullDateTime(tx.timestamp)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = DimLavenderText
                )
            }
            Text(
                text = if (isCredit) "+${tx.coinsDelta}" else "${tx.coinsDelta}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isCredit) EmeraldMint else RoseCoral
            )
        }
    }
}
