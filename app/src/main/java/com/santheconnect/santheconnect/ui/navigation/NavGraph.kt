package com.santheconnect.santheconnect.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.santheconnect.santheconnect.ui.screens.addlocation.AddLocationScreen
import com.santheconnect.santheconnect.ui.screens.calendar.SantheCalendarScreen
import com.santheconnect.santheconnect.ui.screens.home.HomeScreen
import com.santheconnect.santheconnect.ui.screens.map.MapScreen
import com.santheconnect.santheconnect.ui.screens.reviews.ReviewScreen
import com.santheconnect.santheconnect.viewmodel.ReviewViewModel

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Map : Screen("map")
    object Calendar : Screen("calendar")
    object AddLocation : Screen("add_location")
    object Reviews : Screen("reviews/{locationId}") {
        fun createRoute(locationId: String) = "reviews/$locationId"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(Screen.Map.route) {
            MapScreen(navController = navController)
        }
        composable(Screen.Calendar.route) {
            SantheCalendarScreen(navController = navController)
        }
        composable(Screen.AddLocation.route) {
            AddLocationScreen(navController = navController)
        }
        composable(Screen.Reviews.route) { backStackEntry ->
            val locationId = backStackEntry.arguments
                ?.getString("locationId") ?: ""
            val reviewViewModel: ReviewViewModel = viewModel()
            ReviewScreen(
                locationId = locationId,
                navController = navController,
                viewModel = reviewViewModel
            )
        }
    }
}