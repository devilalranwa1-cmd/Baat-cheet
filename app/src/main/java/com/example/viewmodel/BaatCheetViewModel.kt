package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BaatCheetRepository
import com.example.data.CallRecord
import com.example.data.ChatMessage
import com.example.data.CoinPack
import com.example.data.ConversationSummary
import com.example.data.HostProfile
import com.example.data.UserAccount
import com.example.data.VirtualGift
import com.example.data.WalletActionResult
import com.example.data.WalletTransaction
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveCallState(
    val host: HostProfile,
    val callType: String, // "VOICE" or "VIDEO"
    val elapsedSeconds: Int = 0,
    val coinsCharged: Int = 0,
    val muted: Boolean = false,
    val speakerOn: Boolean = true,
    val videoEnabled: Boolean = true,
    val frontCamera: Boolean = true,
    val lowCoinsWarning: Boolean = false,
    val ratePerMinute: Int = 12,
    val endingReason: String? = null
)

data class LowCoinsPrompt(
    val required: Int,
    val available: Int,
    val actionLabel: String
)

class BaatCheetViewModel(
    private val repository: BaatCheetRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val hosts: StateFlow<List<HostProfile>> = repository.hosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val account: StateFlow<UserAccount> = repository.observeAccountSafe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserAccount())

    val transactions: StateFlow<List<WalletTransaction>> = repository.transactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calls: StateFlow<List<CallRecord>> = repository.calls
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val conversations: StateFlow<List<ConversationSummary>> = combine(
        repository.hosts,
        repository.allMessages
    ) { hostList, messages ->
        val hostMap = hostList.filter { !it.blocked }.associateBy { it.id }
        messages.groupBy { it.hostId }
            .mapNotNull { (hostId, thread) ->
                val host = hostMap[hostId] ?: return@mapNotNull null
                val latest = thread.maxByOrNull { it.timestamp } ?: return@mapNotNull null
                val unread = thread.count { it.sender == "HOST" && !it.read }
                ConversationSummary(host, latest, unread)
            }
            .sortedByDescending { it.lastMessage.timestamp }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedFilter = MutableStateFlow("All")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeCall = MutableStateFlow<ActiveCallState?>(null)
    val activeCall: StateFlow<ActiveCallState?> = _activeCall.asStateFlow()

    private val _lowCoinsPrompt = MutableStateFlow<LowCoinsPrompt?>(null)
    val lowCoinsPrompt: StateFlow<LowCoinsPrompt?> = _lowCoinsPrompt.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents = _toastEvents.asSharedFlow()

    private var callTimerJob: Job? = null

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun dismissLowCoinsPrompt() {
        _lowCoinsPrompt.value = null
    }

    fun observeHost(hostId: String) = repository.observeHost(hostId)

    fun observeMessages(hostId: String): StateFlow<List<ChatMessage>> =
        repository.observeMessages(hostId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun markThreadRead(hostId: String) {
        viewModelScope.launch { repository.markThreadRead(hostId) }
    }

    fun toggleFavorite(host: HostProfile) {
        viewModelScope.launch {
            repository.toggleFavorite(host.id, !host.favorite)
            val msg = if (!host.favorite) "Added ${host.name} to favorites" else "Removed ${host.name} from favorites"
            _toastEvents.tryEmit(msg)
        }
    }

    fun blockHost(host: HostProfile) {
        viewModelScope.launch {
            repository.setBlocked(host.id, true)
            _toastEvents.tryEmit("${host.name} has been blocked.")
        }
    }

    fun unblockHost(host: HostProfile) {
        viewModelScope.launch {
            repository.setBlocked(host.id, false)
            _toastEvents.tryEmit("${host.name} has been unblocked.")
        }
    }

    fun reportHost(host: HostProfile) {
        viewModelScope.launch {
            repository.reportHost(host.id)
            _toastEvents.tryEmit("Report saved locally. Thank you for keeping BaatCheet respectful.")
        }
    }

    fun sendMessage(host: HostProfile, text: String) {
        viewModelScope.launch {
            when (val res = repository.sendMessage(host, text)) {
                is WalletActionResult.Success -> {
                    launch { repository.insertDemoReply(host, text, isGift = false) }
                }
                is WalletActionResult.InsufficientCoins -> {
                    _lowCoinsPrompt.value = LowCoinsPrompt(
                        required = res.required,
                        available = res.available,
                        actionLabel = "sending a message to ${host.name}"
                    )
                }
                is WalletActionResult.Failed -> _toastEvents.tryEmit(res.message)
            }
        }
    }

    fun sendGift(host: HostProfile, gift: VirtualGift, triggerReply: Boolean = true) {
        viewModelScope.launch {
            when (val res = repository.sendGift(host, gift)) {
                is WalletActionResult.Success -> {
                    _toastEvents.tryEmit("Sent ${gift.emoji} ${gift.name} to ${host.name} (-${gift.coins} coins)")
                    if (triggerReply) {
                        launch { repository.insertDemoReply(host, gift.name, isGift = true) }
                    }
                }
                is WalletActionResult.InsufficientCoins -> {
                    _lowCoinsPrompt.value = LowCoinsPrompt(
                        required = res.required,
                        available = res.available,
                        actionLabel = "sending ${gift.name}"
                    )
                }
                is WalletActionResult.Failed -> _toastEvents.tryEmit(res.message)
            }
        }
    }

    fun rechargePack(pack: CoinPack) {
        viewModelScope.launch {
            when (repository.rechargePack(pack)) {
                is WalletActionResult.Success -> {
                    _toastEvents.tryEmit("+${pack.totalCoins} coins added to your wallet!")
                }
                is WalletActionResult.InsufficientCoins -> Unit
                is WalletActionResult.Failed -> _toastEvents.tryEmit("Recharge failed. Please try again.")
            }
        }
    }

    fun claimDailyBonus() {
        viewModelScope.launch {
            when (val res = repository.claimDailyBonus()) {
                is WalletActionResult.Success -> _toastEvents.tryEmit("+25 daily bonus coins claimed!")
                is WalletActionResult.Failed -> _toastEvents.tryEmit(res.message)
                is WalletActionResult.InsufficientCoins -> Unit
            }
        }
    }

    fun updateProfile(
        displayName: String,
        city: String,
        language: String,
        bio: String,
        photoUri: String?,
        creatorModeEnabled: Boolean,
        hostSharePercent: Int
    ) {
        viewModelScope.launch {
            repository.updateProfile(
                displayName = displayName,
                city = city,
                language = language,
                bio = bio,
                photoUri = photoUri,
                creatorModeEnabled = creatorModeEnabled,
                hostSharePercent = hostSharePercent
            )
            _toastEvents.tryEmit("Profile saved")
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            endActiveCall(status = "CANCELLED")
            repository.resetDemoData()
            _toastEvents.tryEmit("Demo data reset to starter state.")
        }
    }

    fun startCall(host: HostProfile, callType: String): Boolean {
        val rate = if (callType == "VIDEO") host.videoRatePerMin else host.voiceRatePerMin
        val currentBalance = account.value.coinBalance
        if (currentBalance < rate) {
            _lowCoinsPrompt.value = LowCoinsPrompt(
                required = rate,
                available = currentBalance,
                actionLabel = "starting a ${if (callType == "VIDEO") "video" else "voice"} call with ${host.name}"
            )
            return false
        }

        callTimerJob?.cancel()
        _activeCall.value = ActiveCallState(
            host = host,
            callType = callType,
            elapsedSeconds = 0,
            coinsCharged = 0,
            muted = false,
            speakerOn = true,
            videoEnabled = callType == "VIDEO",
            frontCamera = true,
            lowCoinsWarning = currentBalance < rate * 2,
            ratePerMinute = rate
        )

        callTimerJob = viewModelScope.launch {
            // Deduct minute 1 immediately on connect
            val firstMinute = repository.chargeCallCoins(host, callType, rate, minuteNumber = 1)
            if (firstMinute is WalletActionResult.InsufficientCoins) {
                _activeCall.value = null
                _lowCoinsPrompt.value = LowCoinsPrompt(
                    required = firstMinute.required,
                    available = firstMinute.available,
                    actionLabel = "starting the call"
                )
                return@launch
            }
            _activeCall.value = _activeCall.value?.copy(coinsCharged = rate)

            while (true) {
                delay(1000L)
                val state = _activeCall.value ?: break
                val nextSeconds = state.elapsedSeconds + 1
                val bal = account.value.coinBalance
                _activeCall.value = state.copy(
                    elapsedSeconds = nextSeconds,
                    lowCoinsWarning = bal < state.ratePerMinute
                )

                // Every full minute mark, charge next minute
                if (nextSeconds % 60 == 0) {
                    val minuteNum = (nextSeconds / 60) + 1
                    val charge = repository.chargeCallCoins(
                        host = state.host,
                        callType = state.callType,
                        coins = state.ratePerMinute,
                        minuteNumber = minuteNum
                    )
                    if (charge is WalletActionResult.InsufficientCoins) {
                        _toastEvents.tryEmit("Call ended due to low coin balance.")
                        repository.saveCallRecord(
                            host = state.host,
                            callType = state.callType,
                            durationSeconds = nextSeconds,
                            coinsSpent = state.coinsCharged,
                            status = "ENDED_LOW_COINS"
                        )
                        _activeCall.value = null
                        _lowCoinsPrompt.value = LowCoinsPrompt(
                            required = state.ratePerMinute,
                            available = charge.available,
                            actionLabel = "continuing your call with ${state.host.name}"
                        )
                        break
                    } else {
                        _activeCall.value = _activeCall.value?.copy(
                            coinsCharged = state.coinsCharged + state.ratePerMinute
                        )
                    }
                }
            }
        }
        return true
    }

    fun toggleMute() {
        _activeCall.value = _activeCall.value?.let { it.copy(muted = !it.muted) }
    }

    fun toggleSpeaker() {
        _activeCall.value = _activeCall.value?.let { it.copy(speakerOn = !it.speakerOn) }
    }

    fun toggleVideo() {
        _activeCall.value = _activeCall.value?.let { it.copy(videoEnabled = !it.videoEnabled) }
    }

    fun flipCamera() {
        _activeCall.value = _activeCall.value?.let { it.copy(frontCamera = !it.frontCamera) }
    }

    fun endActiveCall(status: String = "COMPLETED") {
        val snapshot = _activeCall.value
        callTimerJob?.cancel()
        callTimerJob = null
        _activeCall.value = null
        if (snapshot != null && status != "CANCELLED") {
            viewModelScope.launch {
                repository.saveCallRecord(
                    host = snapshot.host,
                    callType = snapshot.callType,
                    durationSeconds = snapshot.elapsedSeconds.coerceAtLeast(1),
                    coinsSpent = snapshot.coinsCharged,
                    status = status
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        callTimerJob?.cancel()
    }
}

class BaatCheetViewModelFactory(
    private val repository: BaatCheetRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BaatCheetViewModel::class.java)) {
            return BaatCheetViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
