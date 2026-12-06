package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.gbc.comp3074.group88.kitchensync.data.network.dto.toIngredients
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineRecipeViewScreen(
    modifier: Modifier,
    mealId: String,
    recipeViewModel: RecipeViewModel,
    onBackClick: () -> Unit,
    onImportClick: () -> Unit
) {
    val recipe by recipeViewModel.onlineRecipeDetails.collectAsStateWithLifecycle()
    val isLoading by recipeViewModel.onlineRecipeLoading.collectAsStateWithLifecycle()
    val error by recipeViewModel.onlineRecipeError.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf("Ingredients") }

    LaunchedEffect(mealId) {
        recipeViewModel.loadOnlineRecipeDetails(mealId)
    }

    Column(modifier = modifier.fillMaxSize()) {

        CenterAlignedTopAppBar(
            title = { Text("Recipe Details") },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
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

        when {
            isLoading -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Text("Loading recipe...")
                }
            }

            error != null -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(error ?: "Unable to load recipe.")
                    Button(onClick = {
                        recipeViewModel.loadOnlineRecipeDetails(mealId)
                    }) {
                        Text("Try Again")
                    }
                }
            }

            recipe == null -> {
                Text(
                    "Recipe details unavailable.",
                    modifier = Modifier.padding(16.dp)
                )
            }

            else -> {
                val meal = recipe!!

                val ingredients = meal.toIngredients()

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal=10.dp, vertical=16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    meal.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    listOfNotNull(meal.category, meal.cuisine)
                                        .joinToString(" | "),
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Text(
                                    "Imported from MealDB",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
//                                // Rating system placeholder
//                                Text(
//                                    "★★★★★",
//                                    color = MaterialTheme.colorScheme.primary
//                                )
                            }
                            AsyncImage(
                                model = meal.imageURI,
                                contentDescription = meal.name,
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    SecondaryTabRow(
                        selectedTabIndex = if (selectedTab == "Ingredients") 0 else 1,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        listOf("Ingredients", "Instructions").forEachIndexed { index, tab ->
                            Tab(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                text = { Text(tab) }
                            )
                        }
                    }

                    HorizontalDivider()

                    when (selectedTab) {
                        "Ingredients" -> {
                            Text(
                                "Ingredients",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            if (ingredients.isEmpty()) {
                                Text("No ingredients listed.")
                            } else {
                                ingredients.forEach { (ingredient, measure) ->
                                    // Same ingredient layout as Recipe View so both screens match
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = "○  ${ingredient!!.trim()}",
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.bodyMedium
                                        )

                                        Text(
                                            text = measure?.trim().orEmpty(),
                                            modifier = Modifier.width(72.dp),
                                            textAlign = TextAlign.End,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }

                        "Instructions" -> {
                            Text(
                                "Instructions",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            val steps = meal.instructions.orEmpty()
                                .lines()
                                .filter { it.isNotBlank() }

                            if (steps.isEmpty()) {
                                Text("No instructions available.")
                            } else {
                                steps.forEachIndexed { index, step ->
                                    Text("${index + 1}. ${step.trim()}")
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onImportClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text("Import Recipe")
                }

                Spacer(modifier = Modifier.padding(8.dp))
            }
        }
    }
}
