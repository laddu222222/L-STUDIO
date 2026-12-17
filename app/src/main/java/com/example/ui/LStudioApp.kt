package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R

const val ROUTE_STUDIO_HOME = "studio_home"
const val ROUTE_STUDIO_SYSTEM = "studio_system"
const val ROUTE_BRIEF_DETAIL = "brief_detail/{briefId}"

@Composable
fun LStudioApp(
    viewModel: StudioViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_STUDIO_HOME
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val isTopLevel = currentRoute == ROUTE_STUDIO_HOME || currentRoute == ROUTE_STUDIO_SYSTEM

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (isTopLevel && !useNavigationRail) {
                    NavigationBar {
                        NavigationBarItem(
                            selected = currentRoute == ROUTE_STUDIO_HOME,
                            onClick = {
                                navController.navigate(ROUTE_STUDIO_HOME) {
                                    launchSingleTop = true
                                    restoreState = true
                                    popUpTo(ROUTE_STUDIO_HOME) { saveState = true }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == ROUTE_STUDIO_HOME) {
                                        Icons.Filled.Architecture
                                    } else {
                                        Icons.Outlined.Architecture
                                    },
                                    contentDescription = stringResource(R.string.nav_studio)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_studio)) },
                            modifier = Modifier.testTag("nav_studio_tab")
                        )
                        NavigationBarItem(
                            selected = currentRoute == ROUTE_STUDIO_SYSTEM,
                            onClick = {
                                navController.navigate(ROUTE_STUDIO_SYSTEM) {
                                    launchSingleTop = true
                                    restoreState = true
                                    popUpTo(ROUTE_STUDIO_HOME) { saveState = true }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == ROUTE_STUDIO_SYSTEM) {
                                        Icons.Filled.Palette
                                    } else {
                                        Icons.Outlined.Palette
                                    },
                                    contentDescription = stringResource(R.string.nav_system)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_system)) },
                            modifier = Modifier.testTag("nav_system_tab")
                        )
                    }
                }
            },
            floatingActionButton = {
                if (currentRoute == ROUTE_STUDIO_HOME) {
                    ExtendedFloatingActionButton(
                        onClick = { viewModel.setComposerVisible(true) },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = stringResource(R.string.cd_add_brief)
                            )
                        },
                        text = { Text(stringResource(R.string.action_new_brief)) },
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.testTag("new_brief_fab")
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevel && useNavigationRail) {
                    NavigationRail {
                        NavigationRailItem(
                            selected = currentRoute == ROUTE_STUDIO_HOME,
                            onClick = {
                                navController.navigate(ROUTE_STUDIO_HOME) {
                                    launchSingleTop = true
                                    restoreState = true
                                    popUpTo(ROUTE_STUDIO_HOME) { saveState = true }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == ROUTE_STUDIO_HOME) {
                                        Icons.Filled.Architecture
                                    } else {
                                        Icons.Outlined.Architecture
                                    },
                                    contentDescription = stringResource(R.string.nav_studio)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_studio)) },
                            modifier = Modifier.testTag("rail_studio_tab")
                        )
                        NavigationRailItem(
                            selected = currentRoute == ROUTE_STUDIO_SYSTEM,
                            onClick = {
                                navController.navigate(ROUTE_STUDIO_SYSTEM) {
                                    launchSingleTop = true
                                    restoreState = true
                                    popUpTo(ROUTE_STUDIO_HOME) { saveState = true }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == ROUTE_STUDIO_SYSTEM) {
                                        Icons.Filled.Palette
                                    } else {
                                        Icons.Outlined.Palette
                                    },
                                    contentDescription = stringResource(R.string.nav_system)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_system)) },
                            modifier = Modifier.testTag("rail_system_tab")
                        )
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_STUDIO_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_STUDIO_HOME) {
                        StudioHomeScreen(
                            uiState = uiState,
                            onSelectCategory = viewModel::selectCategory,
                            onOpenBrief = { briefId ->
                                navController.navigate("brief_detail/$briefId")
                            },
                            onTogglePin = viewModel::togglePin,
                            onDeleteBrief = viewModel::deleteBrief
                        )
                    }

                    composable(ROUTE_STUDIO_SYSTEM) {
                        StudioSystemScreen()
                    }

                    composable(
                        route = ROUTE_BRIEF_DETAIL,
                        arguments = listOf(navArgument("briefId") { type = NavType.StringType })
                    ) { entry ->
                        val briefId = entry.arguments?.getString("briefId").orEmpty()
                        val currentState = uiState
                        val brief = if (currentState is StudioUiState.Ready) {
                            currentState.briefs.firstOrNull { it.id == briefId }
                        } else {
                            null
                        }
                        BriefDetailScreen(
                            brief = brief,
                            onBack = { navController.popBackStack() },
                            onTogglePin = viewModel::togglePin,
                            onDelete = viewModel::deleteBrief
                        )
                    }
                }
            }
        }
    }

    val readyState = uiState as? StudioUiState.Ready
    if (readyState?.isComposerVisible == true) {
        BriefComposerDialog(
            onDismiss = { viewModel.setComposerVisible(false) },
            onSave = viewModel::addBrief
        )
    }
}
