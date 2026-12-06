
package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import ca.gbc.comp3074.group88.kitchensync.data.network.NutritionRepository
import ca.gbc.comp3074.group88.kitchensync.data.network.NutritionInfo
import ca.gbc.comp3074.group88.kitchensync.data.network.dto.CnfFoodDto
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment

// TODO: Update UI to match online database recipe search

@Composable
fun IngredientSearchDialog(
    onDismiss: () -> Unit,
    onAddIngredient: (String, String, NutritionInfo?) -> Unit
) {
    val context = LocalContext.current
    val repository = remember(context) {
        NutritionRepository(context)
    }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<CnfFoodDto>>(emptyList()) }
    var selectedFood by remember { mutableStateOf<CnfFoodDto?>(null) }

    var quantity by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("g") }

    var nutrition by remember { mutableStateOf<NutritionInfo?>(null) }
    var isSearching by remember { mutableStateOf(false) }
    var isLoadingNutrition by remember { mutableStateOf(false) }

    LaunchedEffect(selectedFood, quantity, unit) {
        nutrition = null

        val food = selectedFood ?: return@LaunchedEffect
        val amount = quantity.toDoubleOrNull() ?: return@LaunchedEffect

        if (amount <= 0.0 || unit.isBlank()) {
            return@LaunchedEffect
        }

        isLoadingNutrition = true

        try {
            delay(350)

            nutrition = repository.getNutrition(
                foodCode = food.foodCode,
                quantity = amount,
                unit = unit.trim()
            )
        } finally {
            isLoadingNutrition = false
        }
    }

    LaunchedEffect(query) {
        selectedFood = null
        nutrition = null
        results = emptyList()

        if (query.isBlank()) {
            isSearching = false
            return@LaunchedEffect
        }

        isSearching = true
        delay(250)

        try {
            results = repository.searchFoods(query)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            results = emptyList()
        } finally {
            isSearching = false
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 650.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Search Ingredients",
                    style = MaterialTheme.typography.titleLarge
                )

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Search food database") },
                    placeholder = { Text("e.g. olive oil") },
                    singleLine = true
                )

                if (selectedFood == null) {
                    if (isSearching) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        results.forEach { food ->
                            Text(
                                text = food.description,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedFood = food
                                        nutrition = null
                                    }
                                    .padding(vertical = 10.dp)
                            )
                            HorizontalDivider()
                        }
                    }

                    if (query.isNotBlank() &&
                        !isSearching &&
                        results.isEmpty()
                    ) {
                        Text(
                            "No matching ingredients found.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        selectedFood!!.description,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = {
                                quantity = it
                                nutrition = null
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("Quantity") },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            ),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = unit,
                            onValueChange = {
                                unit = it
                                nutrition = null
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("Unit") },
                            placeholder = { Text("g, tbsp...") },
                            singleLine = true
                        )
                    }

                    Text(
                        "Supported: g, kg, oz, lb, ml, l, tsp, tbsp, cup",
                        style = MaterialTheme.typography.bodySmall
                    )


                    Text(
                        text = "Nutrition Preview",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (isLoadingNutrition) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (!isLoadingNutrition && nutrition == null) {
                        Text(
                            text = "Nutrition unavailable. You can still add this ingredient.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    nutrition?.let { info ->
                        val nutritionItems = listOf(
                            Triple("Calories", "${info.calories} kcal", Color(0xFFE98EB2)),
                            Triple("Protein", "${info.protein} g", Color(0xFF8FD39A)),
                            Triple("Carbs", "${info.carbs} g", Color(0xFFF4CF69)),
                            Triple("Fat", "${info.fat} g", Color(0xFFBE92DB))
                        )

                        nutritionItems.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { (label, value, accentColor) ->
                                    Card(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            MaterialTheme.colorScheme.outline
                                        ),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ),
                                        elevation = CardDefaults.cardElevation(0.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(4.dp)
                                                    .height(32.dp)
                                                    .background(
                                                        accentColor,
                                                        RoundedCornerShape(4.dp)
                                                    )
                                            )

                                            Column {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = value,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val food = selectedFood ?: return@Button
                            onAddIngredient(
                                food.description,
                                "${quantity.trim()} ${unit.trim()}",
                                nutrition
                            )
                            onDismiss()
                        },
                        enabled = !isLoadingNutrition &&
                                (quantity.toDoubleOrNull() ?: 0.0) > 0.0 &&
                                unit.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Ingredient")
                    }

                    TextButton(
                        onClick = {
                            selectedFood = null
                            nutrition = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Back to results")
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}
