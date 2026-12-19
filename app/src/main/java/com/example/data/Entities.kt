package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hosts")
data class HostProfile(
    @PrimaryKey val id: String,
    val name: String,
    val age: Int,
    val city: String,
    val language: String,
    val category: String,
    val status: String, // "ONLINE", "BUSY", "OFFLINE"
    val bio: String,
    val interests: String,
    val avatarKey: String,
    val rating: Float,
    val followers: Int,
    val voiceRatePerMin: Int,
    val videoRatePerMin: Int,
    val chatRatePerMsg: Int,
    val verified: Boolean = true,
    val favorite: Boolean = false,
    val blocked: Boolean = false,
    val reported: Boolean = false
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hostId: String,
    val sender: String, // "USER" or "HOST"
    val text: String,
    val giftLabel: String? = null,
    val coinsSpent: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val read: Boolean = true
)

@Entity(tableName = "call_records")
data class CallRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hostId: String,
    val hostName: String,
    val hostAvatarKey: String,
    val callType: String, // "VOICE" or "VIDEO"
    val durationSeconds: Int,
    val coinsSpent: Int,
    val status: String, // "COMPLETED", "ENDED_LOW_COINS", "CANCELLED"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "RECHARGE", "BONUS", "CHAT", "GIFT", "VOICE_CALL", "VIDEO_CALL"
    val title: String,
    val subtitle: String,
    val coinsDelta: Int,
    val amountInr: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_account")
data class UserAccount(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Aarav",
    val city: String = "Jaipur",
    val language: String = "Hindi & English",
    val bio: String = "Always up for friendly conversations, music, and travel stories.",
    val photoUri: String? = null,
    val coinBalance: Int = 150,
    val bonusCoins: Int = 150,
    val totalPurchasedCoins: Int = 0,
    val totalSpentCoins: Int = 0,
    val totalRevenueInr: Int = 0,
    val lastDailyClaimEpochDay: Long = 0L,
    val creatorModeEnabled: Boolean = false,
    val hostSharePercent: Int = 70
)

data class CoinPack(
    val id: String,
    val coins: Int,
    val bonusCoins: Int,
    val priceInr: Int,
    val badge: String? = null,
    val subtitle: String
) {
    val totalCoins: Int get() = coins + bonusCoins
}

data class VirtualGift(
    val id: String,
    val emoji: String,
    val name: String,
    val coins: Int
)

object CatalogData {
    val coinPacks: List<CoinPack> = listOf(
        CoinPack("starter", coins = 100, bonusCoins = 10, priceInr = 49, subtitle = "Quick chat starter"),
        CoinPack("popular", coins = 350, bonusCoins = 75, priceInr = 149, badge = "POPULAR", subtitle = "Best for daily calls"),
        CoinPack("value", coins = 800, bonusCoins = 200, priceInr = 299, badge = "BEST VALUE", subtitle = "20% extra bonus coins"),
        CoinPack("super", coins = 2000, bonusCoins = 600, priceInr = 699, badge = "SAVE 30%", subtitle = "Long video sessions"),
        CoinPack("vip", coins = 5000, bonusCoins = 1500, priceInr = 1499, badge = "VIP PACK", subtitle = "Maximum bonus rewards")
    )

    val virtualGifts: List<VirtualGift> = listOf(
        VirtualGift("rose", "🌹", "Rose", 10),
        VirtualGift("chai", "☕", "Masala Chai", 20),
        VirtualGift("heart", "💖", "Warm Heart", 35),
        VirtualGift("jhumka", "✨", "Jhumka", 50),
        VirtualGift("bouquet", "💐", "Bouquet", 75),
        VirtualGift("crown", "👑", "Royal Crown", 120)
    )

    val quickIcebreakers: List<String> = listOf(
        "Namaste! Kaise ho?",
        "Aaj ka din kaisa raha?",
        "Hindi mein baat karein?",
        "Voice call ke liye free ho?"
    )

    val defaultHosts: List<HostProfile> = listOf(
        HostProfile(
            id = "ananya",
            name = "Ananya",
            age = 25,
            city = "Jaipur",
            language = "Hindi",
            category = "Hindi",
            status = "ONLINE",
            bio = "Coffee lover, Bollywood music fan, and always happy to listen and chat about your day.",
            interests = "Music • Travel • Chai",
            avatarKey = "ananya",
            rating = 4.9f,
            followers = 1420,
            voiceRatePerMin = 12,
            videoRatePerMin = 28,
            chatRatePerMsg = 4
        ),
        HostProfile(
            id = "kavita",
            name = "Kavita",
            age = 29,
            city = "Lucknow",
            language = "Hindi • Awadhi",
            category = "Hindi",
            status = "ONLINE",
            bio = "Warm, thoughtful conversations about life, recipes, family stories, and daily stress relief.",
            interests = "Cooking • Shayari • Stories",
            avatarKey = "kavita",
            rating = 4.8f,
            followers = 2180,
            voiceRatePerMin = 15,
            videoRatePerMin = 32,
            chatRatePerMsg = 5
        ),
        HostProfile(
            id = "riya",
            name = "Riya",
            age = 23,
            city = "Mumbai",
            language = "Hindi • English",
            category = "New",
            status = "ONLINE",
            bio = "Weekend beach walks, podcasts, and fun late-evening audio hangouts with friendly vibes.",
            interests = "Movies • Podcasts • Fitness",
            avatarKey = "riya",
            rating = 4.7f,
            followers = 940,
            voiceRatePerMin = 10,
            videoRatePerMin = 25,
            chatRatePerMsg = 3
        ),
        HostProfile(
            id = "neha",
            name = "Neha",
            age = 26,
            city = "Chandigarh",
            language = "Punjabi • Hindi",
            category = "Regional",
            status = "ONLINE",
            bio = "Punjabi beats, road trip plans, and cheerful evening voice calls. Come say hello!",
            interests = "Punjabi Music • Driving • Food",
            avatarKey = "monogram_neha",
            rating = 4.9f,
            followers = 1860,
            voiceRatePerMin = 14,
            videoRatePerMin = 30,
            chatRatePerMsg = 4
        ),
        HostProfile(
            id = "simran",
            name = "Simran",
            age = 24,
            city = "Indore",
            language = "Hindi",
            category = "New",
            status = "BUSY",
            bio = "Friendly host who loves chatting about cricket, street food, and comedy shows.",
            interests = "Cricket • Comedy • Tea",
            avatarKey = "monogram_simran",
            rating = 4.6f,
            followers = 710,
            voiceRatePerMin = 10,
            videoRatePerMin = 24,
            chatRatePerMsg = 3
        ),
        HostProfile(
            id = "meera",
            name = "Meera",
            age = 30,
            city = "Pune",
            language = "Marathi • Hindi",
            category = "Regional",
            status = "ONLINE",
            bio = "Calm evening conversations, book talks, and positive energy after a long workday.",
            interests = "Books • Gardening • Art",
            avatarKey = "monogram_meera",
            rating = 4.8f,
            followers = 1590,
            voiceRatePerMin = 15,
            videoRatePerMin = 35,
            chatRatePerMsg = 5
        )
    )
}
