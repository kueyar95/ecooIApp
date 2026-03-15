package com.ecooia.feature.auth.ui.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.ecooia.feature.auth.ui.login.LoginScreen
import com.ecooia.feature.auth.ui.register.RegisterScreen
import com.ecooia.feature.auth.ui.verify.VerifyCodeScreen

const val AUTH_GRAPH_ROUTE = "auth"
const val LOGIN_ROUTE = "auth/login"
const val REGISTER_ROUTE = "auth/register"
const val VERIFY_ROUTE = "auth/verify/{email}"

fun NavGraphBuilder.authGraph(
    navController: NavController,
    onLoginSuccess: () -> Unit
) {
    navigation(startDestination = LOGIN_ROUTE, route = AUTH_GRAPH_ROUTE) {
        composable(LOGIN_ROUTE) {
            LoginScreen(
                onLoginSuccess = onLoginSuccess,
                onNavigateToRegister = { navController.navigate(REGISTER_ROUTE) },
                onNavigateToVerify = { email -> navController.navigate("auth/verify/$email") }
            )
        }
        composable(REGISTER_ROUTE) {
            RegisterScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToVerify = { email -> navController.navigate("auth/verify/$email") { popUpTo(LOGIN_ROUTE) } }
            )
        }
        composable(
            route = VERIFY_ROUTE,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) {
            VerifyCodeScreen(
                onVerifySuccess = onLoginSuccess,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
