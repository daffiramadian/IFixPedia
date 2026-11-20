package com.ifixpedia.app.navigation

import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ifixpedia.app.BuildConfig
import com.ifixpedia.app.domain.model.Role
import com.ifixpedia.app.feature.auth.presentation.AuthViewModel
import com.ifixpedia.app.feature.auth.presentation.ForgotPasswordScreen
import com.ifixpedia.app.feature.auth.presentation.LoginScreen
import com.ifixpedia.app.feature.auth.presentation.RegisterScreen
import com.ifixpedia.app.feature.chat.navigation.chatGraph
import com.ifixpedia.app.feature.chat.navigation.navigateToRoomChat
import com.ifixpedia.app.feature.client.estimate.presentation.ClientHomeScreen
import com.ifixpedia.app.feature.client.estimate.presentation.DeviceProblemScreen
import com.ifixpedia.app.feature.client.estimate.presentation.EstimateResultScreen
import com.ifixpedia.app.feature.client.estimate.presentation.EstimateViewModel
import com.ifixpedia.app.feature.map.presentation.ClientTechnicianMapScreen
import com.ifixpedia.app.feature.map.presentation.TechnicianMapViewModel
import com.ifixpedia.app.feature.map.presentation.TechnicianLocationPickerScreen
import com.ifixpedia.app.feature.client.estimate.presentation.PhotoContactScreen
import com.ifixpedia.app.feature.client.technician_profile.presentation.TechnicianProfileScreen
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
    const val CLIENT_HOME = "client/home"
    const val ESTIMATE_STEP_1 = "client/estimate/step1"
    const val ESTIMATE_STEP_2 = "client/estimate/step2"
    const val ESTIMATE_RESULT = "client/estimate/result"
    const val CLIENT_TECHNICIAN_MAP = "client/technician-map/{category}"
    const val TECHNICIAN_PROFILE = "client/technician/{technicianId}?distanceKm={distanceKm}"
    const val TECHNICIAN_LOCATION_PICKER = "map/location-picker/{technicianId}/{mode}"

    fun clientTechnicianMap(category: String): String = "client/technician-map/$category"
    fun clientTechnicianProfile(technicianId: String, distanceKm: Double? = null): String {
        val distance = distanceKm?.let {
            "?distanceKm=${String.format(java.util.Locale.US, "%.4f", it)}"
        }.orEmpty()
        return "client/technician/${Uri.encode(technicianId)}$distance"
    }
    fun shopLocationPicker(technicianId: String, mode: String): String = "map/location-picker/$technicianId/$mode"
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
    startDestination: String = if (BuildConfig.DEBUG && BuildConfig.MAP_TEST_MODE) AppRoutes.CLIENT_GRAPH else AppRoutes.SPLASH,
    onBookTechnician: (String) -> Unit = {}
) {
    NavHost (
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
            startDestination = if (BuildConfig.DEBUG && BuildConfig.MAP_TEST_MODE) AppRoutes.clientTechnicianMap("Laptop") else AppRoutes.CLIENT_HOME,
            route = AppRoutes.CLIENT_GRAPH
        ) {
            composable(AppRoutes.CLIENT_HOME) { backStackEntry ->
                val mapReturnTab by backStackEntry.savedStateHandle
                    .getStateFlow("map_return_tab", 0)
                    .collectAsState()
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(AppRoutes.CLIENT_GRAPH)
                }
                val estimateViewModel: EstimateViewModel = hiltViewModel(parentEntry)
                ClientHomeScreen(
                    viewModel = estimateViewModel,
                    initialSelectedTab = mapReturnTab,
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
                    onFindTechnician = { category ->
                        navController.navigate(AppRoutes.clientTechnicianMap(category))
                    },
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

            composable(
                route = AppRoutes.CLIENT_TECHNICIAN_MAP,
                arguments = listOf(navArgument("category") { type = NavType.StringType })
            ) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(AppRoutes.CLIENT_GRAPH)
                }
                val mapViewModel: TechnicianMapViewModel = hiltViewModel(parentEntry)
                val estimateViewModel: EstimateViewModel = hiltViewModel(parentEntry)
                val estimateState by estimateViewModel.state.collectAsState()
                val requestedBookingPreviewId by backStackEntry.savedStateHandle
                    .getStateFlow<String?>("requested_booking_preview", null)
                    .collectAsState()
                ClientTechnicianMapScreen(
                    category = backStackEntry.arguments?.getString("category").orEmpty(),
                    viewModel = mapViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateHomeTab = { tab ->
                        val homeEntry = runCatching {
                            navController.getBackStackEntry(AppRoutes.CLIENT_HOME)
                        }.getOrNull()
                        if (homeEntry != null) {
                            homeEntry.savedStateHandle["map_return_tab"] = tab
                            navController.popBackStack(AppRoutes.CLIENT_HOME, inclusive = false)
                        } else {
                            navController.navigate(AppRoutes.CLIENT_HOME) {
                                popUpTo(AppRoutes.CLIENT_GRAPH) { inclusive = false }
                            }
                        }
                    },
                    onEditShopLocation = { technicianId, mode ->
                        navController.navigate(AppRoutes.shopLocationPicker(technicianId, mode))
                    },
                    onOpenTechnicianProfile = { technicianId, distanceKm ->
                        navController.navigate(AppRoutes.clientTechnicianProfile(technicianId, distanceKm))
                    },
                    currentEstimation = estimateState.currentEstimation,
                    fallbackDescription = estimateState.description,
                    onOpenRoomChat = { chatId ->
                        navController.navigateToRoomChat(chatId)
                    },
                    requestedBookingPreviewId = requestedBookingPreviewId,
                    onBookingPreviewHandled = {
                        backStackEntry.savedStateHandle["requested_booking_preview"] = null
                    }
                )
            }

            composable(
                route = AppRoutes.TECHNICIAN_PROFILE,
                arguments = listOf(
                    navArgument("technicianId") { type = NavType.StringType },
                    navArgument("distanceKm") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { backStackEntry ->
                val technicianId = backStackEntry.arguments?.getString("technicianId").orEmpty()
                TechnicianProfileScreen(
                    viewModel = hiltViewModel(),
                    distanceKm = backStackEntry.arguments?.getString("distanceKm")?.toDoubleOrNull(),
                    onBackClick = { navController.popBackStack() },
                    // Return to the map's explicit preview; this does not create a service request.
                    onBookClick = {
                        if (navController.previousBackStackEntry != null) {
                            navController.previousBackStackEntry?.savedStateHandle
                                ?.set("requested_booking_preview", technicianId)
                            navController.popBackStack()
                        } else {
                            onBookTechnician(technicianId)
                        }
                    }
                )
            }

            composable(
                route = AppRoutes.TECHNICIAN_LOCATION_PICKER,
                arguments = listOf(
                    navArgument("technicianId") { type = NavType.StringType },
                    navArgument("mode") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(AppRoutes.CLIENT_GRAPH)
                }
                val mapViewModel: TechnicianMapViewModel = hiltViewModel(parentEntry)
                TechnicianLocationPickerScreen(
                    technicianId = backStackEntry.arguments?.getString("technicianId").orEmpty(),
                    initialMode = backStackEntry.arguments?.getString("mode").orEmpty(),
                    viewModel = mapViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        chatGraph(navController = navController)
    }
}
