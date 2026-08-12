package com.helus.weeklytracker.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.helus.weeklytracker.ui.screens.BalanceScreen
import com.helus.weeklytracker.ui.screens.BlockEditorScreen
import com.helus.weeklytracker.ui.screens.SettingsScreen
import com.helus.weeklytracker.ui.screens.TodayScreen
import com.helus.weeklytracker.ui.screens.WeekScreen
import com.helus.weeklytracker.ui.screens.ReplanningScreen

private enum class MainDestination(val route: String, val label: String, val shortLabel: String) {
    Today("today", "Today", "T"),
    Week("week", "Week", "W"),
    Balance("balance", "Balance", "B"),
    Settings("settings", "Settings", "S"),
}

private const val EDITOR_ROUTE = "editor/{blockId}"
private const val REPLANNING_ROUTE = "replanning"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyTrackerApp(viewModel: ScheduleViewModel) {
    val context = LocalContext.current
    var notificationPermissionGranted by remember {
        mutableStateOf(Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationPermissionGranted = granted
    }
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val mainDestination = MainDestination.entries.firstOrNull { destination ->
        entry?.destination?.hierarchy?.any { it.route == destination.route } == true
    }
    val title = when {
        route == EDITOR_ROUTE -> "Edit activity"
        route == REPLANNING_ROUTE -> "My day changed"
        mainDestination != null -> mainDestination.label
        else -> "Weekly Tracker"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (route == EDITOR_ROUTE || route == REPLANNING_ROUTE) {
                        TextButton(onClick = { navController.popBackStack() }) { Text("Back") }
                    }
                },
            )
        },
        bottomBar = {
            if (mainDestination != null) {
                NavigationBar {
                    MainDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = mainDestination == destination,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Text(destination.shortLabel) },
                            label = { Text(destination.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = MainDestination.Today.route,
            modifier = Modifier,
        ) {
            composable(MainDestination.Today.route) {
                val blocks by viewModel.todayBlocks.collectAsStateWithLifecycle()
                val conflicts by viewModel.todayConflicts.collectAsStateWithLifecycle()
                TodayScreen(
                    contentPadding = padding,
                    blocks = blocks,
                    conflicts = conflicts,
                    onEdit = { navController.navigate("editor/$it") },
                    onStatus = viewModel::setStatus,
                    onReplan = { navController.navigate(REPLANNING_ROUTE) },
                )
            }
            composable(MainDestination.Week.route) {
                val start by viewModel.weekStart.collectAsStateWithLifecycle()
                val blocks by viewModel.weekBlocks.collectAsStateWithLifecycle()
                val conflicts by viewModel.weekConflicts.collectAsStateWithLifecycle()
                WeekScreen(
                    contentPadding = padding,
                    weekStart = start,
                    blocks = blocks,
                    conflicts = conflicts,
                    onPrevious = viewModel::previousWeek,
                    onNext = viewModel::nextWeek,
                    onCurrent = viewModel::currentWeek,
                    onEdit = { navController.navigate("editor/$it") },
                )
            }
            composable(MainDestination.Balance.route) {
                val blocks by viewModel.weekBlocks.collectAsStateWithLifecycle()
                val start by viewModel.weekStart.collectAsStateWithLifecycle()
                BalanceScreen(contentPadding = padding, blocks = blocks, weekStart = start)
            }
            composable(MainDestination.Settings.route) {
                SettingsScreen(
                    contentPadding = padding,
                    notificationsGranted = notificationPermissionGranted,
                    onRequestNotifications = {
                        if (Build.VERSION.SDK_INT >= 33) notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    },
                )
            }
            composable(EDITOR_ROUTE) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("blockId")?.toLongOrNull()
                val selected by viewModel.selectedBlock.collectAsStateWithLifecycle()
                BlockEditorScreen(
                    contentPadding = padding,
                    blockId = id,
                    block = selected,
                    onLoad = viewModel::loadBlock,
                    onClear = viewModel::clearSelectedBlock,
                    onSave = { block, entire ->
                        viewModel.saveBlock(block, entire) { navController.popBackStack() }
                    },
                )
            }
            composable(REPLANNING_ROUTE) {
                val proposal by viewModel.replanningProposal.collectAsStateWithLifecycle()
                ReplanningScreen(
                    contentPadding = padding,
                    proposal = proposal,
                    onGenerate = viewModel::proposeWorkFinishesLate,
                    onReject = {
                        viewModel.dismissReplanning()
                        navController.popBackStack()
                    },
                    onAccept = { viewModel.acceptReplanning { navController.popBackStack() } },
                )
            }
        }
    }
}
