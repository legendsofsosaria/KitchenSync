package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.viewmodelfactories.RecipeCollectionViewModelFactory
import ca.gbc.comp3074.group88.kitchensync.viewmodelfactories.RecipeViewModelFactory
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeCollectionViewModel
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeCollectionDetail(
    collectionID: Int,
    onRecipeClick: (Recipe) -> Unit = {},
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val viewModel: RecipeCollectionViewModel = viewModel(
        factory = RecipeCollectionViewModelFactory(
            database.recipeCollectionDao(),
            database.collectionRecipeDao()
        )
    )

    val collection by remember(collectionID) {
        viewModel.getRecipeCollectionByID(collectionID)
    }.collectAsState(initial = null)

    val recipes by remember(collectionID) {
        viewModel.getRecipesInCollection(collectionID)
    }.collectAsState(initial = emptyList())

    val recipeViewModel: RecipeViewModel = viewModel(
        factory = RecipeViewModelFactory(database)
    )
    val allRecipes by recipeViewModel.recipes.collectAsState(initial = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(collection?.name ?: "Collection")
            },
            navigationIcon = {
                IconButton(
                    onClick = onBackClick
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },

            actions = {
                IconButton(onClick = { showAddDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Recipes",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }

                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Collection",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },

            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Recipes",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (recipes.isEmpty()) {
                Text(
                    text = "No recipes in this collection yet",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            recipes.forEach { recipe ->
                RecipeCard(
                    recipeName = recipe.name,
                    category = recipe.mealType.name.lowercase().replaceFirstChar { it.uppercase() },
                    cookTime = "${recipe.cookTime} min",
                    description = recipe.notes.orEmpty(),
                    onClick = {
                        onRecipeClick(recipe)
                    },
                    onRemoveClick = {
                        viewModel.removeRecipeFromCollection(collectionID, recipe.recipeID)
                    }
                )
            }
        }
    }

    if (showAddDialog) {
        val recipesToAdd = allRecipes.filter { recipe ->
            recipes.none { it.recipeID == recipe.recipeID }
        }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Recipes") },
            text = {
                if (recipesToAdd.isEmpty()) {
                    Text("All your recipes are already in this collection")
                } else {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 400.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        recipesToAdd.forEach { recipe ->

                            Text(
                                text = recipe.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.addRecipeToCollection(collectionID, recipe.recipeID)
                                    }
                                    .padding(vertical = 12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Done")
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Collection?") },
            text = {
                Text("This deletes \"${collection?.name}\". The recipes in it won't be deleted.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        collection?.let { viewModel.deleteRecipeCollection(it) }
                        showDeleteDialog = false
                        onBackClick()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun RecipeCard(
    recipeName: String,
    category: String,
    cookTime: String,
    description: String,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // image placeholder
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.tertiary)
            )

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = recipeName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = category,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = cookTime,
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(onClick = onRemoveClick) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove from collection",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}