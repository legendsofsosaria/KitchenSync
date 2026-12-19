package ca.gbc.comp3074.group88.kitchensync.screens

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import ca.gbc.comp3074.group88.kitchensync.utils.HtmlRecipeParser
import ca.gbc.comp3074.group88.kitchensync.utils.RecipeFileReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException
import ca.gbc.comp3074.group88.kitchensync.models.RecipeImportState

@OptIn(ExperimentalMaterial3Api::class,  ExperimentalLayoutApi::class) // To allow use of CenterAlignedTopAppBar
@Composable
fun RecipeListScreen(
    modifier: Modifier,
    onRecipeClick: (Recipe) -> Unit,
    onOnlineRecipeClick: (String) -> Unit,
    onAddRecipeClick: () -> Unit,
    recipeViewModel: RecipeViewModel
) {
    // Get recipes from the database through RecipeViewModel
    val recipes by recipeViewModel.recipes.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    // Get API search results
    val onlineRecipes by recipeViewModel.onlineSearchResults
        .collectAsStateWithLifecycle()

    val isOnlineSearchLoading by recipeViewModel.onlineSearchLoading
        .collectAsStateWithLifecycle()

    val onlineSearchError by recipeViewModel.onlineSearchError
        .collectAsStateWithLifecycle()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var selectedDifficulty by rememberSaveable { mutableStateOf("All") }
    var selectedSort by rememberSaveable { mutableStateOf("Default") }

    var difficultyExpanded by rememberSaveable { mutableStateOf(false) }
    var sortExpanded by rememberSaveable { mutableStateOf(false) }
    var showAddOptions by rememberSaveable { mutableStateOf(false) }
    var showOnlineSearchModal by rememberSaveable { mutableStateOf(false) }
    var onlineModalQuery by rememberSaveable { mutableStateOf("") }
    var hasSearchedInModal by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val importState by recipeViewModel.importState
        .collectAsStateWithLifecycle()

// Launch Android's document picker
    val htmlFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->

        if (uri != null) {
            coroutineScope.launch {
                try {
                    // Read the selected HTML file
                    val html = RecipeFileReader.readHtmlFile(
                        context,
                        uri
                    )

                    // Parse recipes off the main thread
                    val importedRecipes = withContext(Dispatchers.Default) {
                        HtmlRecipeParser.parseRecipes(html)
                    }

                    if (importedRecipes.isEmpty()) {
                        Toast.makeText(
                            context,
                            "No recipes found in the selected file.",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        recipeViewModel.previewImport(importedRecipes)
                    }

                } catch (e: CancellationException) {
                    throw e

                } catch (e: Exception) {
                    Log.e("RecipeImport", "Import failed", e)

                    Toast.makeText(
                        context,
                        "Unable to read recipe file.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    val filteredRecipes = recipes.filter { recipe ->
        val matchesSearch = recipe.name.contains(searchQuery, ignoreCase = true)

        val matchesCategory = selectedCategory == "All" ||
                recipe.mealType.name.equals(selectedCategory, ignoreCase = true)

        val matchesDifficulty = selectedDifficulty == "All" ||
                recipe.difficulty?.equals(selectedDifficulty, ignoreCase = true) == true

        matchesSearch && matchesCategory && matchesDifficulty
    }.let { filtered ->
        when (selectedSort) {
            "Rating: High to Low" ->
                filtered.sortedWith(
                    compareBy<Recipe> { it.rating == null }
                        .thenByDescending { it.rating }
                )

            "Rating: Low to High" ->
                filtered.sortedWith(
                    compareBy<Recipe> { it.rating == null }
                        .thenBy { it.rating }
                )

            "Calories: Low to High" ->
                filtered.sortedWith(
                    compareBy<Recipe> { it.calories == null }
                        .thenBy { it.calories }
                )

            "Calories: High to Low" ->
                filtered.sortedWith(
                    compareBy<Recipe> { it.calories == null }
                        .thenByDescending { it.calories }
                )

            "Time: Shortest First" ->
                filtered.sortedWith(
                    compareBy<Recipe> { it.cookTime == null }
                        .thenBy { it.cookTime }
                )

            "Time: Longest First" ->
                filtered.sortedWith(
                    compareBy<Recipe> { it.cookTime == null }
                        .thenByDescending { it.cookTime }
                )

            else -> filtered
        }
    }

    // Handle recipe import dialogs
    when (val state = importState) {

        RecipeImportState.Idle -> {
            // No dialog displayed
        }

        is RecipeImportState.Preview -> {
            RecipeImportPreviewDialog(
                recipes = state.recipes,

                onDismiss = {
                    recipeViewModel.dismissImport()
                },

                onImport = { selectedRecipes ->
                    recipeViewModel.confirmImport(selectedRecipes)
                }
            )
        }

        is RecipeImportState.Importing -> {
            RecipeImportProgressDialog(
                total = state.total
            )
        }

        is RecipeImportState.Completed -> {
            RecipeImportResultDialog(
                result = state.result,

                onDismiss = {
                    recipeViewModel.dismissImport()
                }
            )
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    "Recipe List",
                    maxLines = 1
                )
            },
            actions = {
                IconButton(
                    onClick = { showFilters = !showFilters }
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = if (showFilters)
                            "Hide filters"
                        else
                            "Show filters",
                        tint = Color.White
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
            )
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (showFilters) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // ALL BUTTON
                        Button(
                            onClick = { selectedCategory = "All" },
                            contentPadding = PaddingValues(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedCategory == "All") MaterialTheme.colorScheme.primary else Color.White,
                                contentColor = if (selectedCategory == "All") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Text(
                                "All",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        // BREAKFAST BUTTON
                        Button(
                            onClick = { selectedCategory = "Breakfast" },
                            contentPadding = PaddingValues(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedCategory == "Breakfast") MaterialTheme.colorScheme.primary else Color.White,
                                contentColor = if (selectedCategory == "Breakfast") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Text(
                                "Breakfast",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }

                        // LUNCH BUTTON
                        Button(
                            onClick = { selectedCategory = "Lunch" },
                            contentPadding = PaddingValues(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedCategory == "Lunch") MaterialTheme.colorScheme.primary else Color.White,
                                contentColor = if (selectedCategory == "Lunch") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Text(
                                "Lunch",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        // DINNER BUTTON
                        Button(
                            onClick = { selectedCategory = "Dinner" },
                            contentPadding = PaddingValues(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedCategory == "Dinner") MaterialTheme.colorScheme.primary else Color.White,
                                contentColor = if (selectedCategory == "Dinner") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Text(
                                "Dinner",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        // SNACKS BUTTON
                        Button(
                            onClick = { selectedCategory = "Snacks" },
                            contentPadding = PaddingValues(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedCategory == "Snacks") MaterialTheme.colorScheme.primary else Color.White,
                                contentColor = if (selectedCategory == "Snacks") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Text(
                                "Snacks",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Difficulty dropdown
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Difficulty",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFB85F83)
                            )

                            Box {
                                OutlinedButton(
                                    onClick = { difficultyExpanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outline
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.White,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                ) {
                                    Text(
                                        text = selectedDifficulty,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(Icons.Default.ArrowDropDown, null)
                                }

                                DropdownMenu(
                                    expanded = difficultyExpanded,
                                    onDismissRequest = { difficultyExpanded = false }
                                ) {
                                    listOf("All", "Easy", "Medium", "Hard").forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option) },
                                            onClick = {
                                                selectedDifficulty = option
                                                difficultyExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Sort dropdown
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sort By",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFB85F83)
                            )

                            Box {
                                OutlinedButton(
                                    onClick = { sortExpanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outline
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.White,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                ) {
                                    Text(
                                        text = selectedSort,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                    Icon(Icons.Default.ArrowDropDown, null)
                                }

                                DropdownMenu(
                                    expanded = sortExpanded,
                                    onDismissRequest = { sortExpanded = false }
                                ) {
                                    listOf(
                                        "Default",
                                        "Rating: High to Low",
                                        "Rating: Low to High",
                                        "Calories: Low to High",
                                        "Calories: High to Low",
                                        "Time: Shortest First",
                                        "Time: Longest First"
                                    ).forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option) },
                                            onClick = {
                                                selectedSort = option
                                                sortExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Reset all filters
                    Text(
                        text = "Reset Filters",
                        modifier = Modifier
                            .align(Alignment.End)
                            .clickable {
                                selectedCategory = "All"
                                selectedDifficulty = "All"
                                selectedSort = "Default"
                            },
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Search saved recipes...") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.outline,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )



                // ---------- Recipe list section ----------
                Text(
                    text = "Your Saved Recipes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB85F83)
                )

                filteredRecipes.forEach { recipe ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        onClick = { onRecipeClick(recipe) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Recipe image
                            if (!recipe.imageURI.isNullOrBlank()) {
                                AsyncImage(
                                    model = recipe.imageURI,
                                    contentDescription = "${recipe.name} image",
                                    modifier = Modifier
                                        .size(88.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(88.dp)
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

                            // Recipe details
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // Row 1 - Title
                                Text(
                                    recipe.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )

                                // Row 2 - Time and meal type
                                val totalTime = (recipe.prepTime ?: 0) +
                                        (recipe.cookTime ?: 0)

                                Text(
                                    text = listOfNotNull(
                                        totalTime.takeIf { it > 0 }?.let {
                                            if (it >= 60) {
                                                val hours = it / 60
                                                val minutes = it % 60

                                                if (minutes == 0) {
                                                    "${hours}h"
                                                } else {
                                                    "${hours}h ${minutes}m"
                                                }
                                            } else {
                                                "$it mins"
                                            }
                                        },

                                        recipe.mealType.name.lowercase()
                                            .replaceFirstChar { it.uppercase() }

                                    ).joinToString(" · "),

                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Row 3 - Rating
                                Row {
                                    repeat(5) { index ->
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = if (index < (recipe.rating ?: 0)) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            }
                                        )
                                    }
                                }

                                // Row 4 - Recipe metadata badges

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Calories - pink
                                    recipe.calories?.let {
                                        Text(
                                            text = "$it kcal",
                                            modifier = Modifier
                                                .background(
                                                    Color(0xFFF8DFEA),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 5.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF383238)
                                        )
                                    }

                                    // Difficulty - green / orange / red
                                    recipe.difficulty?.let { difficulty ->
                                        val level = when (difficulty.trim().lowercase()) {
                                            "easy" -> 1
                                            "medium" -> 2
                                            "hard" -> 3
                                            else -> 0
                                        }

                                        val badgeColor = when (level) {
                                            1 -> Color(0xFFE2F3E6)
                                            2 -> Color(0xFFFFF0D9)
                                            3 -> Color(0xFFFBE2E4)
                                            else -> Color(0xFFF0EDF0)
                                        }

                                        val accentColor = when (level) {
                                            1 -> Color(0xFF39875B)
                                            2 -> Color(0xFFA97632)
                                            3 -> Color(0xFFB64E5D)
                                            else -> Color(0xFF716A70)
                                        }

                                        Row(
                                            modifier = Modifier
                                                .background(
                                                    badgeColor,
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            if (level > 0) {
                                                Row(
                                                    verticalAlignment = Alignment.Bottom,
                                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    listOf(5.dp, 9.dp, 13.dp).forEachIndexed { index, barHeight ->
                                                        Box(
                                                            modifier = Modifier
                                                                .width(3.dp)
                                                                .height(barHeight)
                                                                .background(
                                                                    accentColor.copy(
                                                                        alpha = if (index < level) 1f else 0.25f
                                                                    ),
                                                                    RoundedCornerShape(1.dp)
                                                                )
                                                        )
                                                    }
                                                }
                                            }

                                            Text(
                                                text = difficulty,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accentColor
                                            )
                                        }
                                    }

                                    // Servings - purple
                                    // Yield or servings - purple
                                    val servingLabel = when {
                                        !recipe.recipeYield.isNullOrBlank() -> {
                                            recipe.recipeYield.trim()
                                                .replace(
                                                    Regex("^Makes\\s+", RegexOption.IGNORE_CASE),
                                                    ""
                                                )
                                        }

                                        recipe.servings > 1 ||
                                                recipe.importSourceId == null -> {
                                            "Serves ${recipe.servings}"
                                        }

                                        else -> null
                                    }

                                    servingLabel?.let { label ->
                                        Text(
                                            text = label,
                                            modifier = Modifier
                                                .background(
                                                    Color(0xFFEEE7F8),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(
                                                    horizontal = 8.dp,
                                                    vertical = 5.dp
                                                ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF65517E),
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                    }
                                }

                            }
                        }
                    }
                }
            }


            // ---------- ONLINE RECIPE SEARCH MODAL ----------
            if (showOnlineSearchModal) {
                ModalBottomSheet(
                    onDismissRequest = {
                        showOnlineSearchModal = false
                        recipeViewModel.clearOnlineSearch()
                        hasSearchedInModal = false
                    },
                    containerColor = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Search Online Recipes",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            IconButton(
                                onClick = {
                                    showOnlineSearchModal = false
                                    hasSearchedInModal = false
                                    recipeViewModel.clearOnlineSearch()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close online search"
                                )
                            }
                        }

                        Text(
                            text = "Find recipes from the online database.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = onlineModalQuery,
                            onValueChange = { onlineModalQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text("Search for pasta, breakfast...")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = MaterialTheme.colorScheme.outline,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )


                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    hasSearchedInModal = true
                                    recipeViewModel.searchRecipesOnline(
                                        onlineModalQuery.trim()
                                    )
                                },
                                enabled = onlineModalQuery.isNotBlank() &&
                                        !isOnlineSearchLoading,
                                modifier = Modifier.weight(0.7f),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Search Online")
                            }

                            OutlinedButton(
                                onClick = {
                                    onlineModalQuery = ""
                                    hasSearchedInModal = false
                                    recipeViewModel.clearOnlineSearch()
                                },
                                modifier = Modifier.weight(0.3f),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                Text("Clear")
                            }
                        }

                        if (isOnlineSearchLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // API error
                        onlineSearchError?.let { error ->
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        // Results
                        if (hasSearchedInModal &&
                            !isOnlineSearchLoading &&
                            onlineSearchError == null
                        ) {
                            Text(
                                text = "Search Results",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )

                            if (onlineRecipes.isEmpty()) {
                                Text(
                                    text = "No online recipes found. Try another search!",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 20.dp),
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 420.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(onlineRecipes.size) { index ->
                                        val meal = onlineRecipes[index]

                                        Card(
                                            onClick = {
                                                showOnlineSearchModal = false
                                                onOnlineRecipeClick(meal.id)
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(20.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surface
                                            ),
                                            border = BorderStroke(
                                                1.dp,
                                                MaterialTheme.colorScheme.outline
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                AsyncImage(
                                                    model = meal.imageURI,
                                                    contentDescription = meal.name,
                                                    modifier = Modifier
                                                        .size(80.dp)
                                                        .clip(RoundedCornerShape(14.dp)),
                                                    contentScale = ContentScale.Crop
                                                )

                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = meal.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.SemiBold
                                                    )

                                                    meal.category?.let {
                                                        Text(
                                                            text = it,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }

                                                    meal.cuisine?.let {
                                                        Text(
                                                            text = it,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                }
            }

            // Expandable Add Recipe button
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                if (showAddOptions) {

                    // Import from HTML
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Import from HTML",
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(
                                    horizontal = 12.dp,
                                    vertical = 8.dp
                                ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )

                        FloatingActionButton(
                            onClick = {
                                showAddOptions = false

                                htmlFilePicker.launch(
                                    arrayOf(
                                        "text/html",
                                        "application/xhtml+xml",
                                        "text/plain",
                                        "application/octet-stream"
                                    )
                                )
                            },
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.primary
                        ) {
                            Icon(
                                imageVector = Icons.Default.UploadFile,
                                contentDescription = "Import from HTML"
                            )
                        }
                    }

                    // Search Online Database
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Search Online Database",
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )

                        FloatingActionButton(
                            onClick = {
                                showAddOptions = false
                                showOnlineSearchModal = true
                            },
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.primary
                        ) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = "Search Online Database"
                            )
                        }
                    }

                    // Add Recipe Manually
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Add Recipe Manually",
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )

                        FloatingActionButton(
                            onClick = {
                                showAddOptions = false
                                onAddRecipeClick()
                            },
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.primary
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Add Recipe Manually"
                            )
                        }
                    }
                }

                // Main + button
                FloatingActionButton(
                    onClick = { showAddOptions = !showAddOptions },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ) {
                    Icon(
                        imageVector = if (showAddOptions)
                            Icons.Default.Close
                        else
                            Icons.Default.Add,
                        contentDescription = if (showAddOptions)
                            "Close add options"
                        else
                            "Add recipe"
                    )
                }
            }
        }

    }
}
