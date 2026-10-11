package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ca.gbc.comp3074.group88.kitchensync.ui.theme.KitchenSyncTheme

// Temporary collection data used for the UI prototype
private data class TempCollectionData(
    val name: String,
    val tag: String,
    val recipeCount: Int,
    val preview: String
)

@OptIn(ExperimentalMaterial3Api::class)
// Recipe collection display with temporary prototype data
@Composable
fun RecipeCollectionScreen(
    modifier: Modifier,
    onCollectionClick: (String) -> Unit,
    onCreateCollectionClick: () -> Unit
) {

    // Temporary Data
    // TODO: Replace with collection data from local storage in a later sprint
    val collections = listOf(
        TempCollectionData(
            name = "Quick Meals",
            tag = "Under 30 min",
            recipeCount = 10,
            preview = "English Breakfast | Garden Salad"
        ),
        TempCollectionData(
            name = "Family Favourites",
            tag = "Family",
            recipeCount = 6,
            preview = "Sinigang | Chicken | Pasta"
        ),
        TempCollectionData(
            name = "Desserts",
            tag = "Sweet",
            recipeCount = 3,
            preview = "Cheesecake | Brownies"
        ),
        TempCollectionData(
            name = "Meal Prep",
            tag = "Weekly Prep",
            recipeCount = 5,
            preview = "Rice Bowl | Chicken Salad"
        ),
        TempCollectionData(
            name = "Breakfast Ideas",
            tag = "Morning",
            recipeCount = 4,
            preview = "Pancakes | Omelette | French Toast"
        ),
        TempCollectionData(
            name = "Healthy Meals",
            tag = "Healthy",
            recipeCount = 5,
            preview = "Grilled Chicken | Salad | Rice Bowl"
        )
    )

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
                actions = {
                    IconButton(
                        onClick = onCreateCollectionClick
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Create Collection"
                        )
                    }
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
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Your Recipe Collections",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                collections.forEach { collection ->
                    CollectionCard(
                        name = collection.name,
                        tag = collection.tag,
                        recipeCount = collection.recipeCount,
                        preview = collection.preview,
                        onClick = {
                            onCollectionClick(collection.name)
                        }
                    )
                }
            }
        }
    }
}

@Composable
// Reusable UI for displaying saved recipe collections
private fun CollectionCard(
    name: String,
    tag: String,
    recipeCount: Int,
    preview: String,
    onClick: () -> Unit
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
            // Image placeholder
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
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = tag,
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
                    color = MaterialTheme.colorScheme.secondary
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