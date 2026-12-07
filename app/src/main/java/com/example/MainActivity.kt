package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ai.PlaceholderAiFactCheckRepository
import com.example.data.local.FactCheckDatabase
import com.example.data.local.HistoryRepository
import com.example.ui.FactCheckViewModel
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.screens.VerifyScreen
import com.example.ui.theme.FactCheckTheme

private const val ROUTE_VERIFY = "verify"
private const val ROUTE_HISTORY = "history"
private const val ROUTE_GUIDE = "guide"
private const val ROUTE_REPORT = "report/{reportId}"

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = ROUTE_VERIFY,
        labelRes = R.string.nav_verify,
        selectedIcon = Icons.Filled.VerifiedUser,
        unselectedIcon = Icons.Outlined.VerifiedUser,
        testTag = "nav_verify"
    ),
    TopLevelDestination(
        route = ROUTE_HISTORY,
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_history"
    ),
    TopLevelDestination(
        route = ROUTE_GUIDE,
        labelRes = R.string.nav_guide,
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_guide"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FactCheckTheme {
                FactCheckApp()
            }
        }
    }
}

@Composable
fun FactCheckApp() {
    val context = LocalContext.current
    val factory = remember(context) {
        val db = FactCheckDatabase.getInstance(context)
        val historyRepo = HistoryRepository(db.verificationDao())
        val aiRepo = PlaceholderAiFactCheckRepository()
        FactCheckViewModel.Factory(aiRepo, historyRepo)
    }
    val viewModel: FactCheckViewModel = viewModel(factory = factory)

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopLevel = currentDestination?.route in setOf(ROUTE_VERIFY, ROUTE_HISTORY, ROUTE_GUIDE)

    val inputState by viewModel.inputState.collectAsStateWithLifecycle()
    val analysisState by viewModel.analysisState.collectAsStateWithLifecycle()
    val filteredReports by viewModel.filteredReports.collectAsStateWithLifecycle()
    val analytics by viewModel.analytics.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val followUpByReport by viewModel.followUpByReport.collectAsStateWithLifecycle()
    val isFollowUpLoading by viewModel.isFollowUpLoading.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.openReportEvent.collect { reportId ->
            navController.navigate("report/$reportId")
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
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
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail && isTopLevel) {
                    NavigationBar {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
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
                if (useNavigationRail && isTopLevel) {
                    NavigationRail {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_VERIFY,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_VERIFY) {
                        VerifyScreen(
                            inputState = inputState,
                            analysisState = analysisState,
                            isPlaceholderMode = viewModel.isPlaceholderMode,
                            onHeadlineChange = viewModel::updateHeadline,
                            onContentChange = viewModel::updateContent,
                            onSourceChange = viewModel::updateSource,
                            onImageSelected = viewModel::updateImageUri,
                            onApplySample = viewModel::applySamplePreset,
                            onClear = viewModel::clearInputs,
                            onAnalyze = viewModel::analyzeCurrentInput
                        )
                    }

                    composable(ROUTE_HISTORY) {
                        HistoryScreen(
                            reports = filteredReports,
                            analytics = analytics,
                            searchQuery = searchQuery,
                            selectedFilter = selectedFilter,
                            onSearchChange = viewModel::updateSearchQuery,
                            onFilterToggle = viewModel::toggleFilter,
                            onOpenReport = { reportId ->
                                navController.navigate("report/$reportId")
                            },
                            onDeleteReport = viewModel::deleteReport,
                            onClearAll = viewModel::clearHistory,
                            onNavigateToVerify = { navigateTopLevel(ROUTE_VERIFY) }
                        )
                    }

                    composable(ROUTE_GUIDE) {
                        GuideScreen(isPlaceholderMode = viewModel.isPlaceholderMode)
                    }

                    composable(
                        route = ROUTE_REPORT,
                        arguments = listOf(navArgument("reportId") { type = NavType.LongType })
                    ) { entry ->
                        val reportId = entry.arguments?.getLong("reportId") ?: 0L
                        val report by remember(reportId) {
                            viewModel.observeReport(reportId)
                        }.collectAsStateWithLifecycle(initialValue = null)

                        ReportScreen(
                            report = report,
                            followUpMessages = followUpByReport[reportId].orEmpty(),
                            isFollowUpLoading = isFollowUpLoading,
                            onBack = { navController.popBackStack() },
                            onAskFollowUp = viewModel::askFollowUp
                        )
                    }
                }
            }
        }
    }
}
