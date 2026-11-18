package com.ifixpedia.app.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import android.net.Uri
import androidx.navigation.NavController
import com.ifixpedia.app.feature.client.technician_profile.presentation.TechnicianProfileScreen
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ifixpedia.app.domain.model.Role
import com.ifixpedia.app.feature.auth.presentation.AuthViewModel
import com.ifixpedia.app.feature.auth.presentation.ForgotPasswordScreen
import com.ifixpedia.app.feature.auth.presentation.LoginScreen
import com.ifixpedia.app.feature.auth.presentation.RegisterScreen
import com.ifixpedia.app.feature.chat.presentation.screens.RoomChatRoute
import com.ifixpedia.app.feature.client.estimate.presentation.ClientHomeScreen
import com.ifixpedia.app.feature.client.estimate.presentation.DeviceProblemScreen
import com.ifixpedia.app.feature.client.estimate.presentation.EstimateResultScreen
import com.ifixpedia.app.feature.client.estimate.presentation.EstimateViewModel
import com.ifixpedia.app.feature.client.estimate.presentation.PhotoContactScreen
import com.ifixpedia.app.feature.onboarding.presentation.OnboardingScreen
import com.ifixpedia.app.feature.onboarding.presentation.RoleSelectionScreen
import com.ifixpedia.app.feature.onboarding.presentation.SplashScreen
import com.ifixpedia.app.feature.onboarding.presentation.WelcomeScreen

object AppRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val WELCOME = "welcome"
    const val ROLE_SELECTION = "role_selection"

    // Section 01 — Login & Pendaftaran
    const val AUTH_LOGIN = "auth/login"
    const val AUTH_REGISTER = "auth/register/{role}"
    const val AUTH_FORGOT_PASSWORD = "auth/forgot_password"

    fun authRegister(role: String): String = "auth/register/$role"

    // Section 02 — Beranda Klien & Estimasi Biaya
    const val CLIENT_GRAPH = "client_graph"
    const val TECHNICIAN_PROFILE = "client/technician/{technicianId}?distanceKm={distanceKm}"
    const val CLIENT_HOME = "client/home"
    const val ESTIMATE_STEP_1 = "client/estimate/step1"
    const val ESTIMATE_STEP_2 = "client/estimate/step2"
    const val ESTIMATE_RESULT = "client/estimate/result"

    // Chat
    const val ROOM_CHAT = "room_chat"
}

object Screen {
    const val ROOM_CHAT = AppRoutes.ROOM_CHAT
    const val STORAGE_TEST = "storage_test"
}

fun NavController.navigateToTechnicianProfile(id: String, distanceKm: Double? = null) {
    val distance = distanceKm?.let { "?distanceKm=$it" }.orEmpty()
    navigate("client/technician/${Uri.encode(id)}$distance")
}

private const val SLIDE_MS = 300

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = AppRoutes.SPLASH,
    onBookTechnician: (String) -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { fadeIn(tween(SLIDE_MS)) },
        exitTransition = { fadeOut(tween(SLIDE_MS)) },
        popEnterTransition = { fadeIn(tween(SLIDE_MS)) },
        popExitTransition = { fadeOut(tween(SLIDE_MS)) }
    ) {
        composable(
            route = AppRoutes.SPLASH,
            exitTransition = { fadeOut(tween(SLIDE_MS)) }
        ) {
            val authViewModel: AuthViewModel = hiltViewModel()
            SplashScreen(
                onFinished = {
                    authViewModel.checkStartupDestination { activeUser, hasCompletedOnboarding ->
                        when {
                            activeUser != null -> {
                                navController.navigate(AppRoutes.CLIENT_GRAPH) {
                                    popUpTo(AppRoutes.SPLASH) { inclusive = true }
                                }
                            }
                            hasCompletedOnboarding -> {
                                navController.navigate(AppRoutes.WELCOME) {
                                    popUpTo(AppRoutes.SPLASH) { inclusive = true }
                                }
                            }
                            else -> {
                                navController.navigate(AppRoutes.ONBOARDING) {
                                    popUpTo(AppRoutes.SPLASH) { inclusive = true }
                                }
                            }
                        }
                    }
                }
            )
        }

        composable(
            route = AppRoutes.ONBOARDING,
            enterTransition = { slideInHorizontally(tween(SLIDE_MS)) { it } },
            popEnterTransition = { slideInHorizontally(tween(SLIDE_MS)) { -it } }
        ) {
            val authViewModel: AuthViewModel = hiltViewModel()
            OnboardingScreen(
                onFinished = {
                    authViewModel.completeOnboarding()
                    navController.navigate(AppRoutes.WELCOME) {
                        popUpTo(AppRoutes.ONBOARDING) { inclusive = true }
                    }
                },
                onSkip = {
                    authViewModel.completeOnboarding()
                    navController.navigate(AppRoutes.WELCOME) {
                        popUpTo(AppRoutes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = AppRoutes.WELCOME,
            enterTransition = { slideInHorizontally(tween(SLIDE_MS)) { it } },
            popEnterTransition = { slideInHorizontally(tween(SLIDE_MS)) { -it } }
        ) {
            WelcomeScreen(
                onContinue = {
                    navController.navigate(AppRoutes.ROLE_SELECTION) {
                        launchSingleTop = true
                    }
                },
                onExistingAccount = {
                    navController.navigate(AppRoutes.AUTH_LOGIN) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = AppRoutes.ROLE_SELECTION,
            enterTransition = { slideInHorizontally(tween(SLIDE_MS)) { it } },
            popEnterTransition = { slideInHorizontally(tween(SLIDE_MS)) { -it } }
        ) {
            RoleSelectionScreen(
                onBack = { navController.popBackStack() },
                onClientSelected = {
                    navController.navigate(AppRoutes.authRegister(Role.CLIENT))
                },
                onTechnicianSelected = {
                    navController.navigate(AppRoutes.authRegister(Role.TEKNISI))
                }
            )
        }

        composable(
            route = AppRoutes.AUTH_LOGIN,
            enterTransition = { slideInHorizontally(tween(SLIDE_MS)) { it } },
            popEnterTransition = { slideInHorizontally(tween(SLIDE_MS)) { -it } }
        ) {
            LoginScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navController.navigate(AppRoutes.WELCOME) {
                            popUpTo(AppRoutes.AUTH_LOGIN) { inclusive = true }
                        }
                    }
                },
                onLoginSuccess = {
                    navController.navigate(AppRoutes.CLIENT_GRAPH) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(AppRoutes.ROLE_SELECTION)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(AppRoutes.AUTH_FORGOT_PASSWORD)
                }
            )
        }

        composable(
            route = AppRoutes.AUTH_REGISTER,
            arguments = listOf(navArgument("role") { type = NavType.StringType }),
            enterTransition = { slideInHorizontally(tween(SLIDE_MS)) { it } },
            popEnterTransition = { slideInHorizontally(tween(SLIDE_MS)) { -it } }
        ) { backStackEntry ->
            val roleArg = backStackEntry.arguments?.getString("role") ?: Role.CLIENT
            RegisterScreen(
                initialRole = roleArg,
                onBack = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(AppRoutes.CLIENT_GRAPH) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(AppRoutes.AUTH_LOGIN) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = AppRoutes.AUTH_FORGOT_PASSWORD,
            enterTransition = { slideInHorizontally(tween(SLIDE_MS)) { it } },
            popEnterTransition = { slideInHorizontally(tween(SLIDE_MS)) { -it } }
        ) {
            ForgotPasswordScreen(
                onBack = { navController.popBackStack() },
                onBackToLogin = { navController.popBackStack() }
            )
        }

        navigation(
            startDestination = AppRoutes.CLIENT_HOME,
            route = AppRoutes.CLIENT_GRAPH
        ) {
            composable(
                AppRoutes.TECHNICIAN_PROFILE,
                arguments = listOf(
                    navArgument("technicianId") { type = NavType.StringType },
                    navArgument("distanceKm") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { entry ->
                TechnicianProfileScreen(
                    viewModel = hiltViewModel(),
                    distanceKm = entry.arguments?.getString("distanceKm")?.toDoubleOrNull(),
                    onBackClick = { navController.popBackStack() },
                    onBookClick = { onBookTechnician(requireNotNull(entry.arguments?.getString("technicianId"))) }
                )
            }
            composable(AppRoutes.CLIENT_HOME) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(AppRoutes.CLIENT_GRAPH)
                }
                val estimateViewModel: EstimateViewModel = hiltViewModel(parentEntry)
                ClientHomeScreen(
                    viewModel = estimateViewModel,
                    onStartEstimate = { category ->
                        estimateViewModel.startNewEstimate(category)
                        navController.navigate(AppRoutes.ESTIMATE_STEP_1)
                    },
                    onOpenEstimationResult = { estimation ->
                        estimateViewModel.openHistoryEstimation(estimation)
                        navController.navigate(AppRoutes.ESTIMATE_RESULT)
                    },
                    onLoggedOut = {
                        navController.navigate(AppRoutes.WELCOME) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = AppRoutes.ESTIMATE_STEP_1,
                enterTransition = { slideInHorizontally(tween(SLIDE_MS)) { it } },
                popEnterTransition = { slideInHorizontally(tween(SLIDE_MS)) { -it } }
            ) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(AppRoutes.CLIENT_GRAPH)
                }
                val estimateViewModel: EstimateViewModel = hiltViewModel(parentEntry)
                DeviceProblemScreen(
                    viewModel = estimateViewModel,
                    onBack = { navController.popBackStack() },
                    onNextStep = { navController.navigate(AppRoutes.ESTIMATE_STEP_2) }
                )
            }

            composable(
                route = AppRoutes.ESTIMATE_STEP_2,
                enterTransition = { slideInHorizontally(tween(SLIDE_MS)) { it } },
                popEnterTransition = { slideInHorizontally(tween(SLIDE_MS)) { -it } }
            ) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(AppRoutes.CLIENT_GRAPH)
                }
                val estimateViewModel: EstimateViewModel = hiltViewModel(parentEntry)
                PhotoContactScreen(
                    viewModel = estimateViewModel,
                    onBack = { navController.popBackStack() },
                    onEstimateSuccess = {
                        navController.navigate(AppRoutes.ESTIMATE_RESULT) {
                            popUpTo(AppRoutes.CLIENT_HOME)
                        }
                    }
                )
            }

            composable(
                route = AppRoutes.ESTIMATE_RESULT,
                enterTransition = { slideInHorizontally(tween(SLIDE_MS)) { it } },
                popEnterTransition = { slideInHorizontally(tween(SLIDE_MS)) { -it } }
            ) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(AppRoutes.CLIENT_GRAPH)
                }
                val estimateViewModel: EstimateViewModel = hiltViewModel(parentEntry)
                EstimateResultScreen(
                    viewModel = estimateViewModel,
                    onBackToHome = {
                        navController.popBackStack(AppRoutes.CLIENT_HOME, inclusive = false)
                    },
                    onRefineDescription = {
                        navController.navigate(AppRoutes.ESTIMATE_STEP_1) {
                            popUpTo(AppRoutes.CLIENT_HOME)
                        }
                    }
                )
            }
        }

        composable(
            route = AppRoutes.ROOM_CHAT,
            enterTransition = { slideInHorizontally(tween(SLIDE_MS)) { it } },
            popEnterTransition = { slideInHorizontally(tween(SLIDE_MS)) { -it } }
        ) {
            RoomChatRoute(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
