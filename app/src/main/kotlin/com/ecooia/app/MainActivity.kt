package com.ecooia.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ecooia.app.navigation.EcooiaNavHost
import com.ecooia.app.navigation.TopLevelDestination
import com.ecooia.core.ui.component.EcooiaLoadingState
import com.ecooia.core.ui.theme.EcooiaTheme
import com.ecooia.feature.auth.ui.navigation.AUTH_GRAPH_ROUTE
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EcooiaTheme {
                val appState by viewModel.appState.collectAsStateWithLifecycle()
                EcooiaApp(appState = appState, onLoginSuccess = viewModel::onLoginSuccess)
            }
        }
    }
}

@Composable
private fun EcooiaApp(appState: AppState, onLoginSuccess: () -> Unit) {
    when (appState) {
        AppState.Loading -> EcooiaLoadingState()
        else -> {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            val isInAuthFlow = currentDestination?.hierarchy?.any { it.route == AUTH_GRAPH_ROUTE } == true
            val showBottomBar = appState == AppState.Authenticated && !isInAuthFlow
            val startDestination = if (appState == AppState.Authenticated) TopLevelDestination.Home.route else AUTH_GRAPH_ROUTE

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                bottomBar = {
                    AnimatedVisibility(visible = showBottomBar, enter = slideInVertically(initialOffsetY = { it }), exit = slideOutVertically(targetOffsetY = { it })) {
                        NavigationBar {
                            TopLevelDestination.entries.forEach { destination ->
                                val isSelected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
                                NavigationBarItem(
                                    icon = { Icon(destination.icon, contentDescription = destination.label) },
                                    label = { Text(destination.label) },
                                    selected = isSelected,
                                    onClick = {
                                        navController.navigate(destination.route) {
                                            popUpTo(TopLevelDestination.Home.route) { saveState = true }
                                            launchSingleTop = true; restoreState = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                EcooiaNavHost(
                    navController = navController,
                    startDestination = startDestination,
                    onLoginSuccess = {
                        onLoginSuccess()
                        navController.navigate(TopLevelDestination.Home.route) { popUpTo(AUTH_GRAPH_ROUTE) { inclusive = true } }
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
