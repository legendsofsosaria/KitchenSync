package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ca.gbc.comp3074.group88.kitchensync.data.network.dto.MealIngredientDto
import ca.gbc.comp3074.group88.kitchensync.data.network.mapper.toIngredients
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeImportScreen(
    modifier: Modifier,
    mealId: String,
    recipeViewModel: RecipeViewModel,
    onBackClick: () -> Unit,
    onSaveSuccess: () -> Unit
) {
    val recipe by recipeViewModel.onlineRecipeDetails.collectAsState()
    val isLoading by recipeViewModel.onlineRecipeLoading.collectAsState()
    val error by recipeViewModel.onlineRecipeError.collectAsState()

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
    var recipeName by remember { mutableStateOf("")}

    var ingredients = remember(mealId) {
        mutableStateListOf<MealIngredientDto>()
    }
    var instructions: String? by remember { mutableStateOf("") }
    var editIngredient by remember { mutableStateOf<Int?>(null)}

    // Load recipe details when the screen opens
    LaunchedEffect(mealId) {
        recipeViewModel.loadOnlineRecipeDetails(mealId)
    }

    // Populate the recipe name, ingredients & instructions from the API
    LaunchedEffect(recipe) {
        recipe?.let {
            recipeName = it.name

            ingredients.clear()
            ingredients.addAll(it.toIngredients())
            instructions = it.instructions
        }
    }

    Column(modifier = modifier.fillMaxSize()) {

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
                    Column {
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
                    HorizontalDivider()

                    Text(
                        "Ingredients",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    ingredients.forEachIndexed { index, ingredient ->
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    ingredient.name,
                                    modifier = Modifier.weight(1f)
                                )

                                ingredient.measurement?.let {
                                    Text(
                                        it,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        editIngredient =
                                            if (editIngredient == index) null else index
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit ingredient"
                                    )
                                }
                            }

                            if (editIngredient == index) {
                                OutlinedTextField(
                                    value = ingredient.name,
                                    onValueChange = {
                                        ingredients[index] = ingredient.copy(name = it)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Ingredient") },
                                    singleLine = true
                                )

                                ingredient.measurement?.let {
                                    OutlinedTextField(
                                        value = it,
                                        onValueChange = {
                                            ingredients[index] = ingredient.copy(measurement = it)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Measurement") },
                                        singleLine = true
                                    )
                                }

                                Row {
                                    IconButton(
                                        onClick = { editIngredient = null }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Save ingredient"
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            ingredients.removeAt(index)
                                            editIngredient = null
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Remove ingredient"
                                        )
                                    }
                                }
                            }

                            HorizontalDivider()
                        }
                    }
                    TextButton(
                        onClick = {
                            ingredients.add(MealIngredientDto("", ""))
                            editIngredient = ingredients.lastIndex
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text("Add Ingredient")
                    }
                }

            }
        }
    }
}
