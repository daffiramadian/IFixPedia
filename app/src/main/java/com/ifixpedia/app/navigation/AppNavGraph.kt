package com.ifixpedia.app.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ifixpedia.app.feature.onboarding.presentation.OnboardingScreen
import com.ifixpedia.app.feature.onboarding.presentation.RoleSelectionScreen
import com.ifixpedia.app.feature.onboarding.presentation.SplashScreen
import com.ifixpedia.app.feature.onboarding.presentation.WelcomeScreen

/**
 * Section 00 — Peluncuran & Onboarding routes.
 */
object AppRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val WELCOME = "welcome"
    const val ROLE_SELECTION = "role_selection"

    /**
     * Temporary placeholder routes for Section 01 (login/register).
     * Role selection buttons navigate here until the auth flow is implemented.
     */
    const val AUTH_LOGIN_TEMP = "auth/login"
    const val AUTH_REGISTER_TEMP = "auth/register"
}

private const val SLIDE_MS = 300

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = AppRoutes.SPLASH
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(tween(SLIDE_MS)) },
        exitTransition = { fadeOut(tween(SLIDE_MS)) },
        popEnterTransition = { fadeIn(tween(SLIDE_MS)) },
        popExitTransition = { fadeOut(tween(SLIDE_MS)) }
    ) {
        composable(
            route = AppRoutes.SPLASH,
            exitTransition = { fadeOut(tween(SLIDE_MS)) }
        ) {
            SplashScreen(
                onFinished = {
                    navController.navigate(AppRoutes.ONBOARDING) {
                        popUpTo(AppRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = AppRoutes.ONBOARDING,
            enterTransition = { slideInHorizontally(tween(SLIDE_MS)) { it } },
            popEnterTransition = { slideInHorizontally(tween(SLIDE_MS)) { -it } }
        ) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(AppRoutes.WELCOME) {
                        popUpTo(AppRoutes.ONBOARDING) { inclusive = true }
                    }
                },
                onSkip = {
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
                    navController.navigate(AppRoutes.AUTH_LOGIN_TEMP) {
                        popUpTo(AppRoutes.WELCOME) { inclusive = true }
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
                onClientSelected = { navController.navigate(AppRoutes.AUTH_LOGIN_TEMP) },
                onTechnicianSelected = { navController.navigate(AppRoutes.AUTH_REGISTER_TEMP) }
            )
        }
    }
}
