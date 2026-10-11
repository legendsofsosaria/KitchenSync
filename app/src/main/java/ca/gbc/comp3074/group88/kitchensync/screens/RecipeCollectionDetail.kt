package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.material3.Icon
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material.icons.filled.ArrowBack
import ca.gbc.comp3074.group88.kitchensync.ui.theme.KitchenSyncTheme

// Temporary recipe data used for the UI prototype
private data class TempRecipeData(
    val name: String,
    val category: String,
    val cookTime: String,
    val description: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeCollectionDetail(
    collectionName: String,
    onRecipeClick: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {

    // Temp Data
    // TODO: Replace with collection data from local storage in a later sprint
    val recipes = when (collectionName) {
        "Quick Meals" -> listOf(
            TempRecipeData(
                name = "English Breakfast",
                category = "Breakfast",
                cookTime = "30 min",
                description = "A quick and filling breakfast."
            ),
            TempRecipeData(
                name = "Garden Salad",
                category = "Lunch",
                cookTime = "20 min",
                description = "Fresh vegetables with grilled chicken."
            ),
            TempRecipeData(
                name = "Chicken Wrap",
                category = "Lunch",
                cookTime = "15 min",
                description = "A simple chicken wrap for busy days."
            ),
            TempRecipeData(
                name = "Pasta Primavera",
                category = "Dinner",
                cookTime = "25 min",
                description = "Quick pasta with fresh vegetables."
            ),
            TempRecipeData(
                name = "Avocado Toast",
                category = "Breakfast",
                cookTime = "10 min",
                description = "Toast topped with avocado and simple seasoning."
            ),
            TempRecipeData(
                name = "Chicken Quesadilla",
                category = "Lunch",
                cookTime = "20 min",
                description = "A crispy quesadilla filled with chicken and cheese."
            ),
            TempRecipeData(
                name = "Veggie Stir Fry",
                category = "Dinner",
                cookTime = "25 min",
                description = "Mixed vegetables cooked in a quick savoury sauce."
            ),
            TempRecipeData(
                name = "Turkey Sandwich",
                category = "Lunch",
                cookTime = "10 min",
                description = "A simple turkey sandwich with fresh vegetables."
            ),
            TempRecipeData(
                name = "Breakfast Burrito",
                category = "Breakfast",
                cookTime = "20 min",
                description = "Eggs and vegetables wrapped in a warm tortilla."
            ),
            TempRecipeData(
                name = "Chicken Fried Rice",
                category = "Dinner",
                cookTime = "25 min",
                description = "Quick fried rice with chicken and vegetables."
            )
        )

        "Family Favourites" -> listOf(
            TempRecipeData(
                name = "Lechon Kawali Sinigang",
                category = "Dinner",
                cookTime = "50 min",
                description = "A warm and savoury family meal."
            ),
            TempRecipeData(
                name = "Roast Chicken",
                category = "Dinner",
                cookTime = "60 min",
                description = "Classic roasted chicken for the family."
            )
        )

        "Desserts" -> listOf(
            TempRecipeData(
                name = "Cheesecake",
                category = "Dessert",
                cookTime = "1 hr",
                description = "Creamy cheesecake with a biscuit crust."
            ),
            TempRecipeData(
                name = "Brownies",
                category = "Dessert",
                cookTime = "40 min",
                description = "Soft chocolate brownies."
            )
        )

        else -> listOf(
            TempRecipeData(
                name = "Rice Bowl",
                category = "Meal Prep",
                cookTime = "30 min",
                description = "A simple rice bowl for weekly meal prep."
            ),
            TempRecipeData(
                name = "Chicken Salad",
                category = "Meal Prep",
                cookTime = "25 min",
                description = "Chicken and vegetables for an easy lunch."
            )
        )
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(collectionName)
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

            recipes.forEach { recipe ->
                RecipeCard(
                    recipeName = recipe.name,
                    category = recipe.category,
                    cookTime = recipe.cookTime,
                    description = recipe.description,
                    onClick = {
                        onRecipeClick(recipe.name)
                    }
                )
            }
        }
    }
}

@Composable
// reusable ui for displaying saved collections
private fun RecipeCard(
    recipeName: String,
    category: String,
    cookTime: String,
    description: String,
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
        }
    }
}

// Android Studio preview
@Preview(showBackground = true)
@Composable
fun RecipeCollectionDetailPreview() {
    KitchenSyncTheme {
        RecipeCollectionDetail(
            collectionName = "Quick Meals",
            modifier = Modifier
        )
    }
}