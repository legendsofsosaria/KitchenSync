package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase
import ca.gbc.comp3074.group88.kitchensync.models.RecipeCollection
import ca.gbc.comp3074.group88.kitchensync.ui.theme.KitchenSyncTheme
import ca.gbc.comp3074.group88.kitchensync.viewmodelfactories.RecipeCollectionViewModelFactory
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeCollectionViewModel
import coil.compose.AsyncImage


@OptIn(ExperimentalMaterial3Api::class)
// Recipe collection display with temporary prototype data
@Composable
fun RecipeCollectionScreen(
    modifier: Modifier,
    onCollectionClick: (Int) -> Unit,
    onCreateCollectionClick: () -> Unit
) {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val viewModel: RecipeCollectionViewModel = viewModel(
        factory = RecipeCollectionViewModelFactory(
            database.recipeCollectionDao(),
            database.collectionRecipeDao()
        )
    )
    val collections by viewModel.recipeCollections.collectAsState(initial = emptyList())

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            CenterAlignedTopAppBar(
                title = {
                    Text("Collections")
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )

            // Scrollable collection content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Your Recipe Collections",
                    modifier = Modifier.padding(4.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB85F83)
                )

                collections.forEach { collection ->
                    val recipes by remember(collection.collectionID) {
                        viewModel.getRecipesInCollection(collection.collectionID)
                    }.collectAsState(initial = emptyList())
                    CollectionCard(
                        collection = collection,
                        recipeCount = recipes.size,
                        preview = recipes.take(3).joinToString(" | ") { it.name },
                        onClick = {
                            onCollectionClick(collection.collectionID)
                        }
                    )
                }
            }
        }

        // Main + button
        FloatingActionButton(
            onClick = onCreateCollectionClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Create Collection"
            )
        }
    }
}

@Composable
// Reusable UI for displaying saved recipe collections
private fun CollectionCard(
    collection: RecipeCollection,
    recipeCount: Int,
    preview: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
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
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Collection image
            if (!collection.imageURI.isNullOrBlank()) {
                AsyncImage(
                    model = collection.imageURI,
                    contentDescription = "${collection.name} image",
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

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = collection.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = collection.tag,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "$recipeCount recipes",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Android Studio preview
@Preview(showBackground = true)
@Composable
fun RecipeCollectionScreenPreview() {
    KitchenSyncTheme {
        RecipeCollectionScreen(
            modifier = Modifier,
            onCollectionClick = {},
            onCreateCollectionClick = {}
        )
    }
}