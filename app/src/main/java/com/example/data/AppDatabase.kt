package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        HostProfile::class,
        ChatMessage::class,
        CallRecord::class,
        WalletTransaction::class,
        UserAccount::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun hostDao(): HostDao
    abstract fun chatDao(): ChatDao
    abstract fun callDao(): CallDao
    abstract fun walletDao(): WalletDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "baatcheet_local.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    seedDatabase(database)
                                }
                            }
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun seedDatabase(db: AppDatabase) {
            db.hostDao().upsertAll(CatalogData.defaultHosts)
            db.walletDao().upsertAccount(UserAccount())
            db.walletDao().insertTransaction(
                WalletTransaction(
                    type = "BONUS",
                    title = "Welcome Bonus Coins",
                    subtitle = "Try chat, gifts, voice & video calls",
                    coinsDelta = 150,
                    amountInr = 0,
                    timestamp = System.currentTimeMillis() - 3_600_000L
                )
            )
            db.chatDao().insertMessage(
                ChatMessage(
                    hostId = "ananya",
                    sender = "HOST",
                    text = "Namaste! BaatCheet pe swagat hai 😊 Kaise ho? Free ho toh chai pe baat karein!",
                    coinsSpent = 0,
                    timestamp = System.currentTimeMillis() - 1_800_000L,
                    read = false
                )
            )
        }
    }
}
