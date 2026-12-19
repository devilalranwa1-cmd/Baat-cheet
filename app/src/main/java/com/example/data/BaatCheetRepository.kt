package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

sealed interface WalletActionResult {
    data object Success : WalletActionResult
    data class InsufficientCoins(val required: Int, val available: Int) : WalletActionResult
    data class Failed(val message: String) : WalletActionResult
}

data class ConversationSummary(
    val host: HostProfile,
    val lastMessage: ChatMessage,
    val unreadCount: Int
)

class BaatCheetRepository(private val db: AppDatabase) {
    private val hostDao = db.hostDao()
    private val chatDao = db.chatDao()
    private val callDao = db.callDao()
    private val walletDao = db.walletDao()

    val hosts: Flow<List<HostProfile>> = hostDao.observeHosts()
    val account: Flow<UserAccount?> = walletDao.observeAccount()
    val transactions: Flow<List<WalletTransaction>> = walletDao.observeTransactions()
    val calls: Flow<List<CallRecord>> = callDao.observeCalls()
    val allMessages: Flow<List<ChatMessage>> = chatDao.observeAllMessages()

    fun observeHost(hostId: String): Flow<HostProfile?> = hostDao.observeHost(hostId)

    fun observeMessages(hostId: String): Flow<List<ChatMessage>> =
        chatDao.observeMessagesForHost(hostId)

    fun observeAccountSafe(): Flow<UserAccount> =
        walletDao.observeAccount().map { it ?: UserAccount() }

    suspend fun ensureSeeded() {
        if (walletDao.getAccount() == null) {
            AppDatabase.seedDatabase(db)
        }
    }

    suspend fun markThreadRead(hostId: String) {
        chatDao.markThreadRead(hostId)
    }

    suspend fun toggleFavorite(hostId: String, favorite: Boolean) {
        hostDao.setFavorite(hostId, favorite)
    }

    suspend fun setBlocked(hostId: String, blocked: Boolean) {
        hostDao.setBlocked(hostId, blocked)
    }

    suspend fun reportHost(hostId: String) {
        hostDao.markReported(hostId)
    }

    suspend fun updateProfile(
        displayName: String,
        city: String,
        language: String,
        bio: String,
        photoUri: String?,
        creatorModeEnabled: Boolean,
        hostSharePercent: Int
    ) {
        val current = walletDao.getAccount() ?: UserAccount()
        walletDao.upsertAccount(
            current.copy(
                displayName = displayName.trim().ifEmpty { current.displayName },
                city = city.trim().ifEmpty { current.city },
                language = language.trim().ifEmpty { current.language },
                bio = bio.trim(),
                photoUri = photoUri,
                creatorModeEnabled = creatorModeEnabled,
                hostSharePercent = hostSharePercent.coerceIn(50, 85)
            )
        )
    }

    suspend fun claimDailyBonus(): WalletActionResult {
        val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        return db.withTransaction {
            val current = walletDao.getAccount() ?: UserAccount()
            if (current.lastDailyClaimEpochDay >= today) {
                return@withTransaction WalletActionResult.Failed("Daily bonus already claimed today.")
            }
            val bonusAmount = 25
            walletDao.upsertAccount(
                current.copy(
                    coinBalance = current.coinBalance + bonusAmount,
                    bonusCoins = current.bonusCoins + bonusAmount,
                    lastDailyClaimEpochDay = today
                )
            )
            walletDao.insertTransaction(
                WalletTransaction(
                    type = "BONUS",
                    title = "Daily Check-in Bonus",
                    subtitle = "Free daily reward coins",
                    coinsDelta = bonusAmount
                )
            )
            WalletActionResult.Success
        }
    }

    suspend fun rechargePack(pack: CoinPack): WalletActionResult {
        return db.withTransaction {
            val current = walletDao.getAccount() ?: UserAccount()
            val added = pack.totalCoins
            walletDao.upsertAccount(
                current.copy(
                    coinBalance = current.coinBalance + added,
                    bonusCoins = current.bonusCoins + pack.bonusCoins,
                    totalPurchasedCoins = current.totalPurchasedCoins + pack.coins,
                    totalRevenueInr = current.totalRevenueInr + pack.priceInr
                )
            )
            walletDao.insertTransaction(
                WalletTransaction(
                    type = "RECHARGE",
                    title = "Coin Recharge (${pack.coins} + ${pack.bonusCoins} bonus)",
                    subtitle = "Demo checkout • ₹${pack.priceInr}",
                    coinsDelta = added,
                    amountInr = pack.priceInr
                )
            )
            WalletActionResult.Success
        }
    }

    suspend fun sendMessage(host: HostProfile, text: String): WalletActionResult {
        val clean = text.trim()
        if (clean.isEmpty()) return WalletActionResult.Failed("Message cannot be empty.")
        val cost = host.chatRatePerMsg

        val result = db.withTransaction {
            val current = walletDao.getAccount() ?: UserAccount()
            if (current.coinBalance < cost) {
                return@withTransaction WalletActionResult.InsufficientCoins(
                    required = cost,
                    available = current.coinBalance
                )
            }
            walletDao.upsertAccount(
                current.copy(
                    coinBalance = current.coinBalance - cost,
                    totalSpentCoins = current.totalSpentCoins + cost
                )
            )
            walletDao.insertTransaction(
                WalletTransaction(
                    type = "CHAT",
                    title = "Chat with ${host.name}",
                    subtitle = clean.take(40),
                    coinsDelta = -cost
                )
            )
            chatDao.insertMessage(
                ChatMessage(
                    hostId = host.id,
                    sender = "USER",
                    text = clean,
                    coinsSpent = cost
                )
            )
            WalletActionResult.Success
        }
        return result
    }

    suspend fun sendGift(host: HostProfile, gift: VirtualGift): WalletActionResult {
        return db.withTransaction {
            val current = walletDao.getAccount() ?: UserAccount()
            if (current.coinBalance < gift.coins) {
                return@withTransaction WalletActionResult.InsufficientCoins(
                    required = gift.coins,
                    available = current.coinBalance
                )
            }
            walletDao.upsertAccount(
                current.copy(
                    coinBalance = current.coinBalance - gift.coins,
                    totalSpentCoins = current.totalSpentCoins + gift.coins
                )
            )
            walletDao.insertTransaction(
                WalletTransaction(
                    type = "GIFT",
                    title = "Sent ${gift.name} to ${host.name}",
                    subtitle = "Virtual gift ${gift.emoji}",
                    coinsDelta = -gift.coins
                )
            )
            chatDao.insertMessage(
                ChatMessage(
                    hostId = host.id,
                    sender = "USER",
                    text = "Sent you a ${gift.name}!",
                    giftLabel = "${gift.emoji} ${gift.name}",
                    coinsSpent = gift.coins
                )
            )
            WalletActionResult.Success
        }
    }

    suspend fun insertDemoReply(host: HostProfile, userText: String, isGift: Boolean = false) {
        delay(900)
        val reply = if (isGift) {
            listOf(
                "Aww thank you so much! Bahut pyara gift hai 😊",
                "So sweet of you! Aapka din awesome jaye ✨",
                "Thank you ji! Aapse baat karke bahut accha laga!"
            ).random()
        } else {
            when {
                userText.contains("call", ignoreCase = true) ->
                    "Haan bilkul! Jab aap ready ho, upar Voice ya Video call tap karo 😊"
                userText.contains("namaste", ignoreCase = true) || userText.contains("hi", ignoreCase = true) || userText.contains("hello", ignoreCase = true) ->
                    "Namaste ji! Main badhiya hoon, aap sunao aaj ka din kaisa raha?"
                userText.contains("chai", ignoreCase = true) ->
                    "Adrak wali chai toh favourite hai! Aap kahan se ho?"
                userText.contains("hindi", ignoreCase = true) ->
                    "Bilkul, Hindi mein hi baat karte hain! Bolo kya topic start karein?"
                else -> listOf(
                    "Sahi kaha aapne! Aur batao kya chal raha hai?",
                    "Accha laga sunke! Waise music aur movies pasand hain kya?",
                    "Main sun rahi hoon, bina jhijhak baat karo 🙂"
                ).random()
            }
        }
        chatDao.insertMessage(
            ChatMessage(
                hostId = host.id,
                sender = "HOST",
                text = reply,
                coinsSpent = 0,
                read = true
            )
        )
    }

    suspend fun chargeCallCoins(
        host: HostProfile,
        callType: String,
        coins: Int,
        minuteNumber: Int
    ): WalletActionResult {
        return db.withTransaction {
            val current = walletDao.getAccount() ?: UserAccount()
            if (current.coinBalance < coins) {
                return@withTransaction WalletActionResult.InsufficientCoins(
                    required = coins,
                    available = current.coinBalance
                )
            }
            walletDao.upsertAccount(
                current.copy(
                    coinBalance = current.coinBalance - coins,
                    totalSpentCoins = current.totalSpentCoins + coins
                )
            )
            val label = if (callType == "VIDEO") "Video Call" else "Voice Call"
            val txType = if (callType == "VIDEO") "VIDEO_CALL" else "VOICE_CALL"
            walletDao.insertTransaction(
                WalletTransaction(
                    type = txType,
                    title = "$label with ${host.name}",
                    subtitle = "Minute $minuteNumber rate",
                    coinsDelta = -coins
                )
            )
            WalletActionResult.Success
        }
    }

    suspend fun saveCallRecord(
        host: HostProfile,
        callType: String,
        durationSeconds: Int,
        coinsSpent: Int,
        status: String
    ) {
        callDao.insertCall(
            CallRecord(
                hostId = host.id,
                hostName = host.name,
                hostAvatarKey = host.avatarKey,
                callType = callType,
                durationSeconds = durationSeconds,
                coinsSpent = coinsSpent,
                status = status
            )
        )
    }

    suspend fun resetDemoData() {
        db.withTransaction {
            chatDao.clearAll()
            callDao.clearAll()
            walletDao.clearTransactions()
            hostDao.clearAll()
            AppDatabase.seedDatabase(db)
        }
    }
}
