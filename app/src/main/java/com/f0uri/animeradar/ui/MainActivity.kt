package com.f0uri.animeradar.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.f0uri.animeradar.data.api.AniListApiClient
import com.f0uri.animeradar.data.api.JikanApiClient
import com.f0uri.animeradar.data.db.AnimeDatabase
import com.f0uri.animeradar.data.repository.AnimeRepository
import com.f0uri.animeradar.ui.details.AnimeDetailsScreen
import com.f0uri.animeradar.ui.home.HomeScreen
import com.f0uri.animeradar.ui.home.HomeViewModel
import com.f0uri.animeradar.ui.library.LibraryScreen
import com.f0uri.animeradar.ui.library.LibraryViewModel
import com.f0uri.animeradar.ui.notifications.NotificationsScreen
import com.f0uri.animeradar.ui.notifications.NotificationsViewModel
import com.f0uri.animeradar.ui.schedule.ScheduleScreen
import com.f0uri.animeradar.ui.schedule.ScheduleViewModel
import com.f0uri.animeradar.ui.settings.SettingsScreen
import com.f0uri.animeradar.ui.settings.SettingsViewModel
import com.f0uri.animeradar.ui.theme.NaghmaTheme
import com.f0uri.animeradar.ui.theme.NaghmaFloatingTabBar
import com.f0uri.animeradar.ui.theme.TabItem
import com.f0uri.animeradar.ui.theme.naghmaColors
import com.f0uri.animeradar.sync.SyncWorker
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Build
import okhttp3.OkHttpClient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NaghmaTheme(darkTheme = false) {
                AnimeRadarApp()
            }
        }
    }
}

@Composable
fun AnimeRadarApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    
    // Create dependencies
    val database = remember { AnimeDatabase.getDatabase(context) }
    val httpClient = remember { OkHttpClient.Builder().build() }
    val anilistClient = remember { AniListApiClient(httpClient) }
    val jikanClient = remember { JikanApiClient(httpClient) }
    val repository = remember { AnimeRepository(database, anilistClient, jikanClient) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
        SyncWorker.schedulePeriodicSync(context)
    }

    // Track dark mode state (this would be from SettingsViewModel in real app)
    var isDarkTheme by remember { mutableStateOf(false) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val colors = naghmaColors()
    
    val tabs = listOf(
        TabItem("الرئيسية") { tint ->
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.Home,
                contentDescription = "الرئيسية",
                tint = tint,
                modifier = androidx.compose.ui.Modifier.size(24.dp)
            )
        },
        TabItem("أنمياتي") { tint ->
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.List,
                contentDescription = "أنمياتي",
                tint = tint,
                modifier = androidx.compose.ui.Modifier.size(24.dp)
            )
        },
        TabItem("الجدول") { tint ->
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.CalendarToday,
                contentDescription = "الجدول",
                tint = tint,
                modifier = androidx.compose.ui.Modifier.size(24.dp)
            )
        },
        TabItem("الإشعارات") { tint ->
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.Notifications,
                contentDescription = "الإشعارات",
                tint = tint,
                modifier = androidx.compose.ui.Modifier.size(24.dp)
            )
        },
        TabItem("الإعدادات") { tint ->
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.Settings,
                contentDescription = "الإعدادات",
                tint = tint,
                modifier = androidx.compose.ui.Modifier.size(24.dp)
            )
        }
    )

    val selectedIndex = when (currentRoute) {
        "home" -> 0
        "library" -> 1
        "schedule" -> 2
        "notifications" -> 3
        "settings" -> 4
        else -> 0
    }

    // Hide tab bar on details screen
    val showTabBar = currentRoute != "details/{animeId}"

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colors.bg,
        bottomBar = {
            if (showTabBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Transparent)
                        .padding(bottom = 14.dp)
                ) {
                    NaghmaFloatingTabBar(
                        selectedIndex = selectedIndex,
                        onTabSelected = { index ->
                            val route = when (index) {
                                0 -> "home"
                                1 -> "library"
                                2 -> "schedule"
                                3 -> "notifications"
                                4 -> "settings"
                                else -> "home"
                            }
                            navController.navigate(route) {
                                popUpTo("home") { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        tabs = tabs
                    )
                }
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = remember { SnackbarHostState() })
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("home") {
                val viewModel: HomeViewModel = viewModel(factory = viewModelFactory { initializer { HomeViewModel(repository) } })
                HomeScreen(
                    viewModel = viewModel,
                    onAnimeClick = { animeId ->
                        navController.navigate("details/$animeId")
                    },
                    onSeeAllNotifications = {
                        navController.navigate("notifications")
                    },
                    onSeeAllFavorites = {
                        navController.navigate("library")
                    }
                )
            }
            
            composable("library") {
                val viewModel: LibraryViewModel = viewModel(factory = viewModelFactory { initializer { LibraryViewModel(repository) } })
                LibraryScreen(
                    viewModel = viewModel,
                    onAnimeClick = { animeId ->
                        navController.navigate("details/$animeId")
                    }
                )
            }
            
            composable("schedule") {
                val viewModel: ScheduleViewModel = viewModel(factory = viewModelFactory { initializer { ScheduleViewModel(repository) } })
                ScheduleScreen(
                    viewModel = viewModel,
                    onAnimeClick = { animeId ->
                        navController.navigate("details/$animeId")
                    }
                )
            }
            
            composable("details/{animeId}") { backStackEntry ->
                val animeId = backStackEntry.arguments?.getString("animeId")?.toIntOrNull() ?: 0
                AnimeDetailsScreen(
                    animeId = animeId,
                    repository = repository,
                    onBackClick = { navController.popBackStack() }
                )
            }
            
            composable("notifications") {
                val viewModel: NotificationsViewModel = viewModel(factory = viewModelFactory { initializer { NotificationsViewModel(repository) } })
                NotificationsScreen(
                    viewModel = viewModel,
                    onAnimeClick = { animeId ->
                        navController.navigate("details/$animeId")
                    }
                )
            }
            
            composable("settings") {
                val viewModel: SettingsViewModel = viewModel(factory = viewModelFactory { initializer { SettingsViewModel(context) } })
                SettingsScreen(
                    viewModel = viewModel,
                    onThemeChanged = { isDark ->
                        isDarkTheme = isDark
                    }
                )
            }
        }
    }
}
