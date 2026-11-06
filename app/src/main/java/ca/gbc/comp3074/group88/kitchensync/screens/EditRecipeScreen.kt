
package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.viewmodels.IngredientViewModel
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRecipeScreen(
    modifier: Modifier,
    navController: NavController,
    recipeViewModel: RecipeViewModel,
    ingredientViewModel: IngredientViewModel,
    recipe: Recipe
)
{
    // Prefill fields with the selected recipe's information
    var recipeName by remember(recipe.recipeID) {
        mutableStateOf(recipe.name)
    }

    var prepTime by remember(recipe.recipeID) {
        mutableStateOf(recipe.cookTime.toString())
    }

    var servings by remember(recipe.recipeID) {
        mutableStateOf(recipe.servings.toString())
    }

    var instructions by remember(recipe.recipeID) {
        mutableStateOf(recipe.instructions)
    }

    var notes by remember(recipe.recipeID) {
        mutableStateOf(recipe.notes)
    }


    var mealType by remember(recipe.recipeID) {
        mutableStateOf(
            recipe.mealType.name.lowercase()
                .replaceFirstChar { it.uppercase() }
        )
    }

    var difficulty by remember(recipe.recipeID) {
        mutableStateOf(recipe.difficulty)
    }


    var mealTypeExpanded by remember { mutableStateOf(false) }
    var difficultyExpanded by remember { mutableStateOf(false) }

    var calories by remember(recipe.recipeID) {
        mutableStateOf(recipe.calories.toString())
    }

    var protein by remember(recipe.recipeID) {
        mutableStateOf(recipe.protein.toString())
    }

    var carbs by remember(recipe.recipeID) {
        mutableStateOf(recipe.carbs.toString())
    }

    var fat by remember(recipe.recipeID) {
        mutableStateOf(recipe.fat.toString())
    }

    var ingredients by remember(recipe.recipeID) {
        mutableStateOf("")
    }

    // Load ingredients for the selected recipe
    val recipeIngredients by ingredientViewModel.ingredientsByRecipeID
        .collectAsStateWithLifecycle()

    var ingredientsLoaded by remember(recipe.recipeID) {
        mutableStateOf(false)
    }

    // Load existing ingredients once when opening Edit Recipe
    LaunchedEffect(recipe.recipeID) {
        ingredientsLoaded = false

        val recipeIngredients = ingredientViewModel
            .getIngredientsForRecipe(recipe.recipeID)
            .first()

        ingredients = recipeIngredients.joinToString("\n") { ingredient ->
            val amount = if (ingredient.quantity % 1f == 0f) {
                ingredient.quantity.toInt().toString()
            } else {
                ingredient.quantity.toString()
            }

            "$amount ${ingredient.unit} ${ingredient.name}"
        }
        ingredientsLoaded = true
    }

    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = {
                Text("Edit Recipe")
            },
            navigationIcon = {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = { showDeleteDialog = true },
                    enabled = !isSaving && !isDeleting
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Recipe",
                        tint = MaterialTheme.colorScheme.onPrimary

                    )
                }
            },
            windowInsets = WindowInsets(0,0,0,0),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        // ---------- Edit Recipe form ----------
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Image placeholder - no image uploading yet
            Card(
                modifier = Modifier.fillMaxWidth().height(140.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ){
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "Recipe Photo",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text("Add Recipe Photo")
                }
            }

            // Recipe name
            Text(
                "Recipe Name",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = recipeName,
                onValueChange = { recipeName = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Enter recipe name") }
            )


            // Meal type dropdown
            Text(
                "Meal Type",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            ExposedDropdownMenuBox(
                expanded = mealTypeExpanded,
                onExpandedChange = { mealTypeExpanded = it }
            ) {
                OutlinedTextField(
                    value = mealType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select meal type") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = mealTypeExpanded
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = mealTypeExpanded,
                    onDismissRequest = { mealTypeExpanded = false }
                ) {
                    listOf("Breakfast", "Lunch", "Dinner", "Snack", "Dessert").forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                mealType = type
                                mealTypeExpanded = false
                            }
                        )
                    }
                }
            }


            // Difficulty dropdown
            Text(
                "Difficulty",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            ExposedDropdownMenuBox(
                expanded = difficultyExpanded,
                onExpandedChange = { difficultyExpanded = it }
            ) {
                OutlinedTextField(
                    value = difficulty,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select difficulty") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = difficultyExpanded
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = difficultyExpanded,
                    onDismissRequest = { difficultyExpanded = false }
                ) {
                    listOf("Easy", "Medium", "Hard").forEach { level ->
                        DropdownMenuItem(
                            text = { Text(level) },
                            onClick = {
                                difficulty = level
                                difficultyExpanded = false
                            }
                        )
                    }
                }
            }


            // Prep time and servings row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ){
                Column(
                    modifier = Modifier.weight(1f)
                ){
                    Text("Prep Time")

                    OutlinedTextField(
                        value = prepTime,
                        onValueChange = { prepTime = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Minutes") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                Column(modifier = Modifier.weight(1f)){
                    Text("Servings")

                    OutlinedTextField(
                        value = servings,
                        onValueChange = { servings = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }


            // Nutrition information
            Text(
                "Nutrition",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it },
                    label = { Text("Calories (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = protein,
                    onValueChange = { protein = it },
                    label = { Text("Protein (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = carbs,
                    onValueChange = { carbs = it },
                    label = { Text("Carbs (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = fat,
                    onValueChange = { fat = it },
                    label = { Text("Fat (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            // Ingredients section
            Text(
                "Ingredients",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = ingredients,
                onValueChange = { ingredients = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Enter ingredients") },
                placeholder = { Text("2 eggs\n1 cup milk") },
                minLines = 4
            )

            // Instructions section
            Text(
                "Instructions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = instructions,
                onValueChange = { instructions = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Enter instructions") },
                minLines = 4
            )

            // Notes
            Text(
                "Notes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Additional notes") },
                minLines = 3
            )

            // Display confirmation or saving errors
            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Save recipe to Room database
            Button(
                onClick = {
                    val timeValue = prepTime.toIntOrNull()
                    val servingsValue = servings.toIntOrNull()
                    val caloriesValue = calories.toIntOrNull()
                    val proteinValue = protein.toIntOrNull()
                    val carbsValue = carbs.toIntOrNull()
                    val fatValue = fat.toIntOrNull()

                    if (recipeName.isBlank()) {
                        errorMessage = "Please enter a recipe name."
                    } else if (timeValue == null || timeValue < 0) {
                        errorMessage = "Please enter a valid cooking time."
                    } else if (servingsValue == null || servingsValue <= 0) {
                        errorMessage = "Please enter a valid number of servings."
                    } else if (
                        // Nutrition values cannot be null for now, future change?
                        caloriesValue == null || caloriesValue < 0 ||
                        proteinValue == null || proteinValue < 0 ||
                        carbsValue == null || carbsValue < 0 ||
                        fatValue == null || fatValue < 0
                    ) {
                        errorMessage = "Please enter valid nutrition values."
                    } else {
                        val ingredientLines = ingredients.lines()
                            .map{ it.trim() }
                            .filter{ it.isNotEmpty() }

                        val invalidLine = ingredientLines.firstOrNull {
                            parseIngredientLine(it) == null
                        }

                        if (invalidLine != null) {
                            errorMessage = "Invalid ingredient line: $invalidLine. Please use a format like '2 eggs' or '1 cup milk'"
                        } else {
                            errorMessage = ""
                            isSaving = true

                            val parsedIngredients = ingredientLines.mapNotNull {
                                parseIngredientLine(it)
                            }

                            val updatedRecipe = recipe.copy(
                                name = recipeName.trim(),
                                imageURI = "",
                                cookTime = timeValue,
                                mealType = MealType.valueOf(mealType.uppercase()),
                                difficulty = difficulty,
                                servings = servingsValue,
                                calories = caloriesValue,
                                protein = proteinValue,
                                carbs = carbsValue,
                                fat = fatValue,
                                notes = notes.trim(),
                                instructions = instructions.trim()
                            )

                            recipeViewModel.updateRecipeWithIngredients(
                                recipe = updatedRecipe,
                                ingredients = parsedIngredients,
                                onSuccess = {
                                    isSaving = false
                                    navController.popBackStack("recipelist", false)
                                },
                                onError = {
                                    isSaving = false
                                    errorMessage = "Failed to update recipe. Please try again."
                                }
                            )
                        }
                    }
                },
                enabled = !isSaving && ingredientsLoaded,
                modifier = Modifier.fillMaxWidth()
            ){
                Text(if (isSaving) "Saving..." else "Save Changes")
            }
        }
    }
    
    // Confirmation popup before deleting the recipe
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isDeleting) {
                    showDeleteDialog = false
                }
            },
            title = {
                Text("Delete Recipe?")
            },
            text = {
                Text(
                    "Are you sure you want to delete '${recipe.name}'? This action cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isDeleting = true

                        recipeViewModel.deleteRecipeWithIngredients(
                            recipe = recipe,
                            onSuccess = {
                                isDeleting = false
                                showDeleteDialog = false

                                // Return to Recipe List
                                navController.popBackStack("recipelist", false)
                            },
                            onError = {
                                isDeleting = false
                                showDeleteDialog = false
                                errorMessage = "Failed to delete recipe. Please try again."
                            }
                        )
                    },
                    enabled = !isDeleting
                ) {
                    Text(
                        if (isDeleting) "Deleting..." else "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false },
                    enabled = !isDeleting
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

/*
    TODO: Ingredient input is currently limited to numeric quantities and common units. Unrecognized units default to "piece"
     Expand parsing in future implementation to support fractions, additional units, and inputs like "salt to taste"
 */

private fun parseIngredientLine(line: String): Ingredient? {
    val parts = line.trim().split(Regex("\\s+"))

    // First part of ingredient input must be a positive quantity (1 <--- egg)
    val quantity = parts.firstOrNull()?.toFloatOrNull()
        ?: return null

    if (quantity <= 0f || !quantity.isFinite() || parts.size < 2) {
        return null
    }

    // Common measurement units
    val units = setOf(
        "cup", "cups",
        "tbsp", "tsp",
        "g", "kg",
        "ml", "l",
        "piece", "pieces",
        "slice", "slices"
    )

    val hasUnit = parts[1].lowercase() in units

    val unit = if (hasUnit) parts[1] else "piece"
    val name = parts.drop(if (hasUnit) 2 else 1)
        .joinToString(" ")

    if (name.isBlank()) return null

    return Ingredient(
        recipeID = 0, // temporary
        name = name,
        quantity = quantity,
        unit = unit
    )

}