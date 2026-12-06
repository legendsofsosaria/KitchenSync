package ca.gbc.comp3074.group88.kitchensync.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase
import ca.gbc.comp3074.group88.kitchensync.models.MealEntry
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.screens.AddRecipeScreen
import ca.gbc.comp3074.group88.kitchensync.screens.CreateRecipeCollection
import ca.gbc.comp3074.group88.kitchensync.screens.DashboardScreen
import ca.gbc.comp3074.group88.kitchensync.screens.EditRecipeScreen
import ca.gbc.comp3074.group88.kitchensync.screens.MealPlannerScreen
import ca.gbc.comp3074.group88.kitchensync.screens.NutritionTrackerScreen
import ca.gbc.comp3074.group88.kitchensync.screens.OnlineRecipeViewScreen
import ca.gbc.comp3074.group88.kitchensync.screens.RecipeCollectionDetail
import ca.gbc.comp3074.group88.kitchensync.screens.RecipeCollectionScreen
import ca.gbc.comp3074.group88.kitchensync.screens.RecipeImportScreen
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
    modifier: Modifier = Modifier,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit
) {
    var selectedRecipe by remember { mutableStateOf<Recipe?>(null) }
    var pendingMealEdit by remember { mutableStateOf<MealEntry?>(null) }

    val context = LocalContext.current
    val database = remember(context) {
        AppDatabase.getDatabase(context)
    }

    val profilePrefs = remember(context) {
        context.getSharedPreferences(
            "kitchensync_profile",
            android.content.Context.MODE_PRIVATE
        )
    }

    var profileFirstName by remember {
        mutableStateOf(profilePrefs.getString("first_name", "") ?: "")
    }

    var profileLastName by remember {
        mutableStateOf(profilePrefs.getString("last_name", "") ?: "")
    }

    var profileEmail by remember {
        mutableStateOf(
            profilePrefs.getString(
                "email",
                ""
            ) ?: ""
        )
    }

    var profileDietaryPreference by remember {
        mutableStateOf(
            profilePrefs.getString("dietary_preference", "N/A") ?: "N/A"
        )
    }

    val recipeViewModel: RecipeViewModel = viewModel(
        factory = RecipeViewModelFactory(database)
    )
    val recipes by recipeViewModel.recipes.collectAsStateWithLifecycle(initialValue = emptyList())
    val ingredientViewModel: IngredientViewModel = viewModel(
        factory = IngredientViewModelFactory(database.ingredientDao(), database.recipeIngredientDao())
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
                        onRecipeClick = { recipe ->
                            selectedRecipe = recipe
                            navController.navigate("recipeview")
                        },
                        mealEntryViewModel = mealEntryViewModel,
                        nutritionalGoalViewModel = nutritionalGoalViewModel,
                        recipeViewModel = recipeViewModel,
                        firstName = profileFirstName,
                    )
                    Destination.RECIPE_LIST -> RecipeListScreen(
                        modifier,
                        onRecipeClick = { recipe ->
                            selectedRecipe = recipe
                            navController.navigate("recipeview")
                        },
                        onOnlineRecipeClick = { mealId ->
                            navController.navigate("onlinerecipeview/$mealId")
                        },
                        onAddRecipeClick = {
                            navController.navigate("addrecipeview")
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
                        recipeViewModel = recipeViewModel,
                        onViewRecipe = { recipeID ->
                            recipes.find { it.recipeID == recipeID }?.let { recipe ->
                                selectedRecipe = recipe
                                navController.navigate("recipeview")
                            }
                        },
                        mealToEditOnOpen = pendingMealEdit,
                        onEditRequestHandled = {
                            pendingMealEdit = null
                        }
                    )
                    Destination.SETTINGS -> SettingsScreen(
                        modifier = modifier,
                        firstName = profileFirstName,
                        lastName = profileLastName,
                        email = profileEmail,
                        dietaryPreference = profileDietaryPreference,
                        darkMode = darkMode,
                        onDarkModeChange = onDarkModeChange,
                        onSaveProfile = { first, last, newEmail, diet ->
                            profileFirstName = first
                            profileLastName = last
                            profileEmail = newEmail
                            profileDietaryPreference = diet

                            profilePrefs.edit()
                                .putString("first_name", first)
                                .putString("last_name", last)
                                .putString("email", newEmail)
                                .putString("dietary_preference", diet)
                                .apply()
                        }
                    )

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
                onEditCollectionClick = { id ->
                    navController.navigate("editcollection/$id")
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

        composable(
            route = "editcollection/{collectionID}",
            arguments = listOf(
                navArgument("collectionID") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val collectionID = backStackEntry.arguments?.getInt("collectionID") ?: 0

            CreateRecipeCollection(
                modifier = modifier,
                collectionID = collectionID,
                onBackClick = {
                    navController.navigateUp()
                },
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
                    mealEntryViewModel = mealEntryViewModel,
                    recipeViewModel = recipeViewModel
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
        // Opens an online recipe using its TheMealDB ID
        composable(
            route = "onlinerecipeview/{mealId}",
            arguments = listOf(
                navArgument("mealId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val mealId = backStackEntry.arguments?.getString("mealId")

            if (mealId != null) {
                OnlineRecipeViewScreen(
                    modifier = modifier,
                    mealId = mealId,
                    recipeViewModel = recipeViewModel,
                    onBackClick = { navController.navigateUp() },
                    onImportClick = {
                        navController.navigate("importrecipeview/$mealId")
                    }
                )
            }
        }
        // Import recipe screen
        composable(
            route = "importrecipeview/{mealId}",
            arguments = listOf(
                navArgument("mealId") { type = NavType.StringType }
            )
        ) { backStackEntry ->

            val mealId = backStackEntry.arguments?.getString("mealId")

            if (mealId != null) {
                RecipeImportScreen(
                    modifier = modifier,
                    mealId = mealId,
                    recipeViewModel = recipeViewModel,
                    onBackClick = { navController.navigateUp() },
                    onSaveSuccess = { savedRecipe ->
                        selectedRecipe = savedRecipe
                        navController.navigate("recipeview") {
                            popUpTo("onlinerecipeview/$mealId") { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    darkMode: Boolean = false,
    onDarkModeChange: (Boolean) -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        // Nav bar for bottom of screen for other screens
        bottomBar = {
            Column {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            if (currentRoute != Destination.DASHBOARD.route) {
                Column {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outline
                    )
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
                                            // Clear back to the Dashboard so back goes Dashboard, then exits
                                            popUpTo(Destination.DASHBOARD.route)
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
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // For the dashboard, the nav bar goes on the left side
            if (currentRoute == Destination.DASHBOARD.route) {
                NavigationRail(
                    modifier = Modifier.width(88.dp),
                    containerColor = MaterialTheme.colorScheme.surface,
                    windowInsets = WindowInsets(0, 0, 0, 0)
                ) {
                    Spacer(modifier = Modifier.height(104.dp))
                    Destination.entries
                        .filter { it != Destination.SETTINGS }
                        .forEach { destination ->
                            NavigationRailItem(
                                selected = currentRoute == destination.route,
                                onClick = {
                                    navController.navigate(destination.route) {
                                        popUpTo(Destination.DASHBOARD.route)
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        destination.icon,
                                        contentDescription = destination.contentDescription,
                                        modifier = Modifier.size(26.dp)
                                    )
                                },
                                label = { Text(destination.label) },
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Settings stays at the bottom of the sidebar
                    NavigationRailItem(
                        selected = currentRoute == Destination.SETTINGS.route,
                        onClick = {
                            navController.navigate(Destination.SETTINGS.route) {
                                popUpTo(Destination.DASHBOARD.route)
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                Destination.SETTINGS.icon,
                                contentDescription = Destination.SETTINGS.contentDescription,
                                modifier = Modifier.size(26.dp)
                            )
                        },
                        label = { Text(Destination.SETTINGS.label) }
                    )

                    // Keep Settings above Android's navigation bar
                    Spacer(
                        modifier = Modifier.windowInsetsBottomHeight(
                            WindowInsets.navigationBars
                        )
                    )

                }

                VerticalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline
                )

            }

            AppNavHost(
                navController = navController,
                startDestination = Destination.DASHBOARD,
                modifier = Modifier.weight(1f),
                darkMode = darkMode,
                onDarkModeChange = onDarkModeChange
            )
        }
    }
}