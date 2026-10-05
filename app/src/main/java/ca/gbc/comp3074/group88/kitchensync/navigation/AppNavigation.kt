package ca.gbc.comp3074.group88.kitchensync.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ca.gbc.comp3074.group88.kitchensync.screens.*

enum class Destination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val contentDescription: String
) {
    DASHBOARD("dashboard", "Dashboard", Icons.Default.Home, "Dashboard"),
    RECIPE_LIST("recipelist", "Recipe List", Icons.Default.SoupKitchen, "Recipe List"),
    RECIPE_COLLECTION("recipecollection", "Recipe Collection", Icons.Default.CollectionsBookmark, "Recipe Collection"),
    NUTRITION_TRACKER("nutritiontracker", "Nutrition Tracker", Icons.Default.MonitorHeart, "Nutrition Tracker"),
    MEAL_PLANNER("mealplanner", "Meal Planner", Icons.Default.CalendarMonth, "Meal Planner"),
    SETTINGS("settings", "Settings", Icons.Default.Settings, "Settings"),
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Destination,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController,
        startDestination = startDestination.route
    ) {
        Destination.entries.forEach { destination ->
            composable(destination.route) {
                when (destination) {
                    Destination.DASHBOARD -> DashboardScreen(modifier)
                    Destination.RECIPE_LIST -> RecipeListScreen(modifier, onRecipeClick = {navController.navigate("recipeview")})
                    Destination.RECIPE_COLLECTION -> RecipeCollectionScreen(modifier, onRecipeClick = {navController.navigate("recipeview")})
                    Destination.NUTRITION_TRACKER -> NutritionTrackerScreen(modifier)
                    Destination.MEAL_PLANNER -> MealPlannerScreen(modifier)
                    Destination.SETTINGS -> SettingsScreen(modifier)
                }
            }
        }
        composable("recipeview") {
            RecipeViewScreen(modifier)
        }
    }
}

@Composable
fun NavigationBar(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val startDestination = Destination.DASHBOARD
    var selectedDestination by rememberSaveable { mutableIntStateOf(startDestination.ordinal) }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
                Destination.entries.forEachIndexed { index, destination ->
                    NavigationBarItem(
                        selected = selectedDestination == index,
                        onClick = {
                            navController.navigate(route = destination.route)
                            selectedDestination = index
                        },
                        icon = {
                            Icon(
                                destination.icon,
                                contentDescription = destination.contentDescription
                            )
                        },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { contentPadding ->
        AppNavHost(navController, startDestination, modifier = Modifier.padding(contentPadding))
    }
}