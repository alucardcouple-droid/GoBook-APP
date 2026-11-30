package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CloudSyncRepository
import com.example.data.PreferencesRepository
import com.example.model.AppPreferences
import com.example.model.ColorMode
import com.example.model.CustomizeTab
import com.example.model.NavTab
import com.example.model.Transaction
import com.example.model.TransactionType
import com.example.model.UiState
import com.example.ui.MainViewModel
import com.example.ui.auth.AuthHelper
import com.example.ui.auth.AuthScreen
import com.example.ui.components.FluidButton
import com.example.ui.components.FluidOutlinedButton
import com.example.ui.components.GlassAmbientBackground
import com.example.ui.components.ImagePreviewDialog
import com.example.ui.components.MoneyTrackTopBar
import com.example.ui.components.OfflineBanner
import com.example.ui.screens.BudgetScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.sheets.AccountSyncModalSheet
import com.example.ui.sheets.CustomizeModalSheet
import com.example.ui.sheets.GoalModalSheet
import com.example.ui.sheets.PrivacyDataModalSheet
import com.example.ui.sheets.ShareSnapshotModalSheet
import com.example.ui.sheets.TransactionModalSheet
import com.example.ui.theme.MoneyTrackTheme
import com.example.ui.theme.MoneyTrackThemeTokens
import com.example.util.createCsvExport
import com.example.util.getTodayIso
import com.example.util.getTranslations
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val appContext = applicationContext
        val prefsRepo = PreferencesRepository(appContext)

        setContent {
            val prefs by prefsRepo.preferencesFlow.collectAsStateWithLifecycle(initialValue = AppPreferences())
            val isDark = prefs.colorMode == ColorMode.DARK
            val view = LocalView.current
            if (!view.isInEditMode) {
                LaunchedEffect(isDark) {
                    val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !isDark
                    controller.isAppearanceLightNavigationBars = !isDark
                }
            }

            var services by remember { mutableStateOf<Pair<FirebaseAuth, CloudSyncRepository>?>(null) }
            LaunchedEffect(Unit) {
                withFrameNanos { }
                services = withContext(Dispatchers.IO) {
                    val auth = Firebase.auth
                    val db = FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
                    auth to CloudSyncRepository(db, auth)
                }
            }

            MoneyTrackTheme(
                themeId = prefs.themeId,
                colorMode = prefs.colorMode,
                fontSizeId = prefs.fontSize,
                fontWeightId = prefs.fontWeight
            ) {
                val readyServices = services
                if (readyServices == null) {
                    GlassAmbientBackground(modifier = Modifier.fillMaxSize())
                } else {
                    MoneyTrackRoot(
                        auth = readyServices.first,
                        syncRepo = readyServices.second,
                        prefsRepo = prefsRepo
                    )
                }
            }
        }
    }
}

@Composable
private fun MoneyTrackRoot(
    auth: FirebaseAuth,
    syncRepo: CloudSyncRepository,
    prefsRepo: PreferencesRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentUser by remember { mutableStateOf<FirebaseUser?>(auth.currentUser) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var autoTried by remember { mutableStateOf(false) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(currentUser) {
        if (currentUser == null && !autoTried) {
            autoTried = true
            withFrameNanos { }
            delay(450)
            AuthHelper.attemptAutoSignIn(context, auth)
        }
    }

    val activeUid = currentUser?.uid
    if (activeUid != null) {
        key(activeUid) {
            val viewModel: MainViewModel = viewModel(
                key = activeUid,
                factory = MainViewModel.Factory(
                    uid = activeUid,
                    appContext = context.applicationContext,
                    auth = auth,
                    syncRepo = syncRepo,
                    prefsRepo = prefsRepo
                )
            )
            MainAppScaffold(
                viewModel = viewModel,
                onSignOut = {
                    scope.launch {
                        AuthHelper.signOut(context, auth)
                    }
                }
            )
        }
    } else {
        AuthScreen(
            isSigningIn = isSigningIn,
            errorMessage = authError,
            onGoogleSignInClick = {
                scope.launch {
                    isSigningIn = true
                    authError = null
                    val result = AuthHelper.signInWithGoogle(context, auth)
                    result.onFailure { err ->
                        val msg = err.message
                        if (msg != null && !msg.contains("cancelled", ignoreCase = true)) {
                            authError = msg
                        }
                    }
                    isSigningIn = false
                }
            }
        )
    }
}

@Composable
private fun MainAppScaffold(
    viewModel: MainViewModel,
    onSignOut: () -> Unit
) {
    val colors = MoneyTrackThemeTokens.colors
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val activeMonth by viewModel.activeMonth.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()

    val showTxSheet by viewModel.showTransactionSheet.collectAsStateWithLifecycle()
    val editingTx by viewModel.editingTransaction.collectAsStateWithLifecycle()
    val defaultTxType by viewModel.defaultTransactionType.collectAsStateWithLifecycle()

    val showGoalSheet by viewModel.showGoalSheet.collectAsStateWithLifecycle()
    val editingGoal by viewModel.editingGoal.collectAsStateWithLifecycle()

    val showCustomizeSheet by viewModel.showCustomizeSheet.collectAsStateWithLifecycle()
    val customizeInitialTab by viewModel.customizeInitialTab.collectAsStateWithLifecycle()

    val showAccountSheet by viewModel.showAccountSheet.collectAsStateWithLifecycle()
    val showPrivacySheet by viewModel.showPrivacySheet.collectAsStateWithLifecycle()
    val feedbackMsg by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    var previewImagePayload by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showShareSnapshotSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val t = remember(prefs.languageId) { getTranslations(prefs.languageId) }

    var pendingCsvRows by remember { mutableStateOf<List<Transaction>>(emptyList()) }
    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri == null || pendingCsvRows.isEmpty()) return@rememberLauncherForActivityResult
        val csvContent = createCsvExport(pendingCsvRows, prefs.currencyId)
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(csvContent.toByteArray(Charsets.UTF_8))
            } ?: error("Cannot write CSV file.")
        }.onSuccess {
            viewModel.showFeedback("Exported ${pendingCsvRows.size} transactions to CSV.")
        }.onFailure { err ->
            viewModel.showFeedback(err.message ?: "Could not save CSV.")
        }
    }

    LaunchedEffect(feedbackMsg) {
        val msg = feedbackMsg
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    BackHandler(enabled = activeTab != NavTab.HOME) {
        viewModel.setActiveTab(NavTab.HOME)
    }

    val navItems = listOf(
        Triple(NavTab.HOME, t.nav.home, Icons.Rounded.Home),
        Triple(NavTab.TRANSACTIONS, t.nav.transactions, Icons.AutoMirrored.Rounded.ReceiptLong),
        Triple(NavTab.BUDGET, t.nav.budget, Icons.Rounded.AccountBalanceWallet),
        Triple(NavTab.STATISTICS, t.nav.statistics, Icons.Rounded.BarChart)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        GlassAmbientBackground(modifier = Modifier.fillMaxSize())

        val loadedData = (uiState as? UiState.Success)?.data
        val activePersonalAvatar = loadedData?.let {
            it.profile.photoData ?: it.ledger.memberAvatars[it.profile.uid]
        } ?: prefs.localPersonalAvatar
        val activeFamilyAvatar = loadedData?.ledger?.familyAvatar ?: prefs.localFamilyAvatar

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                MoneyTrackTopBar(
                    displayName = loadedData?.profile?.displayName ?: t.topBar.syncing,
                    personalAvatar = activePersonalAvatar,
                    isSynced = loadedData != null,
                    t = t,
                    onOpenCustomize = { viewModel.openCustomize() },
                    onOpenAccount = { viewModel.openAccountSheet() },
                    onOpenPrivacy = { viewModel.openPrivacySheet() }
                )
            },
            bottomBar = {
                if (!useRail && loadedData != null) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(thickness = 0.8.dp, color = colors.glassHighlightBorder.copy(alpha = 0.35f))
                        NavigationBar(
                            containerColor = colors.glassSurfaceElevated.copy(alpha = 0.84f),
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            navItems.forEach { (tab, label, icon) ->
                                val selected = activeTab == tab
                                val iconScale by animateFloatAsState(
                                    targetValue = if (selected) 1.12f else 1f,
                                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 480f),
                                    label = "navIconScale"
                                )
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.setActiveTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = label,
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = colors.accentText,
                                        selectedTextColor = colors.accentText,
                                        indicatorColor = colors.accentTintBg,
                                        unselectedIconColor = colors.textMuted,
                                        unselectedTextColor = colors.textMuted
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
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
                if (useRail && loadedData != null) {
                    NavigationRail(
                        containerColor = colors.glassSurfaceElevated.copy(alpha = 0.84f),
                        modifier = Modifier
                            .fillMaxHeight()
                            .border(0.8.dp, colors.divider)
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        navItems.forEach { (tab, label, icon) ->
                            val selected = activeTab == tab
                            val railIconScale by animateFloatAsState(
                                targetValue = if (selected) 1.12f else 1f,
                                animationSpec = spring(dampingRatio = 0.62f, stiffness = 480f),
                                label = "railIconScale"
                            )
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.setActiveTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        modifier = Modifier.graphicsLayer {
                                            scaleX = railIconScale
                                            scaleY = railIconScale
                                        }
                                    )
                                },
                                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = colors.accentText,
                                    selectedTextColor = colors.accentText,
                                    indicatorColor = colors.accentTintBg,
                                    unselectedIconColor = colors.textMuted,
                                    unselectedTextColor = colors.textMuted
                                )
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    AnimatedVisibility(
                        visible = !isOnline,
                        enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        OfflineBanner(t.modals.offlineBanner)
                    }

                    when (val state = uiState) {
                        is UiState.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(color = colors.accent)
                                    Text(t.topBar.syncing, color = colors.textMuted)
                                }
                            }
                        }

                        is UiState.Error -> {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(state.message, color = colors.expense)
                                    FluidButton(onClick = { viewModel.ensureBootstrapped() }) {
                                        Text("Retry Sync")
                                    }
                                    FluidOutlinedButton(onClick = onSignOut) {
                                        Text(t.modals.signOut)
                                    }
                                }
                            }
                        }

                        is UiState.Success -> {
                            val data = state.data
                            val customCats = remember(data.ledger.customCategories) {
                                data.ledger.customCategories.values.sortedBy { it.createdAt }
                            }

                            AnimatedContent(
                                targetState = activeTab,
                                transitionSpec = {
                                    val forward = targetState.ordinal >= initialState.ordinal
                                    val slideEnter = slideInHorizontally(
                                        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
                                        initialOffsetX = { fullWidth -> if (forward) fullWidth / 12 else -fullWidth / 12 }
                                    )
                                    val slideExit = slideOutHorizontally(
                                        animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing),
                                        targetOffsetX = { fullWidth -> if (forward) -fullWidth / 16 else fullWidth / 16 }
                                    )
                                    (fadeIn(tween(220)) + slideEnter)
                                        .togetherWith(fadeOut(tween(150)) + slideExit)
                                },
                                label = "tabTransition",
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            ) { currentTab ->
                                when (currentTab) {
                                    NavTab.HOME -> HomeScreen(
                                        ledger = data.ledger,
                                        transactions = data.transactions,
                                        activeMonth = activeMonth,
                                        currencyId = prefs.currencyId,
                                        languageId = prefs.languageId,
                                        familyAvatar = activeFamilyAvatar,
                                        t = t,
                                        onSelectMonth = viewModel::setActiveMonth,
                                        onAddTransaction = viewModel::openNewTransaction,
                                        onEditTransaction = viewModel::openEditTransaction,
                                        onPreviewImage = { img, title -> previewImagePayload = img to title },
                                        onOpenGoal = { g ->
                                            if (g == null) viewModel.openNewGoal()
                                            else viewModel.openEditGoal(g)
                                        },
                                        onOpenAccountSync = viewModel::openAccountSheet,
                                        onNavigateTab = viewModel::setActiveTab,
                                        onInspectMonthInTransactions = viewModel::navigateToTransactionsForMonth,
                                        onShareSnapshot = { showShareSnapshotSheet = true }
                                    )

                                    NavTab.TRANSACTIONS -> TransactionsScreen(
                                        transactions = data.transactions,
                                        customCategories = customCats,
                                        activeMonth = activeMonth,
                                        filters = filters,
                                        currencyId = prefs.currencyId,
                                        languageId = prefs.languageId,
                                        t = t,
                                        onUpdateFilters = viewModel::updateFilters,
                                        onResetFilters = viewModel::resetFilters,
                                        onExportCsv = { rows ->
                                            pendingCsvRows = rows
                                            exportCsvLauncher.launch("gobook-transactions-${getTodayIso()}.csv")
                                        },
                                        onNewTransaction = { viewModel.openNewTransaction(TransactionType.EXPENSE) },
                                        onEditTransaction = viewModel::openEditTransaction,
                                        onPreviewImage = { img, title -> previewImagePayload = img to title },
                                        onDeleteTransaction = viewModel::deleteTransaction
                                    )

                                    NavTab.BUDGET -> BudgetScreen(
                                        transactions = data.transactions,
                                        budgetsByMonth = data.ledger.budgetsByMonth,
                                        customCategories = customCats,
                                        activeMonth = activeMonth,
                                        currencyId = prefs.currencyId,
                                        languageId = prefs.languageId,
                                        t = t,
                                        onSelectMonth = viewModel::setActiveMonth,
                                        onUpdateBudgetLimit = viewModel::updateBudgetLimit,
                                        onDeleteCategoryFromMonth = viewModel::deleteBudgetCategoryFromMonth,
                                        onRestoreCategory = viewModel::restoreBudgetCategory,
                                        onRestoreAllDeleted = viewModel::restoreAllDeletedBudgetCategories,
                                        onResetDefaultBudgets = viewModel::resetMonthBudgetsToDefault,
                                        onOpenAddCustomCategory = {
                                            viewModel.openCustomize(CustomizeTab.TAGS)
                                        }
                                    )

                                    NavTab.STATISTICS -> StatisticsScreen(
                                        transactions = data.transactions,
                                        customCategories = customCats,
                                        activeMonth = activeMonth,
                                        currencyId = prefs.currencyId,
                                        languageId = prefs.languageId,
                                        t = t,
                                        onSelectMonth = viewModel::setActiveMonth,
                                        onShareSnapshot = { showShareSnapshotSheet = true }
                                    )
                                }
                            }

                            if (showTxSheet) {
                                TransactionModalSheet(
                                    editing = editingTx,
                                    defaultType = defaultTxType,
                                    customCategories = customCats,
                                    currencyId = prefs.currencyId,
                                    languageId = prefs.languageId,
                                    t = t,
                                    onDismiss = viewModel::closeTransactionSheet,
                                    onCompressImage = viewModel::compressTransactionImage,
                                    onSave = viewModel::saveTransaction,
                                    onDelete = viewModel::deleteTransaction
                                )
                            }

                            if (showGoalSheet) {
                                GoalModalSheet(
                                    editing = editingGoal,
                                    currencyId = prefs.currencyId,
                                    t = t,
                                    onDismiss = viewModel::closeGoalSheet,
                                    onSaveGoal = viewModel::saveGoal,
                                    onContribute = viewModel::contributeGoal,
                                    onDeleteGoal = viewModel::deleteGoal
                                )
                            }

                            if (showCustomizeSheet) {
                                CustomizeModalSheet(
                                    initialTab = customizeInitialTab,
                                    preferences = prefs,
                                    customCategories = customCats,
                                    t = t,
                                    onDismiss = viewModel::closeCustomize,
                                    onSetTheme = viewModel::setThemeId,
                                    onSetColorMode = viewModel::setColorMode,
                                    onSetFontSize = viewModel::setFontSize,
                                    onSetFontWeight = viewModel::setFontWeight,
                                    onResetAppearance = viewModel::resetAppearanceDefaults,
                                    onSetCurrency = viewModel::setCurrency,
                                    onSetLanguage = viewModel::setLanguage,
                                    onAddCustomCategory = viewModel::addCustomCategory,
                                    onDeleteCustomCategory = viewModel::deleteCustomCategory
                                )
                            }

                            if (showAccountSheet) {
                                AccountSyncModalSheet(
                                    profile = data.profile,
                                    ledger = data.ledger,
                                    personalAvatar = activePersonalAvatar,
                                    familyAvatar = activeFamilyAvatar,
                                    t = t,
                                    onDismiss = viewModel::closeAccountSheet,
                                    onSignOut = {
                                        viewModel.closeAccountSheet()
                                        onSignOut()
                                    },
                                    onUpdatePersonalPreset = viewModel::updatePersonalAvatarValue,
                                    onUpdatePersonalPhotoUri = viewModel::updatePersonalAvatarFromUri,
                                    onUpdateFamilyPreset = viewModel::updateFamilyAvatarValue,
                                    onUpdateFamilyPhotoUri = viewModel::updateFamilyAvatarFromUri,
                                    onRenameLedger = viewModel::renameLedger,
                                    onRotateInviteCode = viewModel::rotateInviteCode,
                                    onJoinByCode = viewModel::joinByInviteCode,
                                    onSwitchToPersonal = viewModel::switchToPersonalWallet,
                                    onLeaveShared = viewModel::leaveSharedWallet
                                )
                            }

                            if (showPrivacySheet) {
                                PrivacyDataModalSheet(
                                    t = t,
                                    onDismiss = viewModel::closePrivacySheet,
                                    onCreateBackupJson = viewModel::createBackupJsonString,
                                    onImportBackupJson = viewModel::importBackupJson,
                                    onRestoreSample = viewModel::restoreSampleData,
                                    onClearAll = viewModel::clearAllTransactions
                                )
                            }

                            previewImagePayload?.let { (imageData, title) ->
                                ImagePreviewDialog(
                                    imageData = imageData,
                                    title = title,
                                    onDismiss = { previewImagePayload = null }
                                )
                            }

                            if (showShareSnapshotSheet) {
                                ShareSnapshotModalSheet(
                                    ledger = data.ledger,
                                    transactions = data.transactions,
                                    activeMonth = activeMonth,
                                    currencyId = prefs.currencyId,
                                    languageId = prefs.languageId,
                                    t = t,
                                    onDismiss = { showShareSnapshotSheet = false },
                                    onShareError = { msg -> viewModel.showFeedback(msg) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
