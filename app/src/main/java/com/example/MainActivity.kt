package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.models.DhikrCategory
import com.example.navigation.AboutRoute
import com.example.navigation.AdhkarCategoryRoute
import com.example.navigation.AdhkarRoute
import com.example.navigation.DashboardRoute
import com.example.navigation.RemindersRoute
import com.example.navigation.SettingsRoute
import com.example.navigation.SmartListsRoute
import com.example.navigation.SplashRoute
import com.example.navigation.StatsRoute
import com.example.navigation.TasbihRoute
import com.example.notifications.NotificationHelper
import com.example.ui.components.TasbihBottomNavBar
import com.example.ui.components.bottomNavItems
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AdhkarDetailScreen
import com.example.ui.screens.AdhkarHomeScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SmartListsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.theme.TasbihAdhkarTheme
import com.example.viewmodel.AdhkarViewModel
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.StatsViewModel
import com.example.viewmodel.TasbihViewModel

class MainActivity : ComponentActivity() {

    private var pendingReminderId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingReminderId = intent?.getStringExtra(NotificationHelper.EXTRA_REMINDER_ID)

        val container = (application as TasbihApplication).container

        setContent {
            val mainViewModel: MainViewModel = viewModel(factory = MainViewModel.Factory(container))
            val userSettings by mainViewModel.userSettings.collectAsStateWithLifecycle()

            TasbihAdhkarTheme(
                themeMode = userSettings.themeMode,
                colorPalette = userSettings.colorPalette,
                fontScaleOption = userSettings.fontScale
            ) {
                TasbihAppRoot(
                    container = container,
                    mainViewModel = mainViewModel,
                    pendingReminderId = pendingReminderId,
                    onConsumeReminderDeepLink = { pendingReminderId = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        pendingReminderId = intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_ID)
    }
}

@Composable
fun TasbihAppRoot(
    container: AppContainer,
    mainViewModel: MainViewModel,
    pendingReminderId: String?,
    onConsumeReminderDeepLink: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val tasbihViewModel: TasbihViewModel = viewModel(factory = TasbihViewModel.Factory(container))
    val adhkarViewModel: AdhkarViewModel = viewModel(factory = AdhkarViewModel.Factory(container))
    val statsViewModel: StatsViewModel = viewModel(factory = StatsViewModel.Factory(container))
    val settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(container))

    val isTopLevelRoute = currentRoute == DashboardRoute::class.qualifiedName ||
        currentRoute == TasbihRoute::class.qualifiedName ||
        currentRoute == AdhkarRoute::class.qualifiedName ||
        currentRoute == StatsRoute::class.qualifiedName ||
        currentRoute == SettingsRoute::class.qualifiedName

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(DashboardRoute) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(pendingReminderId, currentRoute) {
        if (pendingReminderId != null && currentRoute != null && currentRoute != SplashRoute::class.qualifiedName) {
            when (pendingReminderId) {
                "morning" -> navController.navigate(AdhkarCategoryRoute(DhikrCategory.MORNING.id))
                "evening" -> navController.navigate(AdhkarCategoryRoute(DhikrCategory.EVENING.id))
                "istighfar" -> navigateTopLevel(TasbihRoute)
            }
            onConsumeReminderDeepLink()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 720.dp && isTopLevelRoute

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    bottomNavItems.forEach { item ->
                        val isSelected = currentRoute == item.route::class.qualifiedName
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = { navigateTopLevel(item.route) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = if (isTopLevelRoute) WindowInsets.safeDrawing else WindowInsets(0.dp),
                bottomBar = {
                    if (isTopLevelRoute && !useNavRail) {
                        TasbihBottomNavBar(
                            currentRouteName = currentRoute,
                            onNavigate = ::navigateTopLevel
                        )
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = SplashRoute,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    enterTransition = { fadeIn(animationSpec = tween(220)) },
                    exitTransition = { fadeOut(animationSpec = tween(180)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(220)) },
                    popExitTransition = { fadeOut(animationSpec = tween(180)) }
                ) {
                    composable<SplashRoute> {
                        SplashScreen(
                            onFinished = {
                                navController.navigate(DashboardRoute) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable<DashboardRoute> {
                        val dashboardState by mainViewModel.dashboardState.collectAsStateWithLifecycle()
                        DashboardScreen(
                            state = dashboardState,
                            onOpenTasbih = { navigateTopLevel(TasbihRoute) },
                            onOpenMorningAdhkar = {
                                navController.navigate(AdhkarCategoryRoute(DhikrCategory.MORNING.id))
                            },
                            onOpenEveningAdhkar = {
                                navController.navigate(AdhkarCategoryRoute(DhikrCategory.EVENING.id))
                            },
                            onOpenSmartLists = {
                                navController.navigate(SmartListsRoute)
                            },
                            onResumeDhikr = { dhikr ->
                                tasbihViewModel.selectDhikr(dhikr, resetCount = false)
                                navigateTopLevel(TasbihRoute)
                            }
                        )
                    }

                    composable<TasbihRoute> {
                        val tasbihState by tasbihViewModel.uiState.collectAsStateWithLifecycle()
                        val smartLists by tasbihViewModel.allSmartLists.collectAsStateWithLifecycle()
                        TasbihScreen(
                            state = tasbihState,
                            smartLists = smartLists,
                            events = tasbihViewModel.events,
                            onTap = tasbihViewModel::increment,
                            onUndo = tasbihViewModel::undo,
                            onReset = tasbihViewModel::resetCounter,
                            onSelectDhikr = { dhikr -> tasbihViewModel.selectDhikr(dhikr, resetCount = true) },
                            onSelectTarget = tasbihViewModel::selectTarget,
                            onToggleVibration = tasbihViewModel::toggleVibration,
                            onToggleSound = tasbihViewModel::toggleSound,
                            onStartSmartList = tasbihViewModel::startSmartList,
                            onExitSmartList = tasbihViewModel::exitSmartListMode,
                            onRestartSmartList = tasbihViewModel::restartSmartListCycle,
                            onNavigateToSmartLists = { navController.navigate(SmartListsRoute) }
                        )
                    }

                    composable<AdhkarRoute> {
                        val adhkarState by adhkarViewModel.uiState.collectAsStateWithLifecycle()
                        AdhkarHomeScreen(
                            state = adhkarState,
                            onSearchQueryChange = adhkarViewModel::setSearchQuery,
                            onCategoryFilterChange = adhkarViewModel::setSearchCategoryFilter,
                            onTabChange = adhkarViewModel::setSelectedTab,
                            onOpenCategory = { catId ->
                                navController.navigate(AdhkarCategoryRoute(catId))
                            },
                            onOpenSmartLists = { navController.navigate(SmartListsRoute) },
                            onToggleFavorite = adhkarViewModel::toggleFavorite,
                            onStartInTasbih = { dhikr ->
                                adhkarViewModel.startInTasbih(dhikr)
                                navigateTopLevel(TasbihRoute)
                            }
                        )
                    }

                    composable<AdhkarCategoryRoute> { backStackEntry ->
                        val args = backStackEntry.toRoute<AdhkarCategoryRoute>()
                        val category = DhikrCategory.fromId(args.categoryId)
                        val items by adhkarViewModel.observeCategory(category.id)
                            .collectAsStateWithLifecycle(initialValue = emptyList())
                        AdhkarDetailScreen(
                            category = category,
                            items = items,
                            onBack = { navController.popBackStack() },
                            onToggleFavorite = adhkarViewModel::toggleFavorite,
                            onCountTap = adhkarViewModel::countDhikrInLibrary,
                            onResetItemToday = adhkarViewModel::resetDhikrTodayProgress,
                            onStartInTasbih = { dhikr ->
                                adhkarViewModel.startInTasbih(dhikr)
                                navigateTopLevel(TasbihRoute)
                            }
                        )
                    }

                    composable<SmartListsRoute> {
                        val adhkarState by adhkarViewModel.uiState.collectAsStateWithLifecycle()
                        SmartListsScreen(
                            smartLists = adhkarState.smartLists,
                            allAdhkar = adhkarState.allAdhkar,
                            onBack = { navController.popBackStack() },
                            onStartSmartList = { listId ->
                                tasbihViewModel.startSmartList(listId)
                                navigateTopLevel(TasbihRoute)
                            },
                            onResetSmartList = adhkarViewModel::resetSmartList,
                            onDeleteSmartList = adhkarViewModel::deleteSmartList,
                            onCreateSmartList = { name, desc, items ->
                                adhkarViewModel.createSmartList(name, desc, items)
                            }
                        )
                    }

                    composable<StatsRoute> {
                        val statsState by statsViewModel.uiState.collectAsStateWithLifecycle()
                        StatsScreen(state = statsState)
                    }

                    composable<SettingsRoute> {
                        val settings by settingsViewModel.userSettings.collectAsStateWithLifecycle()
                        SettingsScreen(
                            settings = settings,
                            toastMessages = settingsViewModel.toastMessage,
                            onThemeModeChange = settingsViewModel::setThemeMode,
                            onColorPaletteChange = settingsViewModel::setColorPalette,
                            onFontScaleChange = settingsViewModel::setFontScale,
                            onVibrationChange = settingsViewModel::setVibrationEnabled,
                            onVibrationIntensityChange = settingsViewModel::setVibrationIntensity,
                            onSoundChange = settingsViewModel::setSoundEnabled,
                            onSoundOptionChange = settingsViewModel::setSoundOption,
                            onDailyGoalChange = settingsViewModel::setDailyGoal,
                            onUserNameChange = settingsViewModel::setUserName,
                            onExportBackup = settingsViewModel::exportBackup,
                            onImportBackup = settingsViewModel::importBackup,
                            onResetAllData = settingsViewModel::resetAllData,
                            onOpenReminders = { navController.navigate(RemindersRoute) },
                            onOpenAbout = { navController.navigate(AboutRoute) }
                        )
                    }

                    composable<RemindersRoute> {
                        val reminders by settingsViewModel.reminders.collectAsStateWithLifecycle()
                        RemindersScreen(
                            reminders = reminders,
                            onUpdateReminder = settingsViewModel::updateReminder,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable<AboutRoute> {
                        AboutScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
