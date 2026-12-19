package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HostDao {
    @Query("SELECT * FROM hosts ORDER BY CASE status WHEN 'ONLINE' THEN 0 WHEN 'BUSY' THEN 1 ELSE 2 END, rating DESC")
    fun observeHosts(): Flow<List<HostProfile>>

    @Query("SELECT * FROM hosts WHERE id = :hostId LIMIT 1")
    fun observeHost(hostId: String): Flow<HostProfile?>

    @Query("SELECT * FROM hosts WHERE id = :hostId LIMIT 1")
    suspend fun getHostById(hostId: String): HostProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(hosts: List<HostProfile>)

    @Query("UPDATE hosts SET favorite = :favorite WHERE id = :hostId")
    suspend fun setFavorite(hostId: String, favorite: Boolean)

    @Query("UPDATE hosts SET blocked = :blocked WHERE id = :hostId")
    suspend fun setBlocked(hostId: String, blocked: Boolean)

    @Query("UPDATE hosts SET reported = 1 WHERE id = :hostId")
    suspend fun markReported(hostId: String)

    @Query("DELETE FROM hosts")
    suspend fun clearAll()
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages WHERE hostId = :hostId ORDER BY timestamp ASC")
    fun observeMessagesForHost(hostId: String): Flow<List<ChatMessage>>

    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC")
    fun observeAllMessages(): Flow<List<ChatMessage>>

    @Insert
    suspend fun insertMessage(message: ChatMessage): Long

    @Query("UPDATE chat_messages SET read = 1 WHERE hostId = :hostId")
    suspend fun markThreadRead(hostId: String)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAll()
}

@Dao
interface CallDao {
    @Query("SELECT * FROM call_records ORDER BY timestamp DESC")
    fun observeCalls(): Flow<List<CallRecord>>

    @Insert
    suspend fun insertCall(record: CallRecord): Long

    @Query("DELETE FROM call_records")
    suspend fun clearAll()
}

@Dao
interface WalletDao {
    @Query("SELECT * FROM user_account WHERE id = 1 LIMIT 1")
    fun observeAccount(): Flow<UserAccount?>

    @Query("SELECT * FROM user_account WHERE id = 1 LIMIT 1")
    suspend fun getAccount(): UserAccount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: UserAccount)

    @Query("SELECT * FROM wallet_transactions ORDER BY timestamp DESC")
    fun observeTransactions(): Flow<List<WalletTransaction>>

    @Insert
    suspend fun insertTransaction(transaction: WalletTransaction): Long

    @Query("DELETE FROM wallet_transactions")
    suspend fun clearTransactions()
}
