package ca.gbc.comp3074.group88.kitchensync.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.screens.AddRecipeScreen
import ca.gbc.comp3074.group88.kitchensync.screens.CreateRecipeCollection
import ca.gbc.comp3074.group88.kitchensync.screens.DashboardScreen
import ca.gbc.comp3074.group88.kitchensync.screens.EditRecipeScreen
import ca.gbc.comp3074.group88.kitchensync.screens.MealPlannerScreen
import ca.gbc.comp3074.group88.kitchensync.screens.NutritionTrackerScreen
import ca.gbc.comp3074.group88.kitchensync.screens.RecipeCollectionDetail
import ca.gbc.comp3074.group88.kitchensync.screens.RecipeCollectionScreen
import ca.gbc.comp3074.group88.kitchensync.screens.RecipeListScreen
import ca.gbc.comp3074.group88.kitchensync.screens.RecipeViewScreen
import ca.gbc.comp3074.group88.kitchensync.screens.SettingsScreen
import ca.gbc.comp3074.group88.kitchensync.viewmodelfactories.IngredientViewModelFactory
import ca.gbc.comp3074.group88.kitchensync.viewmodelfactories.MealEntryViewModelFactory
import ca.gbc.comp3074.group88.kitchensync.viewmodelfactories.NutritionalGoalViewModelFactory
import ca.gbc.comp3074.group88.kitchensync.viewmodelfactories.RecipeViewModelFactory
import ca.gbc.comp3074.group88.kitchensync.viewmodels.IngredientViewModel
import ca.gbc.comp3074.group88.kitchensync.viewmodels.MealEntryViewModel
import ca.gbc.comp3074.group88.kitchensync.viewmodels.NutritionalGoalViewModel
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel


enum class Destination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val contentDescription: String
) {
    DASHBOARD("dashboard", "Dashboard", Icons.Default.Home, "Dashboard"),
    RECIPE_LIST("recipelist", "Recipes", Icons.Default.SoupKitchen, "Recipe List"),
    RECIPE_COLLECTION("recipecollection", "Collections", Icons.Default.CollectionsBookmark, "Recipe Collection"),
    NUTRITION_TRACKER("nutritiontracker", "Nutrition", Icons.Default.MonitorHeart, "Nutrition Tracker"),
    MEAL_PLANNER("mealplanner", "Meal Planner", Icons.Default.CalendarMonth, "Meal Planner"),
    SETTINGS("settings", "Settings", Icons.Default.Settings, "Settings"),
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Destination,
    modifier: Modifier = Modifier
) {
    var selectedRecipe by remember { mutableStateOf<Recipe?>(null) }

    val context = LocalContext.current
    val database = remember(context) {
        AppDatabase.getDatabase(context)
    }

    val recipeViewModel: RecipeViewModel = viewModel(
        factory = RecipeViewModelFactory(database)
    )
    val ingredientViewModel: IngredientViewModel = viewModel(
        factory = IngredientViewModelFactory(database.ingredientDao())
    )
    val mealEntryViewModel: MealEntryViewModel = viewModel(
        factory = MealEntryViewModelFactory(database.mealEntryDao())
    )

    val nutritionalGoalViewModel: NutritionalGoalViewModel = viewModel(
        factory = NutritionalGoalViewModelFactory(database.nutritionalGoalDao())
    )

    NavHost(
        navController,
        startDestination = startDestination.route
    ) {
        Destination.entries.forEach { destination ->
            composable(destination.route) {
                when (destination) {
                    Destination.DASHBOARD -> DashboardScreen(
                        modifier,
                        onNutritionClick = {navController.navigate("nutritiontracker")},
                        onMealPlanClick = {navController.navigate("mealplanner")},
                        mealEntryViewModel = mealEntryViewModel,
                        nutritionalGoalViewModel = nutritionalGoalViewModel,
                        recipeViewModel = recipeViewModel
                    )
                    Destination.RECIPE_LIST -> RecipeListScreen(
                        modifier,
                        onRecipeClick = { recipe ->
                            selectedRecipe = recipe
                            navController.navigate("recipeview")
                        },
                        onAddRecipeClick = {navController.navigate("addrecipeview")
                        },
                        recipeViewModel = recipeViewModel
                    )
                    Destination.RECIPE_COLLECTION -> RecipeCollectionScreen(
                        modifier = modifier,
                        onCollectionClick = { collectionID ->
                            navController.navigate("collectiondetail/$collectionID" )
                        },
                        onCreateCollectionClick = {
                            navController.navigate("createcollection")
                        }
                    )
                    Destination.NUTRITION_TRACKER -> NutritionTrackerScreen(modifier)
                    Destination.MEAL_PLANNER -> MealPlannerScreen(
                        modifier = Modifier,
                        mealEntryViewModel = mealEntryViewModel,
                        recipeViewModel = recipeViewModel)
                    Destination.SETTINGS -> SettingsScreen(modifier)
                }
            }
        }
        // Opens selected collection
        composable(
            route = "collectiondetail/{collectionID}",
            arguments = listOf(navArgument("collectionID") { type = NavType.IntType })
        ) { backStackEntry ->

            val collectionID = backStackEntry.arguments?.getInt("collectionID") ?: 0

            RecipeCollectionDetail(
                collectionID = collectionID,
                // Sets the recipe first, so Recipe View isn't blank
                onRecipeClick = { recipe ->
                    selectedRecipe = recipe
                    navController.navigate("recipeview")
                },
                onBackClick = {
                    navController.navigateUp()
                },
                modifier = modifier
            )
        }

// Opens create collection screen
        composable("createcollection") {
            CreateRecipeCollection(
                modifier = modifier,
                onBackClick = {
                    navController.navigateUp()
                },
                // After saving, go back to the collections list
                onCreateClick = {
                    navController.navigateUp()
                }
            )
        }

        // This is the recipe view screen that is navigated to from the recipe list screen
        composable("recipeview") {
            selectedRecipe?.let { recipe ->
                RecipeViewScreen(
                    modifier = modifier,
                    navController = navController,
                    recipe = recipe,
                    ingredientViewModel = ingredientViewModel,
                    mealEntryViewModel = mealEntryViewModel
                )
            }
        }

        // This is the add recipe view screen that is navigated to from the recipe list screen
        composable("addrecipeview") {
            AddRecipeScreen(
                modifier = modifier,
                navController = navController,
                recipeViewModel = recipeViewModel
            )
        }

        // Individual recipe view -> edit recipe view
        composable("editrecipeview") {
            selectedRecipe?.let { recipe ->
                EditRecipeScreen(
                    modifier = modifier,
                    navController = navController,
                    recipeViewModel = recipeViewModel,
                    ingredientViewModel = ingredientViewModel,
                    recipe = recipe
                )
            }
        }
    }
}

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        // Nav bar for bottom of screen for other screens
        bottomBar = {
            if (currentRoute != Destination.DASHBOARD.route) {
                NavigationBar(
                    windowInsets = NavigationBarDefaults.windowInsets,
                    containerColor = MaterialTheme.colorScheme.surface // Using Theme.kt default "surface" colour
                ) {
                    Destination.entries
                        .filter { it != Destination.SETTINGS }
                        .forEach { destination ->
                            NavigationBarItem(
                                selected = currentRoute == destination.route,
                                onClick = {
                                    navController.navigate(destination.route) {
                                        launchSingleTop = true
                                    }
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
        }
    ) { contentPadding ->
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            // For the dashboard, the nav bar goes on the left side
            if (currentRoute == Destination.DASHBOARD.route) {
                NavigationRail(
                    modifier = Modifier.width(82.dp),
                    containerColor = MaterialTheme.colorScheme.surface,
                    windowInsets = WindowInsets(0, 0, 0, 0)
                ) {
                    Spacer(
                        modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars)
                    )
                    Spacer(modifier = Modifier.height(64.dp))
                    // Display every destination except Settings
                    Destination.entries
                        .filter { it != Destination.SETTINGS }
                        .forEach { destination ->
                        NavigationRailItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    destination.icon,
                                    contentDescription = destination.contentDescription
                                )
                            },
                            label = { Text(destination.label) },
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Display settings separately
                    NavigationRailItem(
                        selected = currentRoute == Destination.SETTINGS.route,
                        onClick = {
                            navController.navigate(Destination.SETTINGS.route) {
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                Destination.SETTINGS.icon,
                                contentDescription = Destination.SETTINGS.contentDescription
                            )
                        },
                        label = { Text(Destination.SETTINGS.label) }
                    )
                    Spacer(
                        modifier = Modifier.height(contentPadding.calculateBottomPadding())
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (currentRoute == Destination.DASHBOARD.route) {
                            Modifier
                        } else {
                            Modifier.statusBarsPadding()
                        }
                    )
            ) {
                AppNavHost(
                    navController = navController,
                    startDestination = Destination.DASHBOARD,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}