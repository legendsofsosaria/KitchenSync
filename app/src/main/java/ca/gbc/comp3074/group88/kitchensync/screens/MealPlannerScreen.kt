package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.gbc.comp3074.group88.kitchensync.viewmodels.MealEntryViewModel
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealPlannerScreen(
    modifier: Modifier,
    mealEntryViewModel: MealEntryViewModel,
    recipeViewModel: RecipeViewModel
)
{
    // Track actual selected date
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }

    var showAddMealSheet by remember { mutableStateOf(false) }
    var recipeSearch by remember { mutableStateOf("") }
    var selectedRecipeID by remember { mutableStateOf<Int?>(null) }

    // Find Monday of selected week (default: Mon start)
    val weekStart = selectedDate.minusDays(
        (selectedDate.dayOfWeek.value - 1).toLong()
    )

    // Get meals and recipes from Room
    val mealEntries by mealEntryViewModel.mealEntriesByDate
        .collectAsStateWithLifecycle()

    val recipes by recipeViewModel.recipes
        .collectAsStateWithLifecycle(initialValue = emptyList())


    // Only display entries for the selected date
    val meals = mealEntries
        .filter { it.date == selectedDate }
        .sortedBy { it.mealType.ordinal }

    val dateFormatter = DateTimeFormatter.ofPattern("MMM d")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    )
    {
        Text(
            text = "Meal Planner",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Previous and next week navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { selectedDate = selectedDate.minusWeeks(1) }
            ) {
                Text("‹")
            }

            Text(
                text = "${weekStart.format(dateFormatter)} - ${
                    weekStart.plusDays(6).format(dateFormatter)
                }",
                style = MaterialTheme.typography.bodyMedium
            )

            TextButton(
                onClick = { selectedDate = LocalDate.now() },
                enabled = selectedDate != LocalDate.now()
            ) {
                Text("Today")
            }

            TextButton(
                onClick = { selectedDate = selectedDate.plusWeeks(1) }
            ) {
                Text("›")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Weekday selector

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            (0L..6L).forEach { offset ->
                val date = weekStart.plusDays(offset)
                val isSelected = date == selectedDate

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.tertiary
                        )
                        .clickable { selectedDate = date }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    Text(
                        text = date.dayOfWeek.name.take(3)
                            .lowercase()
                            .replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected)
                            MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = date.dayOfMonth.toString(),
                        color = if (isSelected)
                            MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Actual meals retrieved from Room
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (meals.isEmpty()) {
                Text(
                    text = "No meals planned for ${selectedDate.format(dateFormatter)}",
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            meals.forEach { entry ->
                val recipe = recipes.find {
                    it.recipeID == entry.recipeID
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .background(MaterialTheme.colorScheme.surface),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = entry.mealType.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = entry.status.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = recipe?.name ?: "Unknown Recipe",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (recipe != null) {
                        Text(
                            text = "${recipe.calories} kcal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "${entry.servings} servings",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Add meal button
        Button(
            onClick = {
                recipeSearch = ""
                selectedRecipeID = null
                showAddMealSheet = true
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = true
        ) {
            Text("Add Meal")
        }
    }

    if (showAddMealSheet) {
        // Modal sheet for searching recipes - might be deprecated in the future
        ModalBottomSheet(
            onDismissRequest = {
                showAddMealSheet = false
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Add Meal",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = recipeSearch,
                    onValueChange = { recipeSearch = it },
                    label = { Text("Search saved recipes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                val filteredRecipes = recipes.filter {
                    it.name.contains(recipeSearch, ignoreCase = true)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (filteredRecipes.isEmpty()) {
                        Text("No matching recipes found.")
                    }

                    filteredRecipes.forEach { recipe ->
                        val isSelected = selectedRecipeID == recipe.recipeID

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedRecipeID = recipe.recipeID
                                },
                            color = if (isSelected)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = recipe.name,
                                    style = MaterialTheme.typography.titleSmall
                                )

                                Text(
                                    text = "${recipe.calories} kcal per serving",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        // to do
                    },
                    enabled = selectedRecipeID != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Continue")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}