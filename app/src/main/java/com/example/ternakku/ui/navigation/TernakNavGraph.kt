package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.screen.HewanDetailScreen
import com.example.ternakku.ui.screen.HewanFormScreen
import com.example.ternakku.ui.screen.HewanListScreen
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.screen.RegisterScreen
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanViewModel

@Composable
fun TernakNavGraph() {
    val context = LocalContext.current.applicationContext
    val tokenManager = remember { TokenManager(context) }
    val apiService = remember { RetrofitClient.createApiService(tokenManager) }
    val authRepository = remember { AuthRepository(apiService, tokenManager) }
    val hewanRepository = remember { HewanRepository(apiService, tokenManager) }

    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(authRepository)
    )
    val hewanViewModel: HewanViewModel = viewModel(
        factory = HewanViewModel.Factory(hewanRepository)
    )

    val navController = rememberNavController()
    val startDestination = remember {
        if (authViewModel.isLoggedIn()) Screen.HewanList.route else Screen.Login.route
    }

    val sessionExpiredMessage by hewanViewModel.sessionExpiredMessage.collectAsState()

    LaunchedEffect(sessionExpiredMessage) {
        val message = sessionExpiredMessage
        if (message != null) {
            authViewModel.setSessionNotice(message)
            hewanViewModel.resetAllState()
            hewanViewModel.consumeSessionExpired()
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    hewanViewModel.resetAllState()
                    navController.navigate(Screen.HewanList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.HewanList.route) {
            HewanListScreen(
                username = authViewModel.getCurrentUsername(),
                hewanViewModel = hewanViewModel,
                onNavigateToDetail = { hewanId ->
                    navController.navigate(Screen.HewanDetail.createRoute(hewanId))
                },
                onNavigateToCreate = {
                    navController.navigate(Screen.HewanCreate.route)
                },
                onNavigateToEdit = { hewanId ->
                    navController.navigate(Screen.HewanEdit.createRoute(hewanId))
                },
                onLogout = {
                    authViewModel.logout()
                    hewanViewModel.resetAllState()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Screen.HewanDetail.route,
            arguments = listOf(
                navArgument("hewanId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            HewanDetailScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.HewanEdit.createRoute(id))
                },
                onDeleteSuccess = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.HewanCreate.route) {
            HewanFormScreen(
                hewanId = null,
                hewanViewModel = hewanViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSaveSuccess = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.HewanEdit.route,
            arguments = listOf(
                navArgument("hewanId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            HewanFormScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSaveSuccess = {
                    navController.popBackStack()
                }
            )
        }
    }
}
