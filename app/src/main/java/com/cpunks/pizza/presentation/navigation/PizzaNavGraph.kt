package com.cpunks.pizza.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cpunks.pizza.presentation.catalog.CatalogScreen
import com.cpunks.pizza.presentation.detail.DetailScreen
import com.cpunks.pizza.presentation.splash.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val CATALOG = "catalog"
    const val DETAIL = "detail"
    const val ARG_IMAGE = "imageUrl"
    const val ARG_NAME = "name"
}

@Composable
fun PizzaNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onReady = {
                    navController.navigate(Routes.CATALOG) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
            )
        }

        composable(
            route = Routes.CATALOG,
            enterTransition = { fadeIn(tween(400)) },
        ) {
            CatalogScreen(
                onOpenDetail = { imageUrl, name ->
                    navController.navigate(detailRoute(imageUrl, name))
                },
            )
        }

        composable(
            route = "${Routes.DETAIL}?${Routes.ARG_IMAGE}={${Routes.ARG_IMAGE}}&${Routes.ARG_NAME}={${Routes.ARG_NAME}}",
            arguments = listOf(
                navArgument(Routes.ARG_IMAGE) { type = NavType.StringType; defaultValue = "" },
                navArgument(Routes.ARG_NAME) { type = NavType.StringType; defaultValue = "" },
            ),
            enterTransition = { scaleIn(initialScale = 0.82f, animationSpec = tween(320)) + fadeIn(tween(320)) },
            exitTransition = { fadeOut(tween(180)) },
            popEnterTransition = { fadeIn(tween(180)) },
            popExitTransition = { scaleOut(targetScale = 0.82f, animationSpec = tween(280)) + fadeOut(tween(280)) },
        ) { entry ->
            DetailScreen(
                imageUrl = entry.arguments?.getString(Routes.ARG_IMAGE).orEmpty(),
                title = entry.arguments?.getString(Routes.ARG_NAME).orEmpty(),
                onBack = { navController.popBackStack() },
            )
        }
    }
}

private fun detailRoute(imageUrl: String, name: String): String {
    val encodedImage = android.net.Uri.encode(imageUrl)
    val encodedName = android.net.Uri.encode(name)
    return "${Routes.DETAIL}?${Routes.ARG_IMAGE}=$encodedImage&${Routes.ARG_NAME}=$encodedName"
}
