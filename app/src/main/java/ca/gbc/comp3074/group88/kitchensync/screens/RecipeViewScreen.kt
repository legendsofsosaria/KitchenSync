
package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import ca.gbc.comp3074.group88.kitchensync.models.Recipe

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeViewScreen(modifier: Modifier,
                     navController: NavController,
                     recipe: Recipe
)
{

    // Temporary ingredient list data
    val sampleIngredients = listOf(
        Ingredient(recipeID = 1, name = "Eggs", quantity = 2f, unit = "pieces"),
        Ingredient(recipeID = 1, name = "Bacon", quantity = 3f, unit = "strips"),
        Ingredient(recipeID = 1, name = "Toast", quantity = 2f, unit = "slices"),

        Ingredient(recipeID = 2, name = "Chicken breast", quantity = 200f, unit = "g"),
        Ingredient(recipeID = 2, name = "Lettuce", quantity = 1f, unit = "cup"),
        Ingredient(recipeID = 2, name = "Tomatoes", quantity = 2f, unit = "pieces")
    )

    val ingredients = sampleIngredients.filter { ingredient ->
        ingredient.recipeID == recipe.recipeID
    }

    Column(modifier = modifier.fillMaxSize()) {

        CenterAlignedTopAppBar(
            title = {
                Text("Recipe Details")
            },
            navigationIcon = {
                IconButton(onClick = { navController.navigateUp()}) {
                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            actions = {
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }

            },
            windowInsets = WindowInsets(0,0,0,0),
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
        ){

            // Recipe information
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ){
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ){
                    Text(
                        recipe.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "${recipe.cookTime} mins | ${recipe.mealType.name.lowercase().replaceFirstChar { it.uppercase() }} | ${recipe.difficulty} | Serves ${recipe.servings}",
                        style = MaterialTheme.typography.bodySmall
                    )

                    // Rating system placeholder
                    Text(
                        "★★★★★",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            //  Nutrition summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ){
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ){
                    Column {
                        Text("${recipe.calories}", fontWeight = FontWeight.Bold)
                        Text("kcal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary)
                    }

                    Column {
                        Text("${recipe.protein}g", fontWeight = FontWeight.Bold)
                        Text("Protein",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary)
                    }

                    Column {
                        Text("${recipe.carbs}g", fontWeight = FontWeight.Bold)
                        Text("Carbs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary)
                    }

                    Column {
                        Text("${recipe.fat}g", fontWeight = FontWeight.Bold)
                        Text("Fat",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }

            //  Tabs -- placeholder for now, not functional yet
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ){
                Text(
                    "Ingredients",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Text("Instructions")
                Text("Notes")
            }

            HorizontalDivider()

            //  Ingredients section
            Text(
                "Ingredients",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            ingredients.forEach { ingredient ->
                // Remove .0 if quantity is whole number
                val amount = if (ingredient.quantity % 1f == 0f) {
                    ingredient.quantity.toInt().toString()
                } else {
                    ingredient.quantity.toString()
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("○  ${ingredient.name}")
                    Text(
                        "$amount ${ingredient.unit}",
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            HorizontalDivider()

            //  "Add to Meal Planner" button, not functional yet
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            ){
                Text("Add to Meal Planner")
            }

            Spacer(modifier = Modifier.padding(8.dp))
        }
    }
}