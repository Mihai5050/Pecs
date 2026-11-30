package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.AppMode
import com.example.data.repository.BursIqRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.screens.ArenaScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileSettingsDialog
import com.example.ui.screens.SimulatorScreen
import com.example.ui.screens.VideosScreen
import com.example.ui.theme.BursIQTheme
import com.example.ui.theme.EditorialPrimaryTint
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        setContent {
            BursIQTheme(darkTheme = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

private sealed interface SessionState {
    data object Loading : SessionState
    data object SignedOut : SessionState
    data class SignedIn(val uid: String) : SessionState
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val repository = remember(context.applicationContext) {
        BursIqRepository(context.applicationContext)
    }
    val sessionFlow = remember(repository) {
        repository.activeUserIdFlow.map { uid ->
            if (uid != null) SessionState.SignedIn(uid) else SessionState.SignedOut
        }
    }
    val sessionState by sessionFlow.collectAsStateWithLifecycle(initialValue = SessionState.Loading)

    when (val state = sessionState) {
        SessionState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        SessionState.SignedOut -> {
            AuthScreen(
                onRegister = { name, email, password ->
                    repository.registerAccount(name, email, password)
                },
                onSignIn = { email, password ->
                    repository.signInAccount(email, password)
                }
            )
        }

        is SessionState.SignedIn -> {
            key(state.uid) {
                BursIqAuthenticatedShell(
                    currentUserId = state.uid,
                    repository = repository
                )
            }
        }
    }
}

@Composable
fun BursIqAuthenticatedShell(
    currentUserId: String,
    repository: BursIqRepository
) {
    val scope = rememberCoroutineScope()

    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                MainViewModel(
                    repository = repository,
                    currentUserId = currentUserId,
                    accountDisplayName = null
                )
            }
        }
    )

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val simulationHistory by viewModel.simulationHistoryState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val liveAssets by viewModel.liveAssets.collectAsStateWithLifecycle()
    val isRefreshingMarket by viewModel.isRefreshingMarket.collectAsStateWithLifecycle()
    val activeSimulation by viewModel.activeSimulation.collectAsStateWithLifecycle()
    val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
    val rewardToast by viewModel.rewardToast.collectAsStateWithLifecycle()
    val dueDiligenceResults by viewModel.dueDiligenceResults.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showProfileDialog by remember { mutableStateOf(false) }

    LaunchedEffect(rewardToast) {
        val msg = rewardToast
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissToast()
        }
    }

    if (selectedMode != AppMode.HOME) {
        BackHandler {
            viewModel.selectMode(AppMode.HOME)
        }
    }

    val navItems = listOf(
        Triple(AppMode.HOME, stringResource(R.string.nav_home), Icons.Rounded.Home to Icons.Outlined.Home),
        Triple(AppMode.VIDEOS, stringResource(R.string.nav_videos), Icons.Rounded.PlayCircle to Icons.Outlined.PlayCircle),
        Triple(AppMode.SIMULATOR, stringResource(R.string.nav_simulator), Icons.AutoMirrored.Rounded.ShowChart to Icons.AutoMirrored.Outlined.ShowChart),
        Triple(AppMode.ARENA, stringResource(R.string.nav_arena), Icons.Rounded.EmojiEvents to Icons.Outlined.EmojiEvents)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            navItems.forEach { (mode, label, icons) ->
                                val selected = selectedMode == mode
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectMode(mode) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = EditorialPrimaryTint,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${mode.name.lowercase()}")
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
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { (mode, label, icons) ->
                            val selected = selectedMode == mode
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectMode(mode) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = EditorialPrimaryTint,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("rail_${mode.name.lowercase()}")
                            )
                        }
                    }
                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (val state = profileState) {
                        UiState.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator()
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Pregătim contul tău Pecunia...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        is UiState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    modifier = Modifier.widthIn(max = 420.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Button(
                                        onClick = {
                                            scope.launch { repository.signOut() }
                                        }
                                    ) {
                                        Text(stringResource(R.string.action_sign_out))
                                    }
                                }
                            }
                        }

                        is UiState.Success -> {
                            val profile = state.data
                            when (selectedMode) {
                                AppMode.HOME -> HomeScreen(
                                    profile = profile,
                                    todayDateKey = viewModel.todayDateKey,
                                    simulationHistory = simulationHistory,
                                    onNavigateMode = { viewModel.selectMode(it) },
                                    onClaimDailyChallenge = { id, xp, coins ->
                                        viewModel.claimDailyChallenge(id, xp, coins)
                                    },
                                    onOpenProfileSettings = { showProfileDialog = true }
                                )

                                AppMode.VIDEOS -> VideosScreen(
                                    profile = profile,
                                    onQuizCompleted = { videoId, xp ->
                                        viewModel.completeVideoQuiz(videoId, xp)
                                    }
                                )

                                AppMode.SIMULATOR -> SimulatorScreen(
                                    simState = activeSimulation,
                                    liveAssets = liveAssets,
                                    isRefreshingMarket = isRefreshingMarket,
                                    dueDiligenceResults = dueDiligenceResults,
                                    onEvaluateDueDiligence = { caseId, userSaysCredible ->
                                        viewModel.evaluateDueDiligenceCase(caseId, userSaysCredible)
                                    },
                                    onSelectScenario = { viewModel.startScenario(it) },
                                    onBuyAsset = { symbol, amount -> viewModel.buyAssetInSimulation(symbol, amount) },
                                    onSellAsset = { symbol, fraction -> viewModel.sellAssetInSimulation(symbol, fraction) },
                                    onAdvanceDay = { viewModel.advanceSimulationDay() },
                                    onDismissFeedbackPopup = { viewModel.dismissFeedbackPopup() },
                                    onRefreshLiveMarket = { viewModel.refreshLiveMarket() },
                                    onGoToArena = { viewModel.selectMode(AppMode.ARENA) }
                                )

                                AppMode.ARENA -> ArenaScreen(
                                    profile = profile,
                                    currentWeekKey = viewModel.currentWeekKey,
                                    leaderboardState = leaderboardState,
                                    onUpdateLeagueCode = { newCode ->
                                        viewModel.updateProfileSettings(
                                            displayName = profile.displayName,
                                            leagueCode = newCode,
                                            avatarIndex = profile.avatarIndex
                                        )
                                    }
                                )
                            }

                            if (showProfileDialog) {
                                ProfileSettingsDialog(
                                    profile = profile,
                                    onDismiss = { showProfileDialog = false },
                                    onSave = { name, league, avatar ->
                                        viewModel.updateProfileSettings(name, league, avatar)
                                    },
                                    onSignOut = {
                                        showProfileDialog = false
                                        scope.launch { repository.signOut() }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
