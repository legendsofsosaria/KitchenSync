package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Menu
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight

@OptIn(ExperimentalMaterial3Api::class) // To allow use of CenterAlignedTopAppBar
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

    var hasSearchedOnline by rememberSaveable { mutableStateOf(false) }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }


    val filteredRecipes = recipes.filter { recipe ->
        val matchesSearch = recipe.name.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "All" ||
                recipe.mealType.name.equals(selectedCategory, ignoreCase = true)

        matchesSearch && matchesCategory
    }


    Column(modifier = modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    "Recipe List",
                    maxLines = 1
                )
            },
            navigationIcon = {
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            actions = {
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Menu",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            windowInsets = WindowInsets(0, 0, 0, 0),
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

                    // TODO: Add more buttons for other categories? Maybe just dessert
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Search") },
                )
                // Added for API search
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            hasSearchedOnline = true
                            recipeViewModel.searchRecipesOnline(searchQuery)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Search Online")
                    }

                    OutlinedButton(
                        onClick = {
                            hasSearchedOnline = false
                            recipeViewModel.clearOnlineSearch()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Clear")
                    }
                }
                if (hasSearchedOnline) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Online Recipe Results",
                            style = MaterialTheme.typography.titleMedium
                        )

                        if (isOnlineSearchLoading) {
                            CircularProgressIndicator()
                        }

                        onlineSearchError?.let { error ->
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (!isOnlineSearchLoading && onlineSearchError == null) {
                            if (onlineRecipes.isEmpty()) {
                                Text("No recipes found.")
                            } else {

                                onlineRecipes.forEach { meal ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = { onOnlineRecipeClick(meal.id) }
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
                                                    .size(96.dp)
                                                    .clip(RoundedCornerShape(8.dp)),
                                                contentScale = ContentScale.Crop
                                            )

                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = meal.name,
                                                    style = MaterialTheme.typography.titleSmall
                                                )

                                                meal.category?.let {
                                                    Text(
                                                        text = it,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                }

                                                meal.cuisine?.let {
                                                    Text(
                                                        text = it,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.secondary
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
                // End API search addition


                // ---------- Recipe list section ----------

                // Recipe list test
                filteredRecipes.forEach { recipe ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        onClick = { onRecipeClick(recipe) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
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

                            // Recipe details
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Row 1 - Title
                                Text(
                                    recipe.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                // Row 2 - Time and meal type
                                Text(
                                    text = buildString {
                                        recipe.cookTime?.let { append("$it mins") }
                                        if (recipe.cookTime != null) append(" · ")
                                        append(
                                            recipe.mealType.name.lowercase()
                                                .replaceFirstChar { it.uppercase() }
                                        )
                                    },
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

                                // Row 4 - Recipe tags
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    recipe.calories?.let {
                                        Text(
                                            "$it kcal",
                                            modifier = Modifier
                                                .background(
                                                    MaterialTheme.colorScheme.tertiaryContainer,
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }

                                    recipe.difficulty?.let {
                                        Text(
                                            it,
                                            modifier = Modifier
                                                .background(
                                                    MaterialTheme.colorScheme.tertiaryContainer,
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }

                                    Text(
                                        "Serves ${recipe.servings}",
                                        modifier = Modifier
                                            .background(
                                                MaterialTheme.colorScheme.tertiaryContainer,
                                                RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
            // Add button, not functional yet but leads to recipe creation screen
            FloatingActionButton(
                onClick = onAddRecipeClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Filled.Add, "Add recipe")
            }
        }

    }
}
