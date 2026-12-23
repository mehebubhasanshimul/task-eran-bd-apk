package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ads.AdManager
import com.example.ui.components.CyberBackgroundCanvas
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.appText
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.EarnHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CoolSlateText
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TaskEarningBDTheme
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel
import com.example.util.CancelledSignInException
import com.example.util.GoogleSignInHelper
import kotlinx.coroutines.launch

private enum class AppRoute(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val showInNav: Boolean = true,
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    EARN("earn", "Earn", Icons.Filled.Hub, Icons.Outlined.Hub, "nav_earn"),
    WALLET("wallet", "Wallet", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_wallet"),
    RANK("rank", "Rank", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_rank"),
    PROFILE("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
    TASKS("tasks", "Tasks", Icons.Filled.Assignment, Icons.Outlined.Assignment, "nav_tasks", showInNav = false),
    GAMES("games", "Games", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_games", showInNav = false),
    SETTINGS("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings", showInNav = false),
}

class MainActivity : ComponentActivity() {
    private lateinit var adManager: AdManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        adManager = AdManager(this)
        adManager.initialize()
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val language by viewModel.language.collectAsStateWithLifecycle()
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

            TaskEarningBDTheme(darkTheme = isDarkTheme) {
                CompositionLocalProvider(LocalAppStrings provides appText(language)) {
                val onGoogleSignIn: () -> Unit = remember {
                    {
                        lifecycleScope.launch {
                            GoogleSignInHelper.requestGoogleIdToken(this@MainActivity)
                                .onSuccess { idToken -> viewModel.googleLogin(idToken) }
                                .onFailure { error ->
                                    if (error !is CancelledSignInException) {
                                        viewModel.showAuthError(
                                            error.message ?: "Google সাইন-ইন ব্যর্থ হয়েছে।",
                                        )
                                    }
                                }
                        }
                    }
                }

                val onWatchRewardedAd: () -> Unit = remember {
                    {
                        adManager.showRewarded(
                            activity = this@MainActivity,
                            onRewarded = { viewModel.claimRewardedAd() },
                            onError = { message -> viewModel.onRewardedAdFailed(message) },
                        )
                    }
                }

                CyberBackgroundCanvas {
                    when {
                        uiState.isSessionLoading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = NeonCyan)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "INITIALIZING CYBER NODE...",
                                        color = NeonCyan,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                    )
                                }
                            }
                        }

                        uiState.session == null -> {
                            AuthScreen(
                                uiState = uiState,
                                onLogin = viewModel::login,
                                onRegister = viewModel::register,
                                onGoogleSignIn = onGoogleSignIn,
                                onClearError = viewModel::clearAuthError,
                            )
                        }

                        else -> {
                            AuthenticatedAppShell(
                                uiState = uiState,
                                viewModel = viewModel,
                                onWatchRewardedAd = onWatchRewardedAd,
                            )
                        }
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    uiState: MainUiState,
    viewModel: MainViewModel,
    onWatchRewardedAd: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoute.HOME.route
    val strings = LocalAppStrings.current
    val appColors = LocalAppColors.current

    // Localized bottom-nav labels (Bengali-first).
    fun navLabel(route: AppRoute): String = when (route) {
        AppRoute.HOME -> strings.navHome
        AppRoute.EARN -> if (strings.languageCode == "bn") "আয়" else "Earn"
        AppRoute.RANK -> if (strings.languageCode == "bn") "র‍্যাংক" else "Rank"
        AppRoute.TASKS -> strings.navTasks
        AppRoute.GAMES -> strings.navGames
        AppRoute.WALLET -> strings.navWallet
        AppRoute.PROFILE -> strings.navProfile
        AppRoute.SETTINGS -> strings.settingsTitle
    }

    val navigateTo: (AppRoute) -> Unit = { target ->
        navController.navigate(target.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.navigationBars,
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = appColors.surface.copy(alpha = 0.96f),
                        contentColor = appColors.textPrimary,
                        tonalElevation = 0.dp,
                    ) {
                        AppRoute.entries.filter { it.showInNav }.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(item) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = navLabel(item),
                                    )
                                },
                                label = {
                                    Text(
                                        text = navLabel(item),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianVoid,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = NeonCyan,
                                    unselectedIconColor = CoolSlateText,
                                    unselectedTextColor = CoolSlateText,
                                ),
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding(),
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = appColors.surface.copy(alpha = 0.94f),
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        AppRoute.entries.filter { it.showInNav }.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(item) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = navLabel(item),
                                    )
                                },
                                label = {
                                    Text(
                                        text = navLabel(item),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianVoid,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = NeonCyan,
                                    unselectedIconColor = CoolSlateText,
                                    unselectedTextColor = CoolSlateText,
                                ),
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxSize(),
                    ) {
                        val currentLanguage by viewModel.language.collectAsStateWithLifecycle()
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            listOf("en" to "EN", "bn" to "বাং").forEach { (code, label) ->
                                val active = currentLanguage == code
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(20.dp))
                                        .background(if (active) AmberGlow else appColors.surface)
                                        .clickable { viewModel.setLanguage(code) }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                        .testTag("lang_" + code),
                                ) {
                                    Text(text = label, color = if (active) ObsidianVoid else appColors.textPrimary,
                                        fontWeight = FontWeight.Bold, fontSize = 12.sp,
                                        modifier = Modifier.then(Modifier))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                        }
                        AnimatedVisibility(
                            visible = !uiState.bannerMessage.isNullOrBlank(),
                            enter = slideInVertically() + fadeIn(),
                            exit = slideOutVertically() + fadeOut(),
                        ) {
                            val accent = if (uiState.bannerIsError) CrimsonAlert else CyberEmerald
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.16f))
                                    .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = uiState.bannerMessage.orEmpty(),
                                    color = appColors.textPrimary,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("global_banner_text"),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = viewModel::dismissBanner,
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dismiss notification",
                                        tint = accent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = AppRoute.HOME.route,
                            modifier = Modifier.weight(1f),
                        ) {
                            composable(AppRoute.HOME.route) {
                                HomeScreen(
                                    uiState = uiState,
                                    onRefresh = viewModel::refreshAllData,
                                    onNavigateToTasks = { navigateTo(AppRoute.TASKS) },
                                    onNavigateToWallet = { navigateTo(AppRoute.WALLET) },
                                    onNavigateToSettings = { navigateTo(AppRoute.SETTINGS) },
                                )
                            }
                            composable(AppRoute.EARN.route) {
                                EarnHubScreen(
                                    uiState = uiState,
                                    onNavigateToTasks = { navigateTo(AppRoute.TASKS) },
                                    onNavigateToGames = { navigateTo(AppRoute.GAMES) },
                                    onNavigateToWallet = { navigateTo(AppRoute.WALLET) },
                                    onWatchRewardedAd = onWatchRewardedAd,
                                )
                            }
                            composable(AppRoute.RANK.route) {
                                LeaderboardScreen(uiState = uiState)
                            }
                            composable(AppRoute.TASKS.route) {
                                TasksScreen(
                                    uiState = uiState,
                                    onRefresh = viewModel::refreshAllData,
                                    onStartTask = viewModel::startTask,
                                    onCompleteActiveTask = viewModel::verifyAndCompleteActiveTask,
                                    onCancelActiveTask = viewModel::cancelActiveTaskView,
                                    onWatchRewardedAd = onWatchRewardedAd,
                                )
                            }
                            composable(AppRoute.GAMES.route) {
                                GamesScreen(
                                    uiState = uiState,
                                    onWatchRewardedAd = onWatchRewardedAd,
                                )
                            }
                            composable(AppRoute.WALLET.route) {
                                WalletScreen(
                                    uiState = uiState,
                                    onRefresh = viewModel::refreshAllData,
                                    onSubmitWithdrawal = viewModel::submitWithdrawal,
                                )
                            }
                            composable(AppRoute.PROFILE.route) {
                                ProfileScreen(
                                    uiState = uiState,
                                    onSignOut = viewModel::signOut,
                                    onNavigateToSettings = { navigateTo(AppRoute.SETTINGS) },
                                )
                            }
                            composable(AppRoute.SETTINGS.route) {
                                val language by viewModel.language.collectAsStateWithLifecycle()
                                val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
                                SettingsScreen(
                                    language = language,
                                    isDarkTheme = isDarkTheme,
                                    onLanguageChange = viewModel::setLanguage,
                                    onThemeChange = viewModel::setDarkTheme,
                                    onBack = { navController.popBackStack() },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
