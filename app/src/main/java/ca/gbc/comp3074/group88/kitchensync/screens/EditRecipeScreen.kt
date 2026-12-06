package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import kotlin.math.roundToInt


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRecipeScreen(
    modifier: Modifier,
    navController: NavController,
    recipeViewModel: RecipeViewModel,
    ingredientViewModel: IngredientViewModel,
    recipe: Recipe
) {
    var recipeName by remember(recipe.recipeID) {
        mutableStateOf(recipe.name)
    }

    var prepTime by remember(recipe.recipeID) {
        mutableStateOf(recipe.cookTime?.toString().orEmpty())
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

    var calories by remember(recipe.recipeID) {
        mutableStateOf(recipe.calories?.toString().orEmpty())
    }

    var protein by remember(recipe.recipeID) {
        mutableStateOf(recipe.protein?.toString().orEmpty())
    }

    var carbs by remember(recipe.recipeID) {
        mutableStateOf(recipe.carbs?.toString().orEmpty())
    }

    var fat by remember(recipe.recipeID) {
        mutableStateOf(recipe.fat?.toString().orEmpty())
    }

    val ingredients = remember(recipe.recipeID) {
        mutableStateListOf<EditableIngredient>()
    }

    var editIngredient by remember { mutableStateOf<Int?>(null) }
    var viewedIngredient by remember { mutableStateOf<Int?>(null) }
    var showIngredientSearch by remember { mutableStateOf(false) }

    var ingredientsLoaded by remember(recipe.recipeID) {
        mutableStateOf(false)
    }

    LaunchedEffect(recipe.recipeID) {
        ingredientsLoaded = false

        val recipeIngredients = ingredientViewModel
            .getIngredientsForRecipe(recipe.recipeID)
            .first()

        ingredients.clear()

        ingredients.addAll(
            recipeIngredients.map { ingredient ->
                val amount = if (ingredient.quantity % 1.0 == 0.0) {
                    ingredient.quantity.toInt().toString()
                } else {
                    ingredient.quantity.toString()
                }

                EditableIngredient(
                    name = ingredient.ingredient.name,
                    measurement = "$amount ${ingredient.unit}".trim(),
                    isManual = true
                )
            }
        )

        ingredientsLoaded = true
    }

    var mealTypeExpanded by remember { mutableStateOf(false) }
    var difficultyExpanded by remember { mutableStateOf(false) }

    var nutritionMode by remember { mutableStateOf("Manual") }

    val totalCalories = ingredients.sumOf {
        if (it.isManual) it.manualCalories.toIntOrNull() ?: 0
        else it.nutrition?.calories ?: 0
    }

    val totalProtein = ingredients.sumOf {
        if (it.isManual) it.manualProtein.toIntOrNull() ?: 0
        else it.nutrition?.protein ?: 0
    }

    val totalCarbs = ingredients.sumOf {
        if (it.isManual) it.manualCarbs.toIntOrNull() ?: 0
        else it.nutrition?.carbs ?: 0
    }

    val totalFat = ingredients.sumOf {
        if (it.isManual) it.manualFat.toIntOrNull() ?: 0
        else it.nutrition?.fat ?: 0
    }

    // Track which nutrients actually have data
    val hasCalories = ingredients.any {
        if (it.isManual) it.manualCalories.isNotBlank()
        else it.nutrition != null
    }

    val hasProtein = ingredients.any {
        if (it.isManual) it.manualProtein.isNotBlank()
        else it.nutrition != null
    }

    val hasCarbs = ingredients.any {
        if (it.isManual) it.manualCarbs.isNotBlank()
        else it.nutrition != null
    }

    val hasFat = ingredients.any {
        if (it.isManual) it.manualFat.isNotBlank()
        else it.nutrition != null
    }

    val missingNutritionCount = ingredients.count {
        if (it.isManual) {
            it.manualCalories.isBlank() ||
                    it.manualProtein.isBlank() ||
                    it.manualCarbs.isBlank() ||
                    it.manualFat.isBlank()
        } else {
            it.nutrition == null
        }
    }

    val servingCount = servings.toIntOrNull()?.takeIf { it > 0 }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }

    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Added for image handling
    var imageURI by remember(recipe.recipeID) {
        mutableStateOf(recipe.imageURI)
    }
    val initialImageURI = remember(recipe.recipeID) {
        recipe.imageURI
    }
    var isLoadingImage by remember { mutableStateOf(false) }
    var recipeSaved by remember { mutableStateOf(false) }

    val latestImageURI by rememberUpdatedState(imageURI)
    val latestRecipeSaved by rememberUpdatedState(recipeSaved)

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { selectedUri ->
            coroutineScope.launch {
                isLoadingImage = true
                errorMessage = ""

                val savedImageURI = ImageStorage.saveImage(context, selectedUri)

                if (savedImageURI != null) {
                    if (
                        latestImageURI != initialImageURI &&
                        !latestImageURI.isNullOrBlank()
                    ) {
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
    DisposableEffect(recipe.recipeID) {
        onDispose {
            if (!latestRecipeSaved) {
                val unusedImage = latestImageURI

                if (
                    unusedImage != initialImageURI &&
                    !unusedImage.isNullOrBlank()
                ) {
                    coroutineScope.launch {
                        ImageStorage.deleteImage(context, unusedImage)
                    }
                }
            }
        }
    }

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
                if (!imageURI.isNullOrBlank()) {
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
                            text = if (isLoadingImage) "Loading image..." else "Edit Recipe Photo",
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

            // Ingredients section
            Text(
                "Ingredients",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )


            ingredients.forEachIndexed { index, ingredient ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = ingredient.name.ifBlank { "New ingredient" },
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    viewedIngredient = index
                                }
                        )

                        Text(
                            text = ingredient.measurement,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clickable { viewedIngredient = index }
                        )

                        IconButton(
                            onClick = {
                                editIngredient =
                                    if (editIngredient == index) null else index
                            }
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit ingredient"
                            )
                        }
                    }

                    if (editIngredient == index) {
                        OutlinedTextField(
                            value = ingredient.name,
                            onValueChange = {
                                ingredients[index] = ingredient.copy(
                                    name = it,
                                    nutrition = null
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Ingredient") },
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = ingredient.measurement,
                            onValueChange = {
                                ingredients[index] = ingredient.copy(
                                    measurement = it,
                                    nutrition = null
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Measurement") },
                            placeholder = { Text("e.g. 2 cups") },
                            singleLine = true
                        )


                        if (ingredient.isManual) {
                            Text(
                                text = "Nutrition for this ingredient (optional)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = "Enter values for the amount listed above. Leave unknown values blank.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = ingredient.manualCalories,
                                    onValueChange = { value ->
                                        if (value.all { it.isDigit() }) {
                                            ingredients[index] = ingredient.copy(
                                                manualCalories = value,
                                                nutrition = null
                                            )
                                        }
                                    },
                                    label = { Text("Calories (kcal)") },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = ingredient.manualProtein,
                                    onValueChange = { value ->
                                        if (value.all { it.isDigit() }) {
                                            ingredients[index] = ingredient.copy(
                                                manualProtein = value,
                                                nutrition = null
                                            )
                                        }
                                    },
                                    label = { Text("Protein (g)") },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = ingredient.manualCarbs,
                                    onValueChange = { value ->
                                        if (value.all { it.isDigit() }) {
                                            ingredients[index] = ingredient.copy(
                                                manualCarbs = value,
                                                nutrition = null
                                            )
                                        }
                                    },
                                    label = { Text("Carbs (g)") },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = ingredient.manualFat,
                                    onValueChange = { value ->
                                        if (value.all { it.isDigit() }) {
                                            ingredients[index] = ingredient.copy(
                                                manualFat = value,
                                                nutrition = null
                                            )
                                        }
                                    },
                                    label = { Text("Fat (g)") },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Row {
                            IconButton(
                                onClick = { editIngredient = null }
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "Done editing ingredient"
                                )
                            }

                            IconButton(
                                onClick = {
                                    ingredients.removeAt(index)
                                    editIngredient = null
                                }
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Remove ingredient"
                                )
                            }
                        }
                    }

                    HorizontalDivider()
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        ingredients.add(EditableIngredient(isManual = true))
                        editIngredient = ingredients.lastIndex
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("Add Manually")
                }

                Button(
                    onClick = { showIngredientSearch = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Search, contentDescription = null)
                    Text("Search Database")
                }
            }

            // Nutrition information
            Text(
                "Nutrition",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("Manual", "Automatic").forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = nutritionMode == mode,
                        onClick = { nutritionMode = mode },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = 2
                        ),
                        icon = {}
                    ) {
                        Text(mode)
                    }
                }
            }

            if (nutritionMode == "Manual") {
                Text(
                    "Enter nutrition values per serving.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it },
                        label = { Text("Calories (kcal)") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it },
                        label = { Text("Protein (g)") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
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
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it },
                        label = { Text("Fat (g)") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Text(
                    "Calculated from database ingredients, per serving.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (missingNutritionCount > 0) {
                    Text(
                        text = "Some manually entered ingredients have missing nutrition values. " +
                                "Only the values provided are included in these calculations, " +
                                "so totals may be incomplete.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                val divisor = servingCount?.toDouble()

                val nutritionValues = listOf(
                    Triple("Calories", totalCalories, hasCalories),
                    Triple("Protein", totalProtein, hasProtein),
                    Triple("Carbs", totalCarbs, hasCarbs),
                    Triple("Fat", totalFat, hasFat)
                )

                nutritionValues.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { (label, total, hasData) ->
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Text(
                                        text = if (hasData && divisor != null) {
                                            val unit = if (label == "Calories") "kcal" else "g"
                                            "${(total.toDouble() / divisor).roundToInt()} $unit"
                                        } else {
                                            "—"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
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

                    val savedCalories = if (nutritionMode == "Automatic") {
                        if (hasCalories && servingCount != null)
                            (totalCalories.toDouble() / servingCount).roundToInt()
                        else null
                    } else caloriesValue

                    val savedProtein = if (nutritionMode == "Automatic") {
                        if (hasProtein && servingCount != null)
                            (totalProtein.toDouble() / servingCount).roundToInt()
                        else null
                    } else proteinValue

                    val savedCarbs = if (nutritionMode == "Automatic") {
                        if (hasCarbs && servingCount != null)
                            (totalCarbs.toDouble() / servingCount).roundToInt()
                        else null
                    } else carbsValue

                    val savedFat = if (nutritionMode == "Automatic") {
                        if (hasFat && servingCount != null)
                            (totalFat.toDouble() / servingCount).roundToInt()
                        else null
                    } else fatValue

                    if (recipeName.isBlank()) {
                        errorMessage = "Please enter a recipe name."
                    } else if (prepTime.isNotBlank() && (timeValue == null || timeValue < 0)) {
                        errorMessage = "Please enter a valid cooking time."
                    } else if (servingsValue == null || servingsValue <= 0) {
                        errorMessage = "Please enter a valid number of servings."
                    } else if (nutritionMode == "Manual" && (
                                (calories.isNotBlank() && (caloriesValue == null || caloriesValue < 0)) ||
                                        (protein.isNotBlank() && (proteinValue == null || proteinValue < 0)) ||
                                        (carbs.isNotBlank() && (carbsValue == null || carbsValue < 0)) ||
                                        (fat.isNotBlank() && (fatValue == null || fatValue < 0))
                                )) {
                        errorMessage = "Please enter valid nutrition values."
                    } else {
                        val parsedIngredients = ingredients.map {
                            parseIngredientLine(
                                "${it.measurement.trim()} ${it.name.trim()}".trim()
                            )
                        }

                        if (ingredients.isEmpty()) {
                            errorMessage = "Please enter at least one ingredient."
                        } else if (ingredients.any { it.name.isBlank() }) {
                            errorMessage = "Please enter an ingredient name."
                        } else if (parsedIngredients.any { it == null }) {
                            errorMessage = "Please enter valid ingredient measurements."
                        } else {
                            errorMessage = ""
                            isSaving = true

                            val validIngredients = parsedIngredients.filterNotNull()

                            val updatedRecipe = recipe.copy(
                                name = recipeName.trim(),
                                imageURI = imageURI,
                                cookTime = timeValue,
                                mealType = MealType.valueOf(mealType.uppercase()),
                                difficulty = difficulty.takeUnless { it == "None" },
                                servings = servingsValue!!,
                                calories = savedCalories,
                                protein = savedProtein,
                                carbs = savedCarbs,
                                fat = savedFat,
                                notes = notes.trim(),
                                instructions = instructions.trim()
                            )

                            recipeViewModel.updateRecipeWithIngredients(
                                recipe = updatedRecipe,
                                ingredients = validIngredients,
                                onSuccess = {
                                    recipeSaved = true

                                   if (
                                       imageURI != initialImageURI &&
                                       !initialImageURI.isNullOrBlank()
                                   ) {
                                       coroutineScope.launch {
                                           ImageStorage.deleteImage(context, initialImageURI)
                                       }
                                   }

                                    isSaving = false
                                    // If Recipe List isn't in the back stack (opened from a collection,
                                    // dashboard or meal planner), go back to where the recipe was opened from
                                    if (!navController.popBackStack("recipelist", false)) {
                                        navController.popBackStack("recipeview", true)
                                    }
                                },
                                onError = {
                                    isSaving = false
                                    errorMessage = "Failed to update recipe. Please try again."
                                }
                            )
                        }
                    }
                },
                enabled = !isSaving && !isLoadingImage && ingredientsLoaded,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isSaving) "Saving..." else "Save Changes")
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
                shape = RoundedCornerShape(28.dp),
                containerColor = Color(0xFFFFF8FA),
                title = {
                    Text("Delete Recipe?")
                },
                text = {
                    Text(
                        "Are you sure you want to delete '${recipe.name}'? " +
                                "This action cannot be undone."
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
                                        ImageStorage.deleteImage(
                                            context,
                                            initialImageURI
                                        )
                                    }

                                    if (!navController.popBackStack("recipelist", false)) {
                                        navController.popBackStack("recipeview", true)
                                    }
                                },
                                onError = {
                                    isDeleting = false
                                    showDeleteDialog = false
                                    errorMessage =
                                        "Failed to delete recipe. Please try again."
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

    viewedIngredient?.let { index ->
        val ingredient = ingredients.getOrNull(index)

        if (ingredient != null) {
            AlertDialog(
                onDismissRequest = {
                    viewedIngredient = null
                },
                shape = RoundedCornerShape(28.dp),
                containerColor = Color(0xFFFFF8FA),
                title = {
                    Text(
                        text = ingredient.name.ifBlank { "Ingredient Details" },
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Measurement: ${ingredient.measurement}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = "Nutrition for this ingredient",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )

                        val nutritionValues = if (ingredient.isManual) {
                            listOf(
                                Triple("Calories", ingredient.manualCalories, "kcal"),
                                Triple("Protein", ingredient.manualProtein, "g"),
                                Triple("Carbs", ingredient.manualCarbs, "g"),
                                Triple("Fat", ingredient.manualFat, "g")
                            )
                        } else {
                            val nutrition = ingredient.nutrition

                            listOf(
                                Triple("Calories", nutrition?.calories?.toString().orEmpty(), "kcal"),
                                Triple("Protein", nutrition?.protein?.toString().orEmpty(), "g"),
                                Triple("Carbs", nutrition?.carbs?.toString().orEmpty(), "g"),
                                Triple("Fat", nutrition?.fat?.toString().orEmpty(), "g")
                            )
                        }


                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                NutritionPreviewCard(
                                    label = "Calories",
                                    value = nutritionValues[0].second
                                        .takeIf { it.isNotBlank() }
                                        ?.let { "$it kcal" } ?: "—",
                                    accent = Color(0xFFE889A9),
                                    modifier = Modifier.weight(1f)
                                )

                                NutritionPreviewCard(
                                    label = "Protein",
                                    value = nutritionValues[1].second
                                        .takeIf { it.isNotBlank() }
                                        ?.let { "$it g" } ?: "—",
                                    accent = Color(0xFF8FD18B),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                NutritionPreviewCard(
                                    label = "Carbs",
                                    value = nutritionValues[2].second
                                        .takeIf { it.isNotBlank() }
                                        ?.let { "$it g" } ?: "—",
                                    accent = Color(0xFFF0C75E),
                                    modifier = Modifier.weight(1f)
                                )

                                NutritionPreviewCard(
                                    label = "Fat",
                                    value = nutritionValues[3].second
                                        .takeIf { it.isNotBlank() }
                                        ?.let { "$it g" } ?: "—",
                                    accent = Color(0xFFB88AD8),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (nutritionValues.any { it.second.isBlank() }) {
                            Text(
                                text = "Some nutrition values are unavailable and are excluded from automatic calculations.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { viewedIngredient = null }
                    ) {
                        Text("Close")
                    }
                }
            )
        }
    }

    if (showIngredientSearch) {
        IngredientSearchDialog(
            onDismiss = {
                showIngredientSearch = false
            },
            onAddIngredient = { name, measurement, nutritionInfo ->
                ingredients.add(
                    EditableIngredient(
                        name = name,
                        measurement = measurement,
                        nutrition = nutritionInfo
                    )
                )
            }
        )
    }
}

@Composable
private fun NutritionPreviewCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2DDE1))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(24.dp)
                    .background(accent, RoundedCornerShape(50))
            )

            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF8E7B84)
                )

                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF3F2B34)
                )
            }
        }
    }
}