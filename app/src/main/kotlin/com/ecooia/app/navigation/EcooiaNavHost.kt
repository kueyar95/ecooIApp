package com.ecooia.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ecooia.feature.auth.ui.navigation.AUTH_GRAPH_ROUTE
import com.ecooia.feature.auth.ui.navigation.authGraph

@Composable
fun EcooiaNavHost(
    navController: NavHostController,
    startDestination: String,
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(navController = navController, startDestination = startDestination, modifier = modifier) {
        authGraph(navController = navController, onLoginSuccess = onLoginSuccess)

        composable(TopLevelDestination.Home.route) { PlaceholderScreen("Dashboard") }
        composable(TopLevelDestination.Core.route) { PlaceholderScreen("CORE Builder") }
        composable(TopLevelDestination.Chat.route) { PlaceholderScreen("Chat") }
        composable(TopLevelDestination.Agents.route) { PlaceholderScreen("Agentes") }
        composable(TopLevelDestination.More.route) { PlaceholderScreen("Más") }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(title) }
}
