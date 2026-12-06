package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.utils.ImageStorage
import ca.gbc.comp3074.group88.kitchensync.utils.parseIngredientLine
import ca.gbc.comp3074.group88.kitchensync.viewmodels.IngredientViewModel
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel
import coil.compose.AsyncImage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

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
        mutableStateOf(recipe.cookTime?.toString() ?: "")
    }

    var servings by remember(recipe.recipeID) {
        mutableStateOf(recipe.servings.toString())
    }

    var instructions by remember(recipe.recipeID) {
        mutableStateOf(recipe.instructions.orEmpty())
    }

    var notes by remember(recipe.recipeID) {
        mutableStateOf(recipe.notes.orEmpty())
    }

    var mealType by remember(recipe.recipeID) {
        mutableStateOf(
            recipe.mealType.name.lowercase()
                .replaceFirstChar { it.uppercase() }
        )
    }

    var difficulty by remember(recipe.recipeID) {
        mutableStateOf(recipe.difficulty ?: "None")
    }

    var mealTypeExpanded by remember { mutableStateOf(false) }
    var difficultyExpanded by remember { mutableStateOf(false) }

    var calories by remember(recipe.recipeID) {
        mutableStateOf(recipe.calories?.toString() ?: "")
    }

    var protein by remember(recipe.recipeID) {
        mutableStateOf(recipe.protein?.toString() ?: "")
    }

    var carbs by remember(recipe.recipeID) {
        mutableStateOf(recipe.carbs?.toString() ?: "")
    }

    var fat by remember(recipe.recipeID) {
        mutableStateOf(recipe.fat?.toString() ?: "")
    }

    var ingredients by remember(recipe.recipeID) {
        mutableStateOf("")
    }

    var ingredientsLoaded by remember(recipe.recipeID) {
        mutableStateOf(false)
    }

    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    // Image handling for edit screen (preserving original image until replacement is saved successfully)
    var imageURI by remember(recipe.recipeID) { mutableStateOf(recipe.imageURI) }
    var imageLoadFailed by remember(imageURI) { mutableStateOf(false) }
    val initialImageURI = remember(recipe.recipeID) {
        recipe.imageURI
    }
    var isLoadingImage by remember { mutableStateOf(false) }
    var recipeSaved by remember { mutableStateOf(false) }
    val latestImageURI by rememberUpdatedState(imageURI)
    val latestRecipeSaved by rememberUpdatedState(recipeSaved)

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Opens android's photo picker and copies the selected image into the apps storage
    // keep the resulting local URI in imageURI
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { selectedUri ->
            coroutineScope.launch {
                isLoadingImage = true
                errorMessage = ""

                val savedImageURI = ImageStorage.saveImage(context, selectedUri)

                if (savedImageURI != null) {
                    // If a temp image was previously picked in this session (and not initial), delete it
                    if (latestImageURI != initialImageURI && !latestImageURI.isNullOrBlank()) {
                        ImageStorage.deleteImage(context, latestImageURI)
                    }
                    imageURI = savedImageURI
                } else {
                    errorMessage = "Failed to save image. Please try again."
                }

                isLoadingImage = false
            }
        }
    }

    // Clean up temporary picked image if user backs out without saving
    DisposableEffect(Unit) {
        onDispose {
            if (!latestRecipeSaved) {
                if (latestImageURI != initialImageURI && !latestImageURI.isNullOrBlank()) {
                    coroutineScope.launch {
                        ImageStorage.deleteImage(context, latestImageURI)
                    }
                }
            }
        }
    }

    // Load existing ingredients once when opening Edit Recipe
    LaunchedEffect(recipe.recipeID) {
        ingredientsLoaded = false

        val recipeIngredients = ingredientViewModel
            .getIngredientsForRecipe(recipe.recipeID)
            .first()

        ingredients = recipeIngredients.joinToString("\n") { ingredient ->
            val amount = if (ingredient.quantity % 1.0 == 0.0) {
                ingredient.quantity.toInt().toString()
            } else {
                ingredient.quantity.toString()
            }

            "$amount ${ingredient.unit} ${ingredient.ingredient.name}"
        }
        ingredientsLoaded = true
    }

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

            // Recipe image picker / preview card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clickable(enabled = !isLoadingImage) {
                        imagePicker.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                if (!imageURI.isNullOrBlank() && !imageLoadFailed) {
                    AsyncImage(
                        model = imageURI,
                        contentDescription = "Recipe Photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        onError = { imageLoadFailed = true }
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Recipe Image",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isLoadingImage) "Loading image..." else "Add Recipe Image",
                            textAlign = TextAlign.Center
                        )
                    }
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
                    listOf("Breakfast", "Brunch", "Lunch", "Dinner", "Snack", "Dessert").forEach { type ->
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
                    listOf("None", "Easy", "Medium", "Hard").forEach { level ->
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
                    } else if (prepTime.isNotBlank() && (timeValue == null || timeValue < 0)) {
                        errorMessage = "Please enter a valid cooking time."
                    } else if (servingsValue == null || servingsValue <= 0) {
                        errorMessage = "Please enter a valid number of servings."
                    } else if(
                        (caloriesValue != null && caloriesValue < 0) ||
                        (proteinValue != null && proteinValue < 0) ||
                        (carbsValue != null && carbsValue < 0) ||
                        (fatValue != null && fatValue < 0)
                    ) {
                        errorMessage = "Please enter valid nutrition values."
                    } else {
                        val ingredientLines = ingredients.lines()
                            .map{ it.trim() }
                            .filter{ it.isNotEmpty() }

                        val invalidLine = ingredientLines.firstOrNull {
                            parseIngredientLine(it) == null
                        }

                        if (ingredientLines.isEmpty()) {
                            errorMessage = "Please enter at least one ingredient."
                        } else if (invalidLine != null) {
                            errorMessage = "Invalid ingredient line: $invalidLine. Please use a format like '2 eggs' or '1 cup milk'"
                        } else {
                            errorMessage = ""
                            isSaving = true

                            val parsedIngredients = ingredientLines.mapNotNull {
                                parseIngredientLine(it)
                            }

                            val updatedRecipe = recipe.copy(
                                name = recipeName.trim(),
                                imageURI = imageURI,
                                cookTime = timeValue,
                                mealType = MealType.valueOf(mealType.uppercase()),
                                difficulty = difficulty.takeUnless { it == "None" },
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
                                    recipeSaved = true
                                    // If a new image was saved and successfully replaced an old image, delete the old image file
                                    if (imageURI != initialImageURI && !initialImageURI.isNullOrBlank()) {
                                        coroutineScope.launch {
                                            ImageStorage.deleteImage(context, initialImageURI)
                                        }
                                    }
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
                enabled = !isSaving && ingredientsLoaded && !isLoadingImage,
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

                                coroutineScope.launch {
                                    ImageStorage.deleteImage(context, initialImageURI)
                                }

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
                    enabled = !isSaving && !isDeleting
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
