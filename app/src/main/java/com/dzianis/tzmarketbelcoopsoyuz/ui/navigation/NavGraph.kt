package com.dzianis.tzmarketbelcoopsoyuz.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dzianis.tzmarketbelcoopsoyuz.domain.repository.AuthRepository
import com.dzianis.tzmarketbelcoopsoyuz.ui.screens.HomeScreen
import com.dzianis.tzmarketbelcoopsoyuz.ui.screens.LoginScreen
import com.dzianis.tzmarketbelcoopsoyuz.ui.screens.SignUpScreen
import com.dzianis.tzmarketbelcoopsoyuz.ui.viewmodel.AuthViewModel
import com.dzianis.tzmarketbelcoopsoyuz.ui.viewmodel.ShopViewModel

@Composable
fun AppNavGraph(
    authRepository: AuthRepository,
    authViewModel: AuthViewModel,
    shopViewModel: ShopViewModel
) {
    val navController = rememberNavController()

    val startDestination = if (authRepository.currentUser != null) {
        "home"
    } else {
        "login"
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToSignUp = { navController.navigate("signup") },
                onLoginSuccess = { 
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("signup") {
            SignUpScreen(
                viewModel = authViewModel,
                onNavigateToLogin = { navController.navigate("login") },
                onSignUpSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                        popUpTo("signup") { inclusive = true }
                    }
                }
            )
        }
        composable("home") {
            HomeScreen(
                viewModel = shopViewModel,
                onLogout = {
                    authRepository.logout()
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
    }
}
