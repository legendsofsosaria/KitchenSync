package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.gbc.comp3074.group88.kitchensync.models.MealEntry
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.StatusType
import ca.gbc.comp3074.group88.kitchensync.viewmodels.MealEntryViewModel
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/*
* KNOWN BUG: When swiping up on add/edit meal modal sheet, it can start bouncing repeatedly.
* Possible fix would be to set sheetGesturedEnabled = false but that would prevent user from
* swiping down to close the modal sheet
*/

// TODO: Consider grouping MealEntry cards by mealType.
// Multiple recipes for the same meal type could be displayed
// together while keeping individual edit, delete, and log actions.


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

    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }
    var selectedStatus by remember { mutableStateOf(StatusType.PLANNED) }
    var servingsInput by remember { mutableStateOf("1") }

    // Find Monday of selected week (default: Mon start)
    val weekStart = selectedDate.minusDays(
        (selectedDate.dayOfWeek.value - 1).toLong()
    )

    // Get meals and recipes from Room
    val mealEntries by mealEntryViewModel.mealEntriesByDate
        .collectAsStateWithLifecycle()

    LaunchedEffect(selectedDate) {
        mealEntryViewModel.getMealEntriesByDate(selectedDate)
    }

    val recipes by recipeViewModel.recipes
        .collectAsStateWithLifecycle(initialValue = emptyList())


    // Only display entries for the selected date
    val meals = mealEntries
        .filter { it.date == selectedDate }
        .sortedBy { it.mealType.ordinal }

    var mealToDelete by remember { mutableStateOf<MealEntry?>(null) }
    var mealToEdit by remember { mutableStateOf<MealEntry?>(null) }

    val dateFormatter = DateTimeFormatter.ofPattern("MMM d")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CenterAlignedTopAppBar(
            title = { Text("Meal Planner", maxLines = 1) },
            windowInsets = WindowInsets(0,0,0,0),
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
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

                    val actionWidth = 160.dp
                    val actionWidthPx = with(LocalDensity.current) {
                        actionWidth.toPx()
                    }

                    var offsetX by remember(entry.entryID) {
                        mutableFloatStateOf(0f)
                    }

                    val animatedOffsetX by animateFloatAsState(
                        targetValue = offsetX,
                        label = "Meal card swipe"
                    )

                    // SWIPE ACTIONS BEHIND MEAL CARD (Edit, Delete)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .clip(MaterialTheme.shapes.medium)
                    ) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .width(actionWidth)
                                .fillMaxHeight(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Edit
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.primary,
                                onClick = {
                                    mealToEdit = entry

                                    selectedRecipeID = entry.recipeID
                                    selectedMealType = entry.mealType
                                    selectedStatus = entry.status
                                    servingsInput = entry.servings.toString()
                                    recipeSearch = ""

                                    showAddMealSheet = true
                                }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit meal",
                                        tint = Color.White
                                    )
                                    Text(
                                        "Edit",
                                        color = Color.White
                                    )
                                }
                            }

                            // Delete
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                shape = MaterialTheme.shapes.medium,
                                color = Color(0xFFFFD6E6),
                                onClick = {
                                    mealToDelete = entry
                                }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete meal",
                                        tint = Color(0xFFB83B65)
                                    )
                                    Text(
                                        "Delete",
                                        color = Color(0xFFB83B65)
                                    )
                                }
                            }
                        }

                        // ---------- MEAL CARD ----------
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset {
                                    IntOffset(animatedOffsetX.roundToInt(), 0)
                                }
                                .draggable(
                                    orientation = Orientation.Horizontal,
                                    state = rememberDraggableState { delta ->
                                        offsetX = (offsetX + delta)
                                            .coerceIn(-actionWidthPx, 0f)
                                    },
                                    onDragStopped = {
                                        offsetX = if (offsetX < -actionWidthPx / 2) {
                                            -actionWidthPx
                                        } else {
                                            0f
                                        }
                                    }
                                )
                                .background(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = MaterialTheme.shapes.medium
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Left: meal details
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = entry.mealType.name.lowercase()
                                                .replaceFirstChar { it.uppercase() },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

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

                                            val servingsText = if (entry.servings % 1f == 0f) {
                                                entry.servings.toInt().toString()
                                            } else {
                                                entry.servings.toString()
                                            }

                                            Text(
                                                text = "$servingsText ${if (entry.servings == 1f) "serving" else "servings"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }

                                    // Right: status and checkmark
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val isLogged = entry.status == StatusType.LOGGED

                                        Text(
                                            text = if (isLogged) "Logged" else "Planned",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )

                                        Surface(
                                            modifier = Modifier.size(36.dp),
                                            shape = MaterialTheme.shapes.small,
                                            color = if (isLogged)
                                                MaterialTheme.colorScheme.primary
                                            else
                                                MaterialTheme.colorScheme.onPrimary,
                                            border = BorderStroke(
                                                1.dp,
                                                MaterialTheme.colorScheme.primary
                                            ),
                                            onClick = {
                                                mealEntryViewModel.updateMealEntry(
                                                    entry.copy(
                                                        status = if (isLogged)
                                                            StatusType.PLANNED
                                                        else
                                                            StatusType.LOGGED
                                                    )
                                                )
                                            }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = if (isLogged)
                                                        "Mark as planned"
                                                    else
                                                        "Mark as eaten",
                                                    tint = if (isLogged)
                                                        MaterialTheme.colorScheme.onPrimary
                                                    else
                                                        MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Add meal button
            Button(
                onClick = {
                    mealToEdit = null

                    recipeSearch = ""
                    selectedRecipeID = null
                    selectedMealType = MealType.LUNCH
                    selectedStatus = StatusType.PLANNED
                    servingsInput = "1"

                    showAddMealSheet = true
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = true
            ) {
                Text("Add Meal")
            }

            if (mealToDelete != null) {
                AlertDialog(
                    onDismissRequest = {
                        mealToDelete = null
                    },
                    title = {
                        Text("Delete Meal?")
                    },
                    text = {
                        Text("This will remove the meal from your planner.")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                mealToDelete?.let { entry ->
                                    mealEntryViewModel.deleteMealEntry(entry)
                                }
                                mealToDelete = null
                            }
                        ) {
                            Text(
                                "Delete",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                mealToDelete = null
                            }
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }


    if (showAddMealSheet) {
        // Modal sheet for searching recipes - might be deprecated in the future
        ModalBottomSheet(
            onDismissRequest = {
                showAddMealSheet = false
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = if (mealToEdit == null) "Add Meal" else "Edit Meal",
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

                Text(
                    text = "Meal Type",
                    style = MaterialTheme.typography.titleSmall
                )

                Spacer(modifier = Modifier.height(8.dp))

            // Breakfast, Lunch, Dinner, Snack, Dessert
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MealType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedMealType == type,
                            onClick = { selectedMealType = type },
                            label = {
                                Text(
                                    type.name.lowercase()
                                        .replaceFirstChar { it.uppercase() }
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Servings",
                    style = MaterialTheme.typography.titleSmall
                )

                OutlinedTextField(
                    value = servingsInput,
                    onValueChange = { servingsInput = it },
                    label = { Text("Number of servings") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Status",
                    style = MaterialTheme.typography.titleSmall
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedStatus == StatusType.PLANNED,
                        onClick = { selectedStatus = StatusType.PLANNED },
                        label = { Text("Planned") }
                    )

                    FilterChip(
                        selected = selectedStatus == StatusType.LOGGED,
                        onClick = { selectedStatus = StatusType.LOGGED },
                        label = { Text("Logged") }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                /* TODO: Add success/error handling for meal entry database operations.
                Currently, Add/Edit/Delete operations close their dialogs immediately
                without confirming whether Room operations are successful.
                Implementing onSuccess/onError callbacks in MealEntryViewModel might
                be a good idea in the future.
                 */

                Button(
                    onClick = {
                        val recipeID = selectedRecipeID
                        val servings = servingsInput.toFloatOrNull()

                        if (recipeID != null && servings != null &&
                            servings > 0f && servings.isFinite()
                        ) {
                            if (mealToEdit == null) {
                                // Create a new meal entry
                                val newMealEntry = MealEntry(
                                    userID = 1,
                                    date = selectedDate,
                                    mealType = selectedMealType,
                                    recipeID = recipeID,
                                    servings = servings,
                                    status = selectedStatus
                                )

                                mealEntryViewModel.addMealEntry(newMealEntry)

                            } else {
                                // Update the existing meal entry
                                val updatedMealEntry = mealToEdit!!.copy(
                                    recipeID = recipeID,
                                    mealType = selectedMealType,
                                    servings = servings,
                                    status = selectedStatus
                                )

                                mealEntryViewModel.updateMealEntry(updatedMealEntry)
                            }

                            showAddMealSheet = false
                            mealToEdit = null
                        }
                    },
                    enabled = selectedRecipeID != null &&
                            (servingsInput.toFloatOrNull()?.let {
                                it > 0f && it.isFinite()
                            } == true),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (mealToEdit == null) "Save Meal" else "Save Changes")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}