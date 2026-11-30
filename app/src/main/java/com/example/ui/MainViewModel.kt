package com.example.ui

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CloudSyncRepository
import com.example.data.DEFAULT_BUDGETS
import com.example.data.EXPENSE_CATEGORIES
import com.example.data.PreferencesRepository
import com.example.data.SEED_SAVINGS_GOALS
import com.example.data.SEED_TRANSACTIONS
import com.example.model.AppPreferences
import com.example.model.BackupPayload
import com.example.model.BudgetMap
import com.example.model.CategoryColorId
import com.example.model.CategoryIconId
import com.example.model.CloudUserProfile
import com.example.model.ColorMode
import com.example.model.CurrencyId
import com.example.model.CustomCategory
import com.example.model.CustomizeTab
import com.example.model.FontSizeId
import com.example.model.FontWeightId
import com.example.model.LanguageId
import com.example.model.LedgerDashboardData
import com.example.model.NavTab
import com.example.model.SavingsGoal
import com.example.model.SharedLedger
import com.example.model.ThemeId
import com.example.model.Transaction
import com.example.model.TransactionFilters
import com.example.model.TransactionType
import com.example.model.UiState
import com.example.util.compressUriToAvatarDataUrl
import com.example.util.compressUriToTransactionImageDataUrl
import com.example.util.getCurrencyConfig
import com.example.util.getTodayIso
import com.example.util.translateCategory
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.withContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val uid: String,
    private val appContext: Context,
    private val auth: FirebaseAuth,
    private val syncRepo: CloudSyncRepository,
    private val prefsRepo: PreferencesRepository
) : ViewModel() {

    private val jsonCodec = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val preferences: StateFlow<AppPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppPreferences()
    )

    val isOnline: StateFlow<Boolean> = observeConnectivity(appContext).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = true
    )

    private val _activeMonth = MutableStateFlow("2026-11")
    val activeMonth: StateFlow<String> = _activeMonth.asStateFlow()

    private val _activeTab = MutableStateFlow(NavTab.HOME)
    val activeTab: StateFlow<NavTab> = _activeTab.asStateFlow()

    private val _filters = MutableStateFlow(TransactionFilters())
    val filters: StateFlow<TransactionFilters> = _filters.asStateFlow()

    // Modal / Bottom sheet controls
    private val _showTransactionSheet = MutableStateFlow(false)
    val showTransactionSheet: StateFlow<Boolean> = _showTransactionSheet.asStateFlow()

    private val _editingTransaction = MutableStateFlow<Transaction?>(null)
    val editingTransaction: StateFlow<Transaction?> = _editingTransaction.asStateFlow()

    private val _defaultTransactionType = MutableStateFlow(TransactionType.EXPENSE)
    val defaultTransactionType: StateFlow<TransactionType> = _defaultTransactionType.asStateFlow()

    private val _showGoalSheet = MutableStateFlow(false)
    val showGoalSheet: StateFlow<Boolean> = _showGoalSheet.asStateFlow()

    private val _editingGoal = MutableStateFlow<SavingsGoal?>(null)
    val editingGoal: StateFlow<SavingsGoal?> = _editingGoal.asStateFlow()

    private val _showCustomizeSheet = MutableStateFlow(false)
    val showCustomizeSheet: StateFlow<Boolean> = _showCustomizeSheet.asStateFlow()

    private val _customizeInitialTab = MutableStateFlow(CustomizeTab.THEMES)
    val customizeInitialTab: StateFlow<CustomizeTab> = _customizeInitialTab.asStateFlow()

    private val _showAccountSheet = MutableStateFlow(false)
    val showAccountSheet: StateFlow<Boolean> = _showAccountSheet.asStateFlow()

    private val _showPrivacySheet = MutableStateFlow(false)
    val showPrivacySheet: StateFlow<Boolean> = _showPrivacySheet.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _bootstrapError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<UiState<LedgerDashboardData>> = syncRepo.observeUserProfile(uid)
        .flatMapLatest { profile ->
            if (profile == null || profile.activeLedgerId.isEmpty()) {
                flowOf(null)
            } else {
                syncRepo.observeSharedLedgerAndMonths(profile.activeLedgerId)
                    .map { (ledger, txs) ->
                        if (ledger == null) null
                        else LedgerDashboardData(profile, ledger, txs)
                    }
            }
        }
        .combine(_bootstrapError) { data, bootErr ->
            when {
                bootErr != null -> UiState.Error(bootErr)
                data != null -> UiState.Success(data)
                else -> UiState.Loading
            }
        }
        .catch { err ->
            if (err is CancellationException) throw err
            emit(UiState.Error(err.message ?: "Unable to load synced wallet."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading
        )

    init {
        ensureBootstrapped()
    }

    fun ensureBootstrapped() {
        val user = auth.currentUser ?: return
        viewModelScope.launch {
            _bootstrapError.value = null
            val currentPrefs = preferences.first()
            val result = syncRepo.bootstrapUserAndLedger(
                user = user,
                seedPersonalAvatar = currentPrefs.localPersonalAvatar,
                seedFamilyAvatar = currentPrefs.localFamilyAvatar
            )
            result.onFailure { err ->
                _bootstrapError.value = err.message ?: "Could not initialize your synced wallet."
            }
        }
    }

    fun setActiveMonth(monthKey: String) {
        _activeMonth.value = monthKey
    }

    fun setActiveTab(tab: NavTab) {
        _activeTab.value = tab
    }

    fun navigateToTransactionsForMonth(monthKey: String) {
        _filters.value = _filters.value.copy(month = monthKey)
        _activeTab.value = NavTab.TRANSACTIONS
    }

    fun updateFilters(transform: (TransactionFilters) -> TransactionFilters) {
        _filters.value = transform(_filters.value)
    }

    fun resetFilters() {
        _filters.value = TransactionFilters()
    }

    fun openNewTransaction(type: TransactionType) {
        _editingTransaction.value = null
        _defaultTransactionType.value = type
        _showTransactionSheet.value = true
    }

    fun openEditTransaction(tx: Transaction) {
        _editingTransaction.value = tx
        _defaultTransactionType.value = tx.transactionType
        _showTransactionSheet.value = true
    }

    fun closeTransactionSheet() {
        _showTransactionSheet.value = false
        _editingTransaction.value = null
    }

    fun openNewGoal() {
        _editingGoal.value = null
        _showGoalSheet.value = true
    }

    fun openEditGoal(goal: SavingsGoal) {
        _editingGoal.value = goal
        _showGoalSheet.value = true
    }

    fun closeGoalSheet() {
        _showGoalSheet.value = false
        _editingGoal.value = null
    }

    fun openCustomize(tab: CustomizeTab = CustomizeTab.THEMES) {
        _customizeInitialTab.value = tab
        _showCustomizeSheet.value = true
    }

    fun closeCustomize() {
        _showCustomizeSheet.value = false
    }

    fun openAccountSheet() {
        _showAccountSheet.value = true
    }

    fun closeAccountSheet() {
        _showAccountSheet.value = false
    }

    fun openPrivacySheet() {
        _showPrivacySheet.value = true
    }

    fun closePrivacySheet() {
        _showPrivacySheet.value = false
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(msg: String) {
        _feedbackMessage.value = msg
    }

    // --- Transactions ---

    suspend fun compressTransactionImage(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        compressUriToTransactionImageDataUrl(appContext, uri)
    }

    fun saveTransaction(
        amount: Long,
        type: TransactionType,
        category: String,
        description: String,
        date: String,
        imageData: String?,
        existing: Transaction?
    ) {
        val data = (uiState.value as? UiState.Success)?.data ?: return
        val user = auth.currentUser ?: return
        val tx = Transaction(
            id = existing?.id ?: "tx-${UUID.randomUUID().toString().take(8)}",
            type = type.value,
            amount = amount,
            category = category,
            description = description.trim(),
            date = date,
            createdAt = existing?.createdAt ?: System.currentTimeMillis(),
            imageData = imageData
        )
        viewModelScope.launch {
            syncRepo.saveTransaction(
                ledgerId = data.ledger.id,
                user = user,
                tx = tx,
                ledgerActiveMonths = data.ledger.activeMonths
            ).onSuccess {
                if (date.length >= 7) {
                    _activeMonth.value = date.substring(0, 7)
                }
                closeTransactionSheet()
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Could not save transaction."
            }
        }
    }

    fun deleteTransaction(tx: Transaction) {
        val data = (uiState.value as? UiState.Success)?.data ?: return
        val user = auth.currentUser ?: return
        viewModelScope.launch {
            syncRepo.deleteTransaction(data.ledger.id, user, tx)
                .onSuccess { closeTransactionSheet() }
                .onFailure { err ->
                    _feedbackMessage.value = err.message ?: "Could not delete transaction."
                }
        }
    }

    // --- Budgets ---

    private fun monthBudgetsWithFallback(ledger: SharedLedger, monthKey: String): MutableMap<String, Long> =
        (ledger.budgetsByMonth[monthKey] ?: DEFAULT_BUDGETS).toMutableMap()

    fun updateBudgetLimit(category: String, newLimit: Long) {
        val data = (uiState.value as? UiState.Success)?.data ?: return
        val mKey = _activeMonth.value
        val nextMap = data.ledger.budgetsByMonth.toMutableMap()
        val monthMap = monthBudgetsWithFallback(data.ledger, mKey)
        monthMap[category] = newLimit
        nextMap[mKey] = monthMap
        viewModelScope.launch {
            syncRepo.updateBudgets(data.ledger.id, nextMap)
                .onFailure { _feedbackMessage.value = it.message ?: "Failed to update budget." }
        }
    }

    fun deleteBudgetCategoryFromMonth(category: String) {
        val data = (uiState.value as? UiState.Success)?.data ?: return
        val mKey = _activeMonth.value
        val nextMap = data.ledger.budgetsByMonth.toMutableMap()
        val monthMap = monthBudgetsWithFallback(data.ledger, mKey)
        monthMap[category] = -1L
        nextMap[mKey] = monthMap
        viewModelScope.launch {
            syncRepo.updateBudgets(data.ledger.id, nextMap)
                .onFailure { _feedbackMessage.value = it.message ?: "Failed to remove budget category." }
        }
    }

    fun restoreBudgetCategory(category: String) {
        val data = (uiState.value as? UiState.Success)?.data ?: return
        val mKey = _activeMonth.value
        val fallback = DEFAULT_BUDGETS[category] ?: getCurrencyConfig(preferences.value.currencyId).defaultCustomBudget
        val nextMap = data.ledger.budgetsByMonth.toMutableMap()
        val monthMap = monthBudgetsWithFallback(data.ledger, mKey)
        monthMap[category] = fallback
        nextMap[mKey] = monthMap
        viewModelScope.launch {
            syncRepo.updateBudgets(data.ledger.id, nextMap)
                .onFailure { _feedbackMessage.value = it.message ?: "Failed to restore category." }
        }
    }

    fun restoreAllDeletedBudgetCategories() {
        val data = (uiState.value as? UiState.Success)?.data ?: return
        val mKey = _activeMonth.value
        val defaultCustom = getCurrencyConfig(preferences.value.currencyId).defaultCustomBudget
        val nextMap = data.ledger.budgetsByMonth.toMutableMap()
        val monthMap = monthBudgetsWithFallback(data.ledger, mKey)
        monthMap.keys.toList().forEach { cat ->
            if ((monthMap[cat] ?: 0L) < 0L) {
                monthMap[cat] = DEFAULT_BUDGETS[cat] ?: defaultCustom
            }
        }
        nextMap[mKey] = monthMap
        viewModelScope.launch {
            syncRepo.updateBudgets(data.ledger.id, nextMap)
                .onFailure { _feedbackMessage.value = it.message ?: "Failed to restore categories." }
        }
    }

    fun resetMonthBudgetsToDefault() {
        val data = (uiState.value as? UiState.Success)?.data ?: return
        val mKey = _activeMonth.value
        val nextMap = data.ledger.budgetsByMonth.toMutableMap()
        nextMap[mKey] = DEFAULT_BUDGETS
        viewModelScope.launch {
            syncRepo.updateBudgets(data.ledger.id, nextMap)
                .onFailure { _feedbackMessage.value = it.message ?: "Failed to reset budgets." }
        }
    }

    // --- Custom Categories ---

    fun addCustomCategory(
        name: String,
        type: TransactionType,
        icon: CategoryIconId,
        color: CategoryColorId,
        onComplete: () -> Unit
    ) {
        val data = (uiState.value as? UiState.Success)?.data ?: return
        val newCat = CustomCategory(
            id = "cat-${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            type = type.value,
            icon = icon.value,
            color = color.value,
            createdAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            syncRepo.saveCustomCategory(data.ledger.id, newCat)
                .onSuccess {
                    if (type == TransactionType.EXPENSE && !EXPENSE_CATEGORIES.contains(newCat.name)) {
                        val mKey = _activeMonth.value
                        val currentMonth = data.ledger.budgetsByMonth[mKey] ?: DEFAULT_BUDGETS
                        if (!currentMonth.containsKey(newCat.name)) {
                            val updatedMonth = currentMonth.toMutableMap().apply {
                                put(newCat.name, getCurrencyConfig(preferences.value.currencyId).defaultCustomBudget)
                            }
                            val nextBudgets = data.ledger.budgetsByMonth.toMutableMap().apply {
                                put(mKey, updatedMonth)
                            }
                            syncRepo.updateBudgets(data.ledger.id, nextBudgets)
                        }
                    }
                    onComplete()
                }
                .onFailure { _feedbackMessage.value = it.message ?: "Failed to save custom category." }
        }
    }

    fun deleteCustomCategory(categoryId: String) {
        val data = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            syncRepo.deleteCustomCategory(data.ledger.id, categoryId)
                .onFailure { _feedbackMessage.value = it.message ?: "Failed to delete category." }
        }
    }

    // --- Savings Goals ---

    fun saveGoal(
        name: String,
        targetAmount: Long,
        savedAmount: Long,
        targetDate: String?,
        color: CategoryColorId,
        existing: SavingsGoal?
    ) {
        val data = (uiState.value as? UiState.Success)?.data ?: return
        val goal = SavingsGoal(
            id = existing?.id ?: "goal-${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            targetAmount = targetAmount,
            savedAmount = savedAmount,
            targetDate = targetDate?.takeIf { it.isNotBlank() },
            icon = existing?.icon ?: "piggy",
            color = color.value,
            createdAt = existing?.createdAt ?: System.currentTimeMillis()
        )
        viewModelScope.launch {
            syncRepo.saveSavingsGoal(data.ledger.id, goal)
                .onSuccess { closeGoalSheet() }
                .onFailure { _feedbackMessage.value = it.message ?: "Failed to save savings goal." }
        }
    }

    fun contributeGoal(
        goal: SavingsGoal,
        mode: String, // "add" or "withdraw"
        delta: Long,
        recordTransaction: Boolean
    ) {
        val data = (uiState.value as? UiState.Success)?.data ?: return
        val user = auth.currentUser ?: return
        val nextSaved = if (mode == "add") {
            goal.savedAmount + delta
        } else {
            (goal.savedAmount - delta).coerceAtLeast(0L)
        }
        val updatedGoal = goal.copy(savedAmount = nextSaved)

        viewModelScope.launch {
            syncRepo.saveSavingsGoal(data.ledger.id, updatedGoal)
                .onSuccess {
                    if (recordTransaction) {
                        val today = getTodayIso()
                        val tx = Transaction(
                            id = "tx-${UUID.randomUUID().toString().take(8)}",
                            type = if (mode == "add") "expense" else "income",
                            amount = delta,
                            category = translateCategory("Other", LanguageId.EN),
                            description = if (mode == "add") "Savings: ${goal.name}" else "Withdrawal: ${goal.name}",
                            date = today,
                            createdAt = System.currentTimeMillis()
                        )
                        syncRepo.saveTransaction(
                            ledgerId = data.ledger.id,
                            user = user,
                            tx = tx,
                            ledgerActiveMonths = data.ledger.activeMonths
                        )
                    }
                    closeGoalSheet()
                }
                .onFailure { _feedbackMessage.value = it.message ?: "Failed to update goal." }
        }
    }

    fun deleteGoal(goalId: String) {
        val data = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            syncRepo.deleteSavingsGoal(data.ledger.id, goalId)
                .onSuccess { closeGoalSheet() }
                .onFailure { _feedbackMessage.value = it.message ?: "Failed to delete goal." }
        }
    }

    // --- Avatars & Family Wallet Sync ---

    suspend fun updatePersonalAvatarValue(avatarValue: String): Result<Unit> {
        val data = (uiState.value as? UiState.Success)?.data
        prefsRepo.setLocalPersonalAvatar(avatarValue)
        return if (data != null) {
            syncRepo.updatePersonalAvatar(uid, data.ledger.id, avatarValue)
        } else {
            Result.success(Unit)
        }
    }

    suspend fun updatePersonalAvatarFromUri(uri: Uri): Result<Unit> {
        val encoded = compressUriToAvatarDataUrl(appContext, uri)
            .getOrElse { return Result.failure(it) }
        return updatePersonalAvatarValue(encoded)
    }

    suspend fun updateFamilyAvatarValue(avatarValue: String): Result<Unit> {
        val data = (uiState.value as? UiState.Success)?.data
        prefsRepo.setLocalFamilyAvatar(avatarValue)
        return if (data != null) {
            syncRepo.updateFamilyAvatar(data.ledger.id, avatarValue)
        } else {
            Result.success(Unit)
        }
    }

    suspend fun updateFamilyAvatarFromUri(uri: Uri): Result<Unit> {
        val encoded = compressUriToAvatarDataUrl(appContext, uri)
            .getOrElse { return Result.failure(it) }
        return updateFamilyAvatarValue(encoded)
    }

    suspend fun renameLedger(newName: String): Result<Unit> {
        val data = (uiState.value as? UiState.Success)?.data
            ?: return Result.failure(Exception("Wallet not loaded."))
        return syncRepo.updateLedgerName(data.ledger.id, newName)
    }

    suspend fun joinByInviteCode(code: String): Result<Pair<String, String>> {
        val user = auth.currentUser ?: return Result.failure(Exception("Not signed in."))
        return syncRepo.joinSharedLedgerByCode(user, code)
    }

    suspend fun rotateInviteCode(): Result<String> {
        val data = (uiState.value as? UiState.Success)?.data
            ?: return Result.failure(Exception("Wallet not loaded."))
        return syncRepo.rotateInviteCode(data.ledger, uid)
    }

    suspend fun switchToPersonalWallet(): Result<Unit> {
        val data = (uiState.value as? UiState.Success)?.data
            ?: return Result.failure(Exception("Profile not loaded."))
        return syncRepo.switchActiveLedger(uid, data.profile.personalLedgerId)
    }

    suspend fun leaveSharedWallet(): Result<Unit> {
        val data = (uiState.value as? UiState.Success)?.data
            ?: return Result.failure(Exception("Wallet not loaded."))
        val user = auth.currentUser ?: return Result.failure(Exception("Not signed in."))
        return syncRepo.leaveSharedLedger(user, data.ledger.id, data.profile.personalLedgerId)
    }

    // --- Backup JSON & Privacy Data Actions ---

    fun createBackupJsonString(): String? {
        val data = (uiState.value as? UiState.Success)?.data ?: return null
        val payload = BackupPayload(
            app = "MoneyTrack",
            exportedAt = Instant.now().toString(),
            transactions = data.transactions,
            budgetsByMonth = data.ledger.budgetsByMonth,
            customCategories = data.ledger.customCategories.values.toList(),
            savingsGoals = data.ledger.savingsGoals.values.toList()
        )
        return jsonCodec.encodeToString(payload)
    }

    fun importBackupJson(rawJson: String): Result<Int> {
        val data = (uiState.value as? UiState.Success)?.data
            ?: return Result.failure(Exception("Wallet not ready yet."))
        val user = auth.currentUser ?: return Result.failure(Exception("Not signed in."))
        val parsed = runCatching { jsonCodec.decodeFromString<BackupPayload>(rawJson) }
            .getOrElse { return Result.failure(Exception("Invalid backup JSON file.")) }

        val mergedBudgets = parsed.budgetsByMonth.ifEmpty { data.ledger.budgetsByMonth }
        viewModelScope.launch {
            syncRepo.replaceCloudTransactionsAndBudgets(
                ledgerId = data.ledger.id,
                user = user,
                nextTransactions = parsed.transactions,
                nextBudgetsByMonth = mergedBudgets,
                existingActiveMonths = data.ledger.activeMonths,
                nextCustomCategories = parsed.customCategories,
                nextSavingsGoals = parsed.savingsGoals
            ).onFailure {
                _feedbackMessage.value = it.message ?: "Failed to import backup."
            }
        }
        return Result.success(parsed.transactions.size)
    }

    fun restoreSampleData(): Result<Unit> {
        val data = (uiState.value as? UiState.Success)?.data
            ?: return Result.failure(Exception("Wallet not ready."))
        val user = auth.currentUser ?: return Result.failure(Exception("Not signed in."))
        viewModelScope.launch {
            syncRepo.replaceCloudTransactionsAndBudgets(
                ledgerId = data.ledger.id,
                user = user,
                nextTransactions = SEED_TRANSACTIONS,
                nextBudgetsByMonth = mapOf("2026-11" to DEFAULT_BUDGETS),
                existingActiveMonths = data.ledger.activeMonths,
                nextCustomCategories = null,
                nextSavingsGoals = SEED_SAVINGS_GOALS
            ).onSuccess {
                _activeMonth.value = "2026-11"
            }.onFailure {
                _feedbackMessage.value = it.message ?: "Failed to restore sample data."
            }
        }
        return Result.success(Unit)
    }

    fun clearAllTransactions(): Result<Unit> {
        val data = (uiState.value as? UiState.Success)?.data
            ?: return Result.failure(Exception("Wallet not ready."))
        val user = auth.currentUser ?: return Result.failure(Exception("Not signed in."))
        viewModelScope.launch {
            syncRepo.replaceCloudTransactionsAndBudgets(
                ledgerId = data.ledger.id,
                user = user,
                nextTransactions = emptyList(),
                nextBudgetsByMonth = data.ledger.budgetsByMonth,
                existingActiveMonths = data.ledger.activeMonths
            ).onFailure {
                _feedbackMessage.value = it.message ?: "Failed to clear transactions."
            }
        }
        return Result.success(Unit)
    }

    // --- Preferences Updates ---

    fun setThemeId(themeId: ThemeId) = viewModelScope.launch { prefsRepo.setThemeId(themeId) }
    fun setColorMode(mode: ColorMode) = viewModelScope.launch { prefsRepo.setColorMode(mode) }
    fun setFontSize(sizeId: FontSizeId) = viewModelScope.launch { prefsRepo.setFontSize(sizeId) }
    fun setFontWeight(weightId: FontWeightId) = viewModelScope.launch { prefsRepo.setFontWeight(weightId) }
    fun setCurrency(currencyId: CurrencyId) = viewModelScope.launch { prefsRepo.setCurrencyId(currencyId) }
    fun setLanguage(languageId: LanguageId) = viewModelScope.launch { prefsRepo.setLanguageId(languageId) }
    fun resetAppearanceDefaults() = viewModelScope.launch { prefsRepo.resetAppearanceDefaults() }

    private fun observeConnectivity(context: Context) = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        fun currentStatus(): Boolean {
            val net = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(net) ?: return false
            return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }

        trySend(currentStatus())
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }

            override fun onLost(network: Network) {
                trySend(currentStatus())
            }
        }
        cm.registerDefaultNetworkCallback(callback)
        awaitClose { cm.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()

    class Factory(
        private val uid: String,
        private val appContext: Context,
        private val auth: FirebaseAuth,
        private val syncRepo: CloudSyncRepository,
        private val prefsRepo: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(uid, appContext, auth, syncRepo, prefsRepo) as T
        }
    }
}
