package ca.gbc.comp3074.group88.kitchensync.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import ca.gbc.comp3074.group88.kitchensync.models.MealEntry
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.StatusType
import ca.gbc.comp3074.group88.kitchensync.utils.shareRecipe
import ca.gbc.comp3074.group88.kitchensync.viewmodels.IngredientViewModel
import ca.gbc.comp3074.group88.kitchensync.viewmodels.MealEntryViewModel
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel
import coil.compose.AsyncImage
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipeViewScreen(
    modifier: Modifier,
    navController: NavController,
    recipe: Recipe,
    ingredientViewModel: IngredientViewModel,
    mealEntryViewModel: MealEntryViewModel,
    recipeViewModel: RecipeViewModel
) {
    // Get ingredients for selected recipe from Room
    val ingredients by ingredientViewModel
        .getIngredientsForRecipe(recipe.recipeID)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    // Get tags for the selected recipe
    val tagFlow = remember(recipe.recipeID, recipeViewModel) {
        recipeViewModel.getTagsForRecipe(recipe.recipeID)
    }

    val tags by tagFlow.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    var selectedTab by remember { mutableStateOf("Ingredients") }
    val context = LocalContext.current
    var showPlannerDialog by remember { mutableStateOf(false) }
    var plannerDate by remember { mutableStateOf(LocalDate.now()) }
    var plannerMealType by remember { mutableStateOf(recipe.mealType) }

    // Added for ratings
    var selectedRating by remember(recipe.recipeID) {
        mutableStateOf(recipe.rating ?: 0)
    }


    Column(modifier = modifier.fillMaxSize()) {

        CenterAlignedTopAppBar(
            title = {
                Text("Recipe Details")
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
                IconButton(onClick = { navController.navigate("editrecipeview") }
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                IconButton(onClick = { shareRecipe(context, recipe, ingredients) }) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }

            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        // ---------- Recipe details ----------
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Recipe information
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
                            recipe.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        // Meal type, difficulty and servings
                        Text(
                            text = listOfNotNull(
                                recipe.mealType.name.lowercase()
                                    .replaceFirstChar { it.uppercase() },

                                recipe.difficulty?.takeIf { it.isNotBlank() },

                                if (recipe.servings > 1 || recipe.importSourceId == null) {
                                    "Serves ${recipe.servings}"
                                } else {
                                    null
                                }
                            ).joinToString(" | "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Recipe yield
                        recipe.recipeYield
                            ?.takeIf { it.isNotBlank() }
                            ?.let { yieldText ->

                                Text(
                                    text = if (yieldText.startsWith("Makes", ignoreCase = true)) {
                                        yieldText
                                    } else {
                                        "Makes $yieldText"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                        // Preparation and cooking times
                        val recipeTimes = listOfNotNull(
                            recipe.prepTime?.let { "Prep $it min" },
                            recipe.cookTime?.let { "Cook $it min" }
                        )

                        if (recipeTimes.isNotEmpty()) {
                            Text(
                                text = recipeTimes.joinToString(" | "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Recipe rating
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(5) { index ->
                                val rating = index + 1

                                IconButton(
                                    onClick = {
                                        selectedRating = rating
                                        recipeViewModel.updateRecipeRating(
                                            recipe.recipeID,
                                            rating
                                        )
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (rating <= selectedRating) {
                                            Icons.Default.Star
                                        } else {
                                            Icons.Default.StarBorder
                                        },
                                        contentDescription = "Rate $rating stars",
                                        tint = if (rating <= selectedRating) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                    // Recipe image
                    if (!recipe.imageURI.isNullOrBlank()) {
                        AsyncImage(
                            model = recipe.imageURI,
                            contentDescription = "${recipe.name} image",
                            modifier = Modifier
                                .size(100.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFE0E8)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = Color(0xFFE68AA5),
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
                // Recipe tags
                if (tags.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 12.dp,
                                end = 12.dp,
                                bottom = 16.dp
                            ),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tags.forEach { tag ->

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = tag.tagName,
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 5.dp
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // Nutrition summary
            val nutritionValues = listOfNotNull(
                recipe.calories?.let { "kcal" to "$it" },
                recipe.protein?.let { "Protein" to "${it}g" },
                recipe.carbs?.let { "Carbs" to "${it}g" },
                recipe.fat?.let { "Fat" to "${it}g" }
            )

            if (nutritionValues.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        nutritionValues.forEach { (label, value) ->

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = value,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }

            //  Recipe details tabs
            SecondaryTabRow(
                selectedTabIndex = when (selectedTab) {
                    "Ingredients" -> 0
                    "Instructions" -> 1
                    "Notes" -> 2
                    else -> 0
                },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary

            ) {
                listOf("Ingredients", "Instructions", "Notes").forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = { Text(tab) }
                    )
                }
            }

            HorizontalDivider()

            //  Ingredients section

            // Display content depending on selected tab
            when (selectedTab) {
                "Ingredients" -> {
                    Text(
                        "Ingredients",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    ingredients.forEachIndexed { index, ingredient ->

                        // Check whether we're entering a new ingredient section
                        val previousSection = ingredients
                            .getOrNull(index - 1)
                            ?.sectionName

                        val currentSection = ingredient.sectionName

                        // Display the section heading once
                        if (!currentSection.isNullOrBlank() &&
                            currentSection != previousSection
                        ) {
                            Text(
                                text = currentSection,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        // Format individual quantities and ranges
                        val quantity = ingredient.quantity
                        val maxQuantity = ingredient.maxQuantity
                        val unit = ingredient.unit.orEmpty()

                        val amount = when {
                            quantity == 0.0 -> unit

                            maxQuantity != null -> {
                                "${formatQuantity(quantity)}–" +
                                        "${formatQuantity(maxQuantity)} $unit"
                            }

                            else -> {
                                "${formatQuantity(quantity)} $unit"
                            }
                        }.trim()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "○  ${ingredient.ingredient.name}",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Text(
                                text = amount,
                                modifier = Modifier.width(88.dp),
                                textAlign = TextAlign.End,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                "Instructions" -> {
                    Text(
                        "Instructions",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    // Each line break = new instruction
                    val steps = recipe.instructions.orEmpty()
                        .lines().filter {
                            it.isNotBlank()
                        }

                    if (steps.isEmpty()) {
                        Text("No instructions added")
                    } else {
                        steps.forEachIndexed { index, step ->
                            Text("${index + 1}. ${step.trim()}")
                        }
                    }
                }

                "Notes" -> {
                    Text(
                        "Notes",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    if (recipe.notes.orEmpty()
                            .isEmpty()
                    ) {
                        Text("No notes added")
                    } else {
                        Text(recipe.notes.orEmpty())
                    }
                }
            }
        }

        // Opens a pop up to add a recipe to the meal planner
        Button(
            onClick = { showPlannerDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text("Add to Meal Planner")
        }

        Spacer(modifier = Modifier.padding(8.dp))
    }
    if (showPlannerDialog) {
        val nextSevenDays = (0..6).map { LocalDate.now().plusDays(it.toLong()) }

        AlertDialog(
            onDismissRequest = { showPlannerDialog = false },
            title = { Text("Add to Meal Planner") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Day", fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        nextSevenDays.forEach { day ->
                            FilterChip(
                                selected = day == plannerDate,
                                onClick = { plannerDate = day },
                                label = {
                                    Text(
                                        if (day == LocalDate.now()) "Today"
                                        else "${
                                            day.dayOfWeek.getDisplayName(
                                                TextStyle.SHORT,
                                                LocalLocale.current.platformLocale
                                            )
                                        } ${day.dayOfMonth}"
                                    )
                                }
                            )
                        }
                    }
                    Text("Meal Type", fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MealType.entries.forEach { type ->
                            FilterChip(
                                selected = type == plannerMealType,
                                onClick = { plannerMealType = type },
                                // Turns BREAKFAST into Breakfast
                                label = {
                                    Text(
                                        type.name.lowercase().replaceFirstChar { it.uppercase() })
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mealEntryViewModel.addMealEntry(
                            MealEntry(
                                userID = 1,
                                date = plannerDate,
                                mealType = plannerMealType,
                                recipeID = recipe.recipeID,
                                servings = 1f,
                                status = StatusType.PLANNED
                            )
                        )
                        showPlannerDialog = false
                        Toast.makeText(context, "Added to meal planner", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPlannerDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
fun formatQuantity(quantity: Double): String {
    if (quantity == 0.0) return "0"

    val whole = quantity.toInt()
    val fraction = quantity - whole

    // Common cooking fractions
    val fractions = listOf(
        1 to 2,
        1 to 3,
        2 to 3,
        1 to 4,
        3 to 4,
        1 to 8,
        3 to 8,
        5 to 8,
        7 to 8,
        1 to 16,
        3 to 16,
        5 to 16,
        7 to 16,
        9 to 16,
        11 to 16,
        13 to 16,
        15 to 16
    )

    val match = fractions.firstOrNull { (numerator, denominator) ->
        kotlin.math.abs(fraction - numerator.toDouble() / denominator) < 0.001
    }

    if (match != null) {
        val (numerator, denominator) = match
        val fractionText = "$numerator/$denominator"

        return if (whole == 0) {
            fractionText
        } else {
            "$whole $fractionText"
        }
    }

    // Fall back to a decimal if it isn't a common fraction
    return quantity.toString().removeSuffix(".0")
}