package com.example.pariwisataproject.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.pariwisataproject.core.components.BottomBar
import com.example.pariwisataproject.screen.*
import com.example.pariwisataproject.viewmodel.AuthViewModel

// ====================================================
// GUARD: CEK TIMEOUT PADA SETIAP SCREEN
// ====================================================
@Composable
fun GuardedScreen(
    authViewModel: AuthViewModel,
    navController: NavHostController,
    content: @Composable () -> Unit
) {
    LaunchedEffect(Unit) {
        if (authViewModel.checkTimeout()) {
            authViewModel.forceLogout()
            navController.navigate(AppRoute.LOGIN) {
                popUpTo(0)
            }
        } else {
            authViewModel.updateActivity()
        }
    }
    content()
}

// ====================================================
// APP NAVIGATION
// ====================================================
@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
) {
    val navController = rememberNavController()

    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

    val startDestination = if (isLoggedIn) AppRoute.HOME else AppRoute.LOGIN

    Scaffold(
        bottomBar = {
            if (isLoggedIn) {
                BottomBar(navController)
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {

            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {

                // LOGIN
                composable(AppRoute.LOGIN) {
                    LoginScreen(
                        authViewModel = authViewModel,
                        onLoginSuccess = {
                            navController.navigate(AppRoute.HOME) {
                                popUpTo(0)
                            }
                        },
                        onShowRegister = { navController.navigate(AppRoute.REGISTER) }
                    )
                }

                // REGISTER
                composable(AppRoute.REGISTER) {
                    RegisterScreen(
                        authViewModel = authViewModel,
                        onRegisterSuccess = { navController.popBackStack() },
                        onShowLogin = { navController.popBackStack() }
                    )
                }

                // HOME
                composable(AppRoute.HOME) {
                    GuardedScreen(authViewModel, navController) {
                        HomeScreen(
                            onProfileClick = { navController.navigate(AppRoute.PROFILE) },
                            onSeeAllDestinations = { navController.navigate(AppRoute.DESTINASI) },
                            onSeeFavorites = { navController.navigate(AppRoute.FAVORITES) },
                            onCommunityClick = { navController.navigate(AppRoute.COMMUNITY) }
                        )
                    }
                }

                // DESTINASI
                composable(AppRoute.DESTINASI) {
                    GuardedScreen(authViewModel, navController) {
                        DestinasiScreen(
                            onBack = { navController.popBackStack() },
                            navController = navController
                        )
                    }
                }

                // ADD DESTINASI
                composable(AppRoute.ADD_DESTINASI) {
                    GuardedScreen(authViewModel, navController) {
                        AddDestinasiScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
                // PROFILE
                composable(AppRoute.PROFILE) {
                    GuardedScreen(authViewModel, navController) {
                        ProfileScreen(
                            onBack = { navController.popBackStack() },
                            onLogout = {
                                authViewModel.logout {
                                    navController.navigate(AppRoute.LOGIN) {
                                        popUpTo(0)
                                    }
                                }
                            }
                        )
                    }
                }

                composable(AppRoute.FAVORITES) {
                    GuardedScreen(authViewModel, navController) {
                        FavoriteDestinasiScreen(onBack = { navController.popBackStack() })
                    }
                }

                composable(AppRoute.COMMUNITY) {
                    GuardedScreen(authViewModel, navController) {
                        CommunityScreen(
                            onCreatePost = { navController.navigate(AppRoute.CREATE_POST) }
                        )
                    }
                }

                composable(AppRoute.CREATE_POST) {
                    GuardedScreen(authViewModel, navController) {
                        CreatePostScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                // SETTING
                composable(AppRoute.SETTING) {
                    GuardedScreen(authViewModel, navController) {
                        SettingScreen(
                            onBack = { navController.popBackStack() },
                            onLogout = {
                                authViewModel.logout {
                                    navController.navigate(AppRoute.LOGIN) {
                                        popUpTo(0)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}