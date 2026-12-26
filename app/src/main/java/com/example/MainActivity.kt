package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.signOut
import com.example.data.UiState
import com.example.data.VoltHubRepository
import com.example.ui.components.BottomNavTab
import com.example.ui.components.VoltHubBottomBar
import com.example.ui.components.VoltHubTopBar
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.GameDetailScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.theme.VoltBackground
import com.example.ui.theme.VoltEmerald
import com.example.ui.theme.VoltHubTheme
import com.example.ui.theme.VoltNavy
import com.example.viewmodel.VoltHubViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private const val ROUTE_HOME = "home"
private const val ROUTE_GAMES = "games"
private const val ROUTE_FAVORITES = "favorites"
private const val ROUTE_ACCOUNT = "account"
private const val ROUTE_NOTIFICATIONS = "notifications"
private const val ROUTE_ADMIN = "admin"
private const val ROUTE_GAME_DETAIL = "game_detail/{gameId}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VoltHubTheme {
                VoltHubRoot()
            }
        }
    }
}

@Composable
private fun VoltHubRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            VoltHubAppShell(
                uid = user.uid,
                userEmail = user.email,
                userDisplayName = user.displayName,
            )
        }
    }
}

@Composable
private fun VoltHubAppShell(
    uid: String,
    userEmail: String?,
    userDisplayName: String?,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: VoltHubViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer { VoltHubViewModel(VoltHubRepository(context)) }
        },
    )

    val gamesState by vm.gamesState.collectAsStateWithLifecycle()
    val categoriesState by vm.categoriesState.collectAsStateWithLifecycle()
    val bannersState by vm.bannersState.collectAsStateWithLifecycle()
    val announcementsState by vm.announcementsState.collectAsStateWithLifecycle()
    val favoritesState by vm.favoritesState.collectAsStateWithLifecycle()
    val readNotifsState by vm.readNotificationsState.collectAsStateWithLifecycle()
    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val selectedCategoryId by vm.selectedCategoryId.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedStatus by vm.selectedStatusFilter.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()

    val (games, isStarterPreview) = remember(gamesState) { vm.effectiveGames(gamesState) }
    val categories = remember(categoriesState) { vm.effectiveCategories(categoriesState) }
    val banners = remember(bannersState) { vm.effectiveBanners(bannersState) }
    val announcements = remember(announcementsState) { vm.effectiveAnnouncements(announcementsState) }
    val favorites = (favoritesState as? UiState.Success)?.data ?: emptyList()
    val favoriteIds = remember(favorites) { favorites.map { it.gameId }.toSet() }
    val readIds = (readNotifsState as? UiState.Success)?.data ?: emptySet()
    val unreadCount = remember(announcements, readIds) {
        announcements.count { !readIds.contains(it.id) }
    }
    val profile = (profileState as? UiState.Success)?.data

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    LaunchedEffect(vm) {
        vm.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val isMainTab = currentRoute in listOf(ROUTE_HOME, ROUTE_GAMES, ROUTE_FAVORITES, ROUTE_ACCOUNT)

    fun navigateToTab(tab: BottomNavTab) {
        navController.navigate(tab.route) {
            popUpTo(ROUTE_HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isMainTab,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color.White,
            ) {
                Column(
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(18.dp),
                ) {
                    Text(
                        text = "VOLTHUB",
                        style = MaterialTheme.typography.headlineLarge,
                        color = VoltEmerald,
                    )
                    Text(
                        text = "Official Gaming Directory",
                        style = MaterialTheme.typography.bodySmall,
                        color = VoltNavy,
                    )
                }
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                NavigationDrawerItem(
                    label = { Text("Home Feed") },
                    selected = currentRoute == ROUTE_HOME,
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateToTab(BottomNavTab.HOME)
                    },
                )
                NavigationDrawerItem(
                    label = { Text("Browse Games") },
                    selected = currentRoute == ROUTE_GAMES,
                    icon = { Icon(Icons.Filled.SportsEsports, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateToTab(BottomNavTab.GAMES)
                    },
                )
                NavigationDrawerItem(
                    label = { Text("Saved Favorites (${favorites.size})") },
                    selected = currentRoute == ROUTE_FAVORITES,
                    icon = { Icon(Icons.Filled.Favorite, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateToTab(BottomNavTab.FAVORITES)
                    },
                )
                NavigationDrawerItem(
                    label = { Text("Notifications ($unreadCount unread)") },
                    selected = currentRoute == ROUTE_NOTIFICATIONS,
                    icon = { Icon(Icons.Filled.Notifications, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(ROUTE_NOTIFICATIONS) { launchSingleTop = true }
                    },
                )
                if (isAdmin) {
                    NavigationDrawerItem(
                        label = { Text("Admin Dashboard") },
                        selected = currentRoute == ROUTE_ADMIN,
                        icon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = null) },
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(ROUTE_ADMIN) { launchSingleTop = true }
                        },
                    )
                }
            }
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoltBackground),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (isMainTab) {
                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                        VoltHubTopBar(
                            appName = "VOLTHUB GAMING",
                            unreadCount = unreadCount,
                            onHomeClick = { navigateToTab(BottomNavTab.HOME) },
                            onNotificationsClick = {
                                navController.navigate(ROUTE_NOTIFICATIONS) { launchSingleTop = true }
                            },
                            onMenuClick = {
                                scope.launch { drawerState.open() }
                            },
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                banners = banners,
                                categories = categories,
                                games = games,
                                favoriteIds = favoriteIds,
                                selectedCategoryId = selectedCategoryId,
                                searchQuery = searchQuery,
                                isShowingStarterPreview = isStarterPreview,
                                onSelectCategory = vm::selectCategory,
                                onSearchQueryChange = vm::updateSearchQuery,
                                onGameClick = { id -> navController.navigate("game_detail/$id") },
                                onBannerClick = { banner ->
                                    val targetId = banner.targetGameId
                                    val targetUrl = banner.targetUrl
                                    if (!targetId.isNullOrBlank() && games.any { it.id == targetId }) {
                                        navController.navigate("game_detail/$targetId")
                                    } else if (!targetUrl.isNullOrBlank() && targetUrl.startsWith("https://")) {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)))
                                        } catch (_: Exception) {
                                            scope.launch { snackbarHostState.showSnackbar("Unable to open banner link") }
                                        }
                                    }
                                },
                                onToggleFavorite = vm::toggleFavorite,
                            )
                        }

                        composable(ROUTE_GAMES) {
                            GamesScreen(
                                games = games,
                                categories = categories,
                                favoriteIds = favoriteIds,
                                selectedCategoryId = selectedCategoryId,
                                selectedStatusFilter = selectedStatus,
                                searchQuery = searchQuery,
                                onSelectCategory = vm::selectCategory,
                                onSelectStatus = vm::selectStatusFilter,
                                onSearchQueryChange = vm::updateSearchQuery,
                                onGameClick = { id -> navController.navigate("game_detail/$id") },
                                onToggleFavorite = vm::toggleFavorite,
                            )
                        }

                        composable(ROUTE_FAVORITES) {
                            FavoritesScreen(
                                games = games,
                                favorites = favorites,
                                onGameClick = { id -> navController.navigate("game_detail/$id") },
                                onToggleFavorite = vm::toggleFavorite,
                                onExploreGames = { navigateToTab(BottomNavTab.GAMES) },
                            )
                        }

                        composable(ROUTE_ACCOUNT) {
                            AccountScreen(
                                profile = profile,
                                fallbackEmail = userEmail,
                                fallbackName = userDisplayName,
                                favoritesCount = favorites.size,
                                unreadCount = unreadCount,
                                isAdmin = isAdmin,
                                onUpdateProfile = vm::updateProfile,
                                onOpenAdmin = {
                                    navController.navigate(ROUTE_ADMIN) { launchSingleTop = true }
                                },
                                onOpenNotifications = {
                                    navController.navigate(ROUTE_NOTIFICATIONS) { launchSingleTop = true }
                                },
                                onSignOut = {
                                    signOut(credentialManager, scope)
                                },
                            )
                        }

                        composable(ROUTE_NOTIFICATIONS) {
                            NotificationsScreen(
                                announcements = announcements,
                                readIds = readIds,
                                onBack = { navController.popBackStack() },
                                onMarkRead = vm::markNotificationRead,
                                onMarkAllRead = { vm.markAllNotificationsRead(announcements) },
                            )
                        }

                        composable(ROUTE_ADMIN) {
                            val liveGames = (gamesState as? UiState.Success)?.data ?: emptyList()
                            val liveCats = (categoriesState as? UiState.Success)?.data ?: emptyList()
                            val liveBanners = (bannersState as? UiState.Success)?.data ?: emptyList()
                            val liveAnns = (announcementsState as? UiState.Success)?.data ?: emptyList()

                            AdminDashboardScreen(
                                games = liveGames,
                                categories = liveCats,
                                banners = liveBanners,
                                announcements = liveAnns,
                                isBusy = isBusy,
                                isAdmin = isAdmin,
                                onBack = { navController.popBackStack() },
                                onSeedStarter = vm::seedStarterCatalog,
                                onSaveGame = vm::saveGame,
                                onDeleteGame = vm::deleteGame,
                                onSaveCategory = vm::saveCategory,
                                onDeleteCategory = vm::deleteCategory,
                                onSaveBanner = vm::saveBanner,
                                onDeleteBanner = vm::deleteBanner,
                                onSaveAnnouncement = vm::saveAnnouncement,
                                onDeleteAnnouncement = vm::deleteAnnouncement,
                            )
                        }

                        composable(
                            route = ROUTE_GAME_DETAIL,
                            arguments = listOf(navArgument("gameId") { type = NavType.StringType }),
                        ) { entry ->
                            val gameId = entry.arguments?.getString("gameId").orEmpty()
                            val game = games.firstOrNull { it.id == gameId } ?: games.firstOrNull()
                            if (game != null) {
                                GameDetailScreen(
                                    game = game,
                                    isFavorite = favoriteIds.contains(game.id),
                                    onBack = { navController.popBackStack() },
                                    onToggleFavorite = { vm.toggleFavorite(game, favoriteIds.contains(game.id)) },
                                    onOpenError = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    },
                                )
                            } else {
                                navController.popBackStack()
                            }
                        }
                    }
                }
            }

            if (isMainTab) {
                VoltHubBottomBar(
                    currentRoute = currentRoute,
                    onTabSelected = ::navigateToTab,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = if (isMainTab) 86.dp else 72.dp, start = 16.dp, end = 16.dp),
            )
        }
    }
}
