package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DarkInk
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
import com.example.viewmodel.LowCoinsPrompt
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun avatarDrawableFor(avatarKey: String): Int? = when (avatarKey) {
    "ananya" -> R.drawable.img_host_ananya
    "kavita" -> R.drawable.img_host_kavita
    "riya" -> R.drawable.img_host_riya
    else -> null
}

fun monogramColorsFor(avatarKey: String): Pair<Color, Color> = when (avatarKey) {
    "monogram_neha" -> Color(0xFFFF4D79) to Color(0xFF9B6DFF)
    "monogram_simran" -> Color(0xFFFF9A4D) to Color(0xFFFF4D79)
    "monogram_meera" -> Color(0xFF2EE59D) to Color(0xFF478BFF)
    else -> Color(0xFF9B6DFF) to Color(0xFFFF4D79)
}

@Composable
fun HostAvatar(
    name: String,
    avatarKey: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    status: String? = null,
    cornerRadius: Dp? = null
) {
    val shape = if (cornerRadius != null) RoundedCornerShape(cornerRadius) else CircleShape
    val drawableRes = avatarDrawableFor(avatarKey)

    Box(modifier = modifier.size(size)) {
        if (drawableRes != null) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = "$name profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .border(
                        width = 1.5.dp,
                        color = if (status == "ONLINE") EmeraldMint.copy(alpha = 0.7f) else SubtlePlumOutline,
                        shape = shape
                    )
            )
        } else {
            val (start, end) = monogramColorsFor(avatarKey)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(Brush.linearGradient(listOf(start, end)))
                    .border(
                        width = 1.5.dp,
                        color = if (status == "ONLINE") EmeraldMint.copy(alpha = 0.7f) else PureWhite.copy(alpha = 0.2f),
                        shape = shape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.take(1).uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = (size.value * 0.4f).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PureWhite
                )
            }
        }

        if (status != null) {
            val dotColor = when (status) {
                "ONLINE" -> EmeraldMint
                "BUSY" -> SunsetGold
                else -> DimLavenderText
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size * 0.24f).coerceIn(11.dp, 16.dp))
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

@Composable
fun CoinBalancePill(
    coins: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = SunsetGoldContainer,
        border = BorderStroke(1.dp, SunsetGold.copy(alpha = 0.55f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("coin_balance_pill")
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = stringResource(R.string.coins_label),
                tint = SunsetGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = formatCoins(coins),
                style = MaterialTheme.typography.labelLarge,
                color = SunsetGoldBright
            )
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(SunsetGold),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.recharge_cta),
                    tint = DarkInk,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun StatusPill(status: String, modifier: Modifier = Modifier) {
    val (bg, fg, label) = when (status) {
        "ONLINE" -> Triple(Color(0xCC0D2E22), EmeraldMint, stringResource(R.string.online))
        "BUSY" -> Triple(Color(0xCC3B2A0E), SunsetGoldBright, stringResource(R.string.busy))
        else -> Triple(Color(0xCC241C30), MutedLavenderText, stringResource(R.string.offline))
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(fg)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg
        )
    }
}

@Composable
fun VerifiedIcon(modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Icon(
        imageVector = Icons.Rounded.Verified,
        contentDescription = stringResource(R.string.verified),
        tint = ElectricViolet,
        modifier = modifier.size(size)
    )
}

@Composable
fun LowCoinsDialog(
    prompt: LowCoinsPrompt,
    onDismiss: () -> Unit,
    onGoToWallet: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedPlumHigh,
        icon = {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = null,
                tint = SunsetGold,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.low_coins_title),
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "You need ${prompt.required} coins for ${prompt.actionLabel}, but your balance is ${prompt.available} coins.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLavenderText
                )
                Text(
                    text = "Recharge your coin wallet to continue chatting, sending gifts, and calling without interruption.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DimLavenderText
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onGoToWallet,
                colors = ButtonDefaults.buttonColors(containerColor = RoseCoral),
                modifier = Modifier.testTag("low_coins_recharge_button")
            ) {
                Text(stringResource(R.string.go_to_wallet))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = MutedLavenderText)
            }
        }
    )
}

@Composable
fun SafetyGuidelinesDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedPlumHigh,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = EmeraldMint,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.safety_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.safety_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLavenderText
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ElevatedPlumCard,
                    border = BorderStroke(1.dp, SubtlePlumOutline)
                ) {
                    Text(
                        text = stringResource(R.string.demo_mode_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = SunsetGoldBright,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Got it")
            }
        }
    )
}

fun formatCoins(value: Int): String = when {
    value >= 10_000 -> String.format(Locale.US, "%.1fk", value / 1000.0)
    else -> value.toString()
}

fun formatDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}

fun formatRelativeTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60_000L -> "Just now"
        diff < 3_600_000L -> "${diff / 60_000L}m ago"
        diff < 86_400_000L -> SimpleDateFormat("hh:mm a", Locale.US).format(Date(timestamp))
        else -> SimpleDateFormat("dd MMM", Locale.US).format(Date(timestamp))
    }
}

fun formatFullDateTime(timestamp: Long): String =
    SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(timestamp))
