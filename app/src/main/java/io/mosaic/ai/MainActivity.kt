package io.breakout.hackathon.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dagger.hilt.android.AndroidEntryPoint
import io.mosaic.ai.compose.components.BreakoutBottomNavigation
import io.mosaic.ai.compose.theme.BreakoutTheme
import io.mosaic.ai.features.ProjectsScreen
import io.mosaic.ai.features.details.ProjectDetailsScreenCompose
import io.mosaic.ai.features.chat.ChatScreen
import io.mosaic.ai.helper.PreferenceHelper
import io.mosaic.ai.navigation.BreakoutDestinations
import io.mosaic.ai.navigation.ChatScreen
import io.mosaic.ai.navigation.ProjectDetailsScreen
import io.mosaic.ai.navigation.ProjectsScreen
import javax.inject.Inject


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            BreakoutTheme {
                BreakoutApp(preferenceHelper)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreakoutApp(preferenceHelper: PreferenceHelper) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    LaunchedEffect(currentRoute) {
        Log.d("BreakoutApp", "Current route: $currentRoute")
        Log.d(
            "BreakoutApp",
            "Bottom nav routes: ${BreakoutDestinations.bottomNavItems.map { it.route }}"
        )
    }

    val isMainRoute = currentRoute?.let { route ->
        val isMain = BreakoutDestinations.bottomNavItems.any { it.route == route }
        Log.d("BreakoutApp", "Is main route: $isMain for route: $route")
        isMain
    } ?: false

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentColor = Color.White,
            bottomBar = {
                if (isMainRoute) {
                    BreakoutBottomNavigation(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            when (route) {
                                BreakoutDestinations.Projects -> navController.navigate(
                                    ProjectsScreen
                                )
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = ProjectsScreen,
                modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                composable<ProjectsScreen> {
                    ProjectsScreen(
                        onNavigateToChat = { navController.navigate(ChatScreen()) },
                        onNavigateToProjectDetails = { navController.navigate(ProjectDetailsScreen(it)) },
                        onNavigateToChatWithProject = { projectId -> 
                            navController.navigate(ChatScreen(projectId)) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable<ChatScreen> { backStackEntry ->
                    val args = backStackEntry.toRoute<ChatScreen>()
                    ChatScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToProjectDetails = { navController.navigate(ProjectDetailsScreen(it)) },
                        projectId = args.projectId
                    )
                }

                composable<ProjectDetailsScreen> { backStackEntry ->
                    val args = backStackEntry.toRoute<ProjectDetailsScreen>()

                    ProjectDetailsScreenCompose(
                        projectId = args.id,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToChat = { projectId -> 
                            navController.navigate(ChatScreen(projectId)) {
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    }
}

