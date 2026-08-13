package com.helus.weeklytracker.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.helus.weeklytracker.ui.screens.ReplanningScreen
import com.helus.weeklytracker.ui.screens.SettingsScreen
import com.helus.weeklytracker.ui.screens.TodayScreen
import com.helus.weeklytracker.ui.screens.WeekScreen
import java.time.LocalDate

private enum class MainDestination(val route: String, val label: String, val icon: ImageVector) {
    Today("today", "Hoy", Icons.Rounded.Today),
    Week("week", "Semana", Icons.Rounded.CalendarMonth),
    Balance("balance", "Balance", Icons.Rounded.DonutLarge),
    Settings("settings", "Ajustes", Icons.Rounded.Settings),
}

private const val EDITOR_ROUTE = "editor/{blockId}"
private const val CREATE_ROUTE = "editor/new/{epochDay}"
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
    val editorTitle = when (route) {
        CREATE_ROUTE -> "Nueva actividad"
        EDITOR_ROUTE -> "Editar actividad"
        REPLANNING_ROUTE -> "Replanear el día"
        else -> null
    }
    val categories by viewModel.categories.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (editorTitle != null) {
                TopAppBar(
                    title = { Text(editorTitle) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                        }
                    },
                )
            }
        },
        bottomBar = {
            if (mainDestination != null) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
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
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(navController = navController, startDestination = MainDestination.Today.route) {
            composable(MainDestination.Today.route) {
                val blocks by viewModel.todayBlocks.collectAsStateWithLifecycle()
                val conflicts by viewModel.todayConflicts.collectAsStateWithLifecycle()
                TodayScreen(
                    contentPadding = padding,
                    blocks = blocks,
                    conflicts = conflicts,
                    onEdit = { navController.navigate("editor/$it") },
                    onStatus = viewModel::setStatus,
                    onStartNow = viewModel::startNow,
                    onEndNow = viewModel::endNow,
                    onAdd = { navController.navigate("editor/new/${LocalDate.now().toEpochDay()}") },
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
                    onAdd = { navController.navigate("editor/new/${it.toEpochDay()}") },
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
                    createEpochDay = null,
                    block = selected,
                    categories = categories,
                    onLoad = viewModel::loadBlock,
                    onLoadNew = viewModel::loadNewBlock,
                    onClear = viewModel::clearSelectedBlock,
                    onSave = { block, entire -> viewModel.saveBlock(block, entire) { navController.popBackStack() } },
                    onDelete = { viewModel.cancelBlock(it) { navController.popBackStack() } },
                )
            }
            composable(CREATE_ROUTE) { backStackEntry ->
                val epochDay = backStackEntry.arguments?.getString("epochDay")?.toLongOrNull()
                val selected by viewModel.selectedBlock.collectAsStateWithLifecycle()
                BlockEditorScreen(
                    contentPadding = padding,
                    blockId = null,
                    createEpochDay = epochDay,
                    block = selected,
                    categories = categories,
                    onLoad = viewModel::loadBlock,
                    onLoadNew = viewModel::loadNewBlock,
                    onClear = viewModel::clearSelectedBlock,
                    onSave = { block, entire -> viewModel.saveBlock(block, entire) { navController.popBackStack() } },
                    onDelete = { viewModel.cancelBlock(it) { navController.popBackStack() } },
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
