package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredientInput
import ca.gbc.comp3074.group88.kitchensync.utils.ImageStorage
import ca.gbc.comp3074.group88.kitchensync.utils.parseIngredientLine
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecipeScreen(
    modifier: Modifier,
    navController: NavController,
    recipeViewModel: RecipeViewModel
) {
    var recipeName by remember { mutableStateOf("") }
    var prepTime by remember { mutableStateOf("") }
    var servings by remember { mutableStateOf("1") }
    var instructions by remember { mutableStateOf("") }
    var ingredients by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }


    var mealType by remember { mutableStateOf("Breakfast") }
    var difficulty by remember { mutableStateOf("None") }
    var mealTypeExpanded by remember { mutableStateOf(false) }
    var difficultyExpanded by remember { mutableStateOf(false) }

    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Added for image handling
    var imageURI by remember { mutableStateOf<String?>(null) }
    var isLoadingImage by remember { mutableStateOf(false) }
    var recipeSaved by remember { mutableStateOf(false) }
    // Always use the latest image URI and save status during cleanup.
    val latestImageURI by rememberUpdatedState(imageURI)
    val latestRecipeSaved by rememberUpdatedState(recipeSaved)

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
                coroutineScope.launch {
                    ImageStorage.deleteImage(context, latestImageURI)
                }
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = {
                Text("Add Recipe")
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
            windowInsets = WindowInsets(0, 0, 0, 0),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        // ---------- Add Recipe form ----------
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Recipe image
            // Tapping the card opens the image picker. Once an image is selected,
            // it displays a preview instead of the placeholder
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
                if (imageURI != null) {
                    AsyncImage(
                        model = imageURI,
                        contentDescription = "Recipe Photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Recipe Photo",
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = if (isLoadingImage) "Loading image..." else "Add Recipe Photo",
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
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Prep Time")

                    OutlinedTextField(
                        value = prepTime,
                        onValueChange = { newValue ->
                            if (newValue.all {
                                    it.isDigit()
                                }) {
                                prepTime = newValue
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Minutes") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text("Servings")

                    OutlinedTextField(
                        value = servings,
                        onValueChange = { newValue ->
                            if (newValue.all {
                                    it.isDigit()
                                }) {
                                servings = newValue
                            }
                        },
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
                    onValueChange = { newValue ->
                        if (newValue.all {
                                it.isDigit()
                            }) {
                            calories = newValue
                        }
                    },
                    label = { Text("Calories (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = protein,
                    onValueChange = { newValue ->
                        if (newValue.all {
                                it.isDigit()
                            }) {
                            protein = newValue
                        }
                    },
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
                    onValueChange = { newValue ->
                        if (newValue.all {
                                it.isDigit()
                            }) {
                            carbs = newValue
                        }
                    },
                    label = { Text("Carbs (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = fat,
                    onValueChange = { newValue ->
                        if (newValue.all {
                                it.isDigit()
                            }) {
                            fat = newValue
                        }
                    },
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
                    } else if (
                        (caloriesValue != null && caloriesValue < 0) ||
                        (proteinValue != null && proteinValue < 0) ||
                        (carbsValue != null && carbsValue < 0) ||
                        (fatValue != null && fatValue < 0)
                    ) {
                        errorMessage = "Please enter valid nutrition values."
                    } else {
                        val ingredientLines = ingredients.lines()
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }

                        val invalidLine = ingredientLines.firstOrNull {
                            parseIngredientLine(it) == null
                        }

                        if (ingredientLines.isEmpty()) {
                            errorMessage = "Please enter at least one ingredient."
                        } else if (invalidLine != null) {
                            errorMessage =
                                "Invalid ingredient line: $invalidLine. Please use a format like '2 eggs' or '1 cup milk'"
                        } else {
                            errorMessage = ""
                            isSaving = true

                            val parsedIngredients = ingredientLines.mapNotNull {
                                parseIngredientLine(it)
                            }

                            val newRecipe = Recipe(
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

                            recipeViewModel.addRecipeWithIngredients(
                                recipe = newRecipe,
                                ingredients = parsedIngredients,
                                onSuccess = {
                                    recipeSaved = true
                                    isSaving = false
                                    navController.navigateUp()
                                },
                                onError = {
                                    isSaving = false
                                    errorMessage = "Failed to save recipe. Please try again."
                                }
                            )
                        }
                    }
                },
                enabled = !isSaving && !isLoadingImage,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isSaving) "Saving..." else "Save Recipe")
            }
        }
    }
}