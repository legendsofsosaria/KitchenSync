package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ca.gbc.comp3074.group88.kitchensync.data.network.dto.MealIngredientDto
import ca.gbc.comp3074.group88.kitchensync.data.network.dto.toIngredients
import ca.gbc.comp3074.group88.kitchensync.data.network.dto.toRecipe
import ca.gbc.comp3074.group88.kitchensync.data.network.dto.toRecipeIngredientInput
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel
import coil.compose.AsyncImage
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeImportScreen(
    modifier: Modifier,
    mealId: String,
    recipeViewModel: RecipeViewModel,
    onBackClick: () -> Unit,
    onSaveSuccess: (Recipe) -> Unit
) {
    val recipe by recipeViewModel.onlineRecipeDetails.collectAsState()
    val isLoading by recipeViewModel.onlineRecipeLoading.collectAsState()
    val error by recipeViewModel.onlineRecipeError.collectAsState()

    // Most of these are being re-used from our AddRecipeScreen
    var mealType by remember { mutableStateOf("Breakfast") }
    var mealTypeExpanded by remember { mutableStateOf(false) }
    var difficulty by remember { mutableStateOf("None") }
    var difficultyExpanded by remember { mutableStateOf(false) }

    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    var servings by remember { mutableStateOf("1") }
    var prepTime by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    // Fields coming from the API
    var recipeName by remember { mutableStateOf("")}
    val ingredients = remember(mealId) {
        mutableStateListOf<EditableIngredient>()
    }
    var instructions: String? by remember { mutableStateOf("") }
    var editIngredient by remember { mutableStateOf<Int?>(null)}

    var viewedIngredient by remember { mutableStateOf<Int?>(null) }
    var showIngredientSearch by remember { mutableStateOf(false) }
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

    // For saving and validation
    var errorMessage by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    // Load recipe details when the screen opens
    LaunchedEffect(mealId) {
        recipeViewModel.loadOnlineRecipeDetails(mealId)
    }

    // Populate the recipe name, ingredients & instructions from the API
    LaunchedEffect(recipe) {
        recipe?.let {
            recipeName = it.name

            ingredients.clear()
            ingredients.addAll(
                it.toIngredients().map { ingredient ->
                    EditableIngredient(
                        name = ingredient.name,
                        measurement = ingredient.measurement.orEmpty(),
                        isManual = true
                    )
                }
            )
            instructions = it.instructions
        }
    }

    Column(modifier = modifier.fillMaxSize()) {

        // Pink top bar with Import Recipe
        CenterAlignedTopAppBar(
            title = { Text("Import Recipe") },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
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
        when {
            isLoading -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Text("Loading recipe...")
                }
            }

            error != null -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(error ?: "Unable to load recipe.")
                    Button(onClick = {
                        recipeViewModel.loadOnlineRecipeDetails(mealId)
                    }) {
                        Text("Try Again")
                    }
                }
            }

            recipe == null -> {
                Text(
                    "Recipe import unavailable.",
                    modifier = Modifier.padding(16.dp)
                )
            }

            else -> {
                val meal = recipe!!

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Recipe name, category & cuisine
                            // Recipe image and tag showing that it's imported from MealDB
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    meal.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    listOfNotNull(meal.category, meal.cuisine)
                                        .joinToString(" | "),
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "Imported from MealDB",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            // Currently taking the image from the API
                            // TODO: Provide option to change or remove image
                            AsyncImage(
                                model = meal.imageURI,
                                contentDescription = meal.name,
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                    HorizontalDivider()

                    Text(
                        "Recipe Details",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Recipe Name",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = recipeName,
                        onValueChange = { recipeName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Recipe name") },
                        singleLine = true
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
                            listOf(
                                "Breakfast",
                                "Brunch",
                                "Lunch",
                                "Dinner",
                                "Snack",
                                "Dessert"
                            ).forEach { type ->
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
                    HorizontalDivider()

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
                                text = "Nutrition data isn't provided by TheMealDB. Enter nutrition " +
                                        "values manually or use Search Database to add ingredients " +
                                        "with nutrition information.",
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

                    instructions?.let { it1 ->
                        OutlinedTextField(
                            value = it1,
                            onValueChange = { instructions = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Enter instructions") },
                            minLines = 4
                        )
                    }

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
                    // Display validation or saving errors
                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    // Save imported recipe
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

                            val validIngredients = ingredients.filter {
                                it.name.isNotBlank()
                            }

                            // Validate the input
                            if (recipeName.isBlank()) {
                                errorMessage = "Please enter a recipe name."
                            } else if (prepTime.isNotBlank() &&
                                (timeValue == null || timeValue < 0)
                            ) {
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
                            } else if (ingredients.isEmpty()) {
                                errorMessage = "Please enter at least one ingredient."
                            } else if (ingredients.any { it.name.isBlank() }) {
                                errorMessage = "Please enter a name for every ingredient."
                            } else if (validIngredients.isEmpty()) {
                                errorMessage = "Please enter at least one ingredient."
                            } else {
                                errorMessage = ""
                                isSaving = true

                                // Convert ingredients into the format expected by Room
                                val recipeIngredients = validIngredients.map { ingredient ->
                                    MealIngredientDto(
                                        name = ingredient.name.trim(),
                                        measurement = ingredient.measurement.trim()
                                    ).toRecipeIngredientInput()
                                }

                                // Build the Recipe using the existing mapper
                                val newRecipe = meal.toRecipe(
                                    mealType = MealType.valueOf(mealType.uppercase()),
                                    servings = servingsValue
                                ).copy(
                                    name = recipeName.trim(),
                                    cookTime = timeValue,
                                    difficulty = difficulty.takeUnless { it == "None" },
                                    calories = savedCalories,
                                    protein = savedProtein,
                                    carbs = savedCarbs,
                                    fat = savedFat,
                                    notes = notes.trim().takeIf { it.isNotEmpty() },
                                    instructions = instructions?.trim()?.ifEmpty { null }
                                )

                                // Save recipe and ingredients to Room
                                recipeViewModel.addRecipeWithIngredients(
                                    recipe = newRecipe,
                                    ingredients = recipeIngredients,
                                    onSuccess = { savedRecipe ->
                                        isSaving = false
                                        onSaveSuccess(savedRecipe)
                                    },
                                    onError = { error ->
                                        isSaving = false
                                        errorMessage = if (error.message == "This recipe has already been imported!") {
                                            "You've already imported this recipe."
                                        } else {
                                            "Failed to import recipe. Please try again."
                                        }
                                    }
                                )
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Import Recipe")
                        }
                    }
                }
            }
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