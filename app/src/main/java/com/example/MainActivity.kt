package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.sql.SqlCourseViewModel
import com.example.ui.screens.ChallengeDetailScreen
import com.example.ui.screens.ChallengesScreen
import com.example.ui.screens.CourseHomeScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.SqlPlaygroundScreen
import com.example.ui.screens.SqlReferenceScreen
import com.example.ui.theme.SqlMaestroTheme

const val ROUTE_COURSE = "course"
const val ROUTE_PLAYGROUND = "playground"
const val ROUTE_CHALLENGES = "challenges"
const val ROUTE_REFERENCE = "reference"
const val ROUTE_LESSON_DETAIL = "lesson/{lessonId}"
const val ROUTE_CHALLENGE_DETAIL = "challenge/{challengeId}"

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TOP_LEVEL_DESTINATIONS = listOf(
    TopLevelDestination(
        route = ROUTE_COURSE,
        labelRes = R.string.nav_course,
        selectedIcon = Icons.Rounded.School,
        unselectedIcon = Icons.Outlined.School,
        testTag = "nav_tab_course"
    ),
    TopLevelDestination(
        route = ROUTE_PLAYGROUND,
        labelRes = R.string.nav_playground,
        selectedIcon = Icons.Rounded.Terminal,
        unselectedIcon = Icons.Outlined.Terminal,
        testTag = "nav_tab_playground"
    ),
    TopLevelDestination(
        route = ROUTE_CHALLENGES,
        labelRes = R.string.nav_challenges,
        selectedIcon = Icons.Rounded.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents,
        testTag = "nav_tab_challenges"
    ),
    TopLevelDestination(
        route = ROUTE_REFERENCE,
        labelRes = R.string.nav_reference,
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_tab_reference"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SqlMaestroTheme {
                SqlMaestroApp()
            }
        }
    }
}

@Composable
fun SqlMaestroApp(
    viewModel: SqlCourseViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevel = TOP_LEVEL_DESTINATIONS.any { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.route } == true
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

    fun openQueryInPlayground(query: String) {
        viewModel.loadAndRunInPlayground(query)
        navigateTopLevel(ROUTE_PLAYGROUND)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (isTopLevel && !useNavigationRail) {
                    NavigationBar {
                        TOP_LEVEL_DESTINATIONS.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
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
                if (isTopLevel && useNavigationRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        TOP_LEVEL_DESTINATIONS.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_COURSE,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_COURSE) {
                        CourseHomeScreen(
                            uiState = uiState,
                            onSelectLevelFilter = viewModel::setLevelFilter,
                            onOpenLesson = { lessonId ->
                                navController.navigate("lesson/$lessonId")
                            },
                            onOpenChallenges = { navigateTopLevel(ROUTE_CHALLENGES) }
                        )
                    }

                    composable(ROUTE_PLAYGROUND) {
                        SqlPlaygroundScreen(
                            uiState = uiState,
                            onSqlChange = viewModel::updatePlaygroundSql,
                            onExecuteClick = { viewModel.executePlaygroundQuery(recordHistory = true) },
                            onLoadAndRun = viewModel::loadAndRunInPlayground,
                            onResetDbClick = viewModel::resetPlaygroundDatabase,
                            onDismissBanner = viewModel::dismissStatusBanner
                        )
                    }

                    composable(ROUTE_CHALLENGES) {
                        ChallengesScreen(
                            uiState = uiState,
                            onSelectDifficulty = viewModel::setChallengeDifficultyFilter,
                            onOpenChallenge = { challengeId ->
                                navController.navigate("challenge/$challengeId")
                            }
                        )
                    }

                    composable(ROUTE_REFERENCE) {
                        SqlReferenceScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateReferenceSearch,
                            onCategoryChange = viewModel::updateReferenceCategory,
                            onTryInConsole = ::openQueryInPlayground
                        )
                    }

                    composable(
                        route = ROUTE_LESSON_DETAIL,
                        arguments = listOf(
                            navArgument("lessonId") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""
                        LessonDetailScreen(
                            lessonId = lessonId,
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onNavigateToLesson = { nextId ->
                                navController.navigate("lesson/$nextId") {
                                    popUpTo("lesson/$lessonId") { inclusive = true }
                                }
                            },
                            onRunExample = viewModel::runLessonExample,
                            onOpenInConsole = ::openQueryInPlayground,
                            onExerciseSqlChange = viewModel::updateExerciseSql,
                            onResetExerciseSql = viewModel::resetExerciseSql,
                            onEvaluateExercise = viewModel::evaluateLessonExercise,
                            onSelectQuizOption = viewModel::selectQuizOption
                        )
                    }

                    composable(
                        route = ROUTE_CHALLENGE_DETAIL,
                        arguments = listOf(
                            navArgument("challengeId") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val challengeId = backStackEntry.arguments?.getString("challengeId") ?: ""
                        ChallengeDetailScreen(
                            challengeId = challengeId,
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSqlChange = viewModel::updateChallengeSql,
                            onResetSql = viewModel::resetChallengeSql,
                            onEvaluate = viewModel::evaluateChallenge
                        )
                    }
                }
            }
        }
    }
}
