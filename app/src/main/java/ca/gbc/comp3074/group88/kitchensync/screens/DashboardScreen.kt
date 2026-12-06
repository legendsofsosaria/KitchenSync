package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.StatusType
import ca.gbc.comp3074.group88.kitchensync.nutrition.NutritionTotals
import ca.gbc.comp3074.group88.kitchensync.viewmodels.MealEntryViewModel
import ca.gbc.comp3074.group88.kitchensync.viewmodels.NutritionalGoalViewModel
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel
import coil.compose.AsyncImage
import java.time.LocalDate

@Composable
fun DashboardScreen(
    modifier: Modifier,
    onNutritionClick: () -> Unit,
    onMealPlanClick: () -> Unit,
    onRecipeClick: (Recipe) -> Unit,
    mealEntryViewModel: MealEntryViewModel,
    nutritionalGoalViewModel: NutritionalGoalViewModel,
    recipeViewModel: RecipeViewModel,
    firstName: String = ""
)

{
    val today = remember { LocalDate.now() }

    val totals by remember(mealEntryViewModel, today) {
        mealEntryViewModel.getLoggedTotalsForDate(today)
    }.collectAsStateWithLifecycle(
        initialValue = NutritionTotals()
    )

    val goal by nutritionalGoalViewModel.goals
        .collectAsStateWithLifecycle(initialValue = null)

    val caloriesCurrent = totals.calories
    val proteinCurrent = totals.protein
    val carbsCurrent = totals.carbs
    val fatsCurrent = totals.fat


    // Goals now optional, null means no goal was set
    val caloriesGoal = goal?.calories
    val proteinGoal = goal?.protein
    val carbsGoal = goal?.carbs
    val fatsGoal = goal?.fat

    val nutritionTotals by remember(mealEntryViewModel, today) {
        mealEntryViewModel.getLoggedTotalsForDate(today)
    }.collectAsStateWithLifecycle(
        initialValue = null
    )

    // Get meal entries and recipes from Room
    val mealEntries by mealEntryViewModel.mealEntries
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val recipes by recipeViewModel.recipes
        .collectAsStateWithLifecycle(initialValue = emptyList())

    // Show today's planned and logged meals
    val todaysMeals = mealEntries
        .filter { it.date == today }
        .sortedBy { it.mealType.ordinal }

    val mealsByType = todaysMeals.groupBy { it.mealType }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        color = MaterialTheme.colorScheme.background,
    ) {
        // Column for dashboard content
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(top = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row {
                Text(
                    "Kitchen",
                    style=MaterialTheme.typography.headlineMedium,
                    fontWeight= FontWeight.Bold,
                )
                Text(
                    "Sync",
                    style=MaterialTheme.typography.headlineMedium,
                    fontWeight= FontWeight.Bold,
                    color=Color(0xFFFF9ECD)
                )
            }

            Text(
                text = if (firstName.isBlank()) {
                    "Welcome back!"
                } else {
                    "Welcome back, ${firstName.trim()}!"
                },
                modifier = Modifier.padding(top = 8.dp),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
            ){
                Text("Today's Overview",
                    style=MaterialTheme.typography.bodyMedium,
                    color=Color.Gray
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    "See more >",
                    modifier = Modifier.clickable {
                        onNutritionClick()
                    },
                    style=MaterialTheme.typography.bodyMedium,
                    color=Color(0xFFFF9ECD),
                )


            }


            // Row 1 - 'Calories' card, 'Protein' card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(150.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 0.dp
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Column(modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                        ){
                            NutritionCardHeading(
                                title = "Calories",
                                icon = Icons.Default.LocalFireDepartment,
                                backgroundColor = Color(0xFFFCE4EE),
                                iconColor = Color(0xFFD9789C)
                            )

                            Text(
                                "$caloriesCurrent",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            if (caloriesGoal != null && caloriesGoal > 0) {
                                Text(
                                    "/ $caloriesGoal kcal",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )

                                Spacer (modifier = Modifier.height(8.dp))

                                LinearProgressIndicator(
                                    progress = {
                                        if (caloriesGoal > 0)
                                            (caloriesCurrent.toFloat() / caloriesGoal).coerceIn(0f, 1f)
                                        else
                                            0f
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.tertiary,
                                    gapSize = 0.dp,
                                    strokeCap = StrokeCap.Butt,
                                    drawStopIndicator = {}
                                )
                            } else {
                                Text(
                                    "No goal set",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(150.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 0.dp
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Column(modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                        ){
                            NutritionCardHeading(
                                title = "Protein",
                                icon = Icons.Default.FitnessCenter,
                                backgroundColor = Color(0xFFE1F4E4),
                                iconColor = Color(0xFF5EAD79)
                            )

                            Text(
                                "$proteinCurrent g",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            if (proteinGoal != null && proteinGoal > 0) {
                                Text(
                                    "/ $proteinGoal g",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )

                                Spacer (modifier = Modifier.height(8.dp))

                                LinearProgressIndicator(
                                    progress = {
                                        if (proteinGoal > 0)
                                            (proteinCurrent.toFloat() / proteinGoal).coerceIn(0f, 1f)
                                        else
                                            0f
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = Color(0xFFA0DEA3),
                                    trackColor = Color(0xFFD6F1D7),
                                    gapSize = 0.dp,
                                    strokeCap = StrokeCap.Butt,
                                    drawStopIndicator = {}
                                )
                            } else {
                                Text(
                                    "No goal set",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }

                        }
                    }
                }
            }

            // Row 2 - 'Carbs' card, 'Fats' card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(150.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 0.dp
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Column(modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                        ){
                            NutritionCardHeading(
                                title = "Carbs",
                                icon = Icons.Default.Grass,
                                backgroundColor = Color(0xFFFFF0D7),
                                iconColor = Color(0xFFCE9A43)
                            )

                            Text(
                                "$carbsCurrent g",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            if (carbsGoal != null && carbsGoal > 0) {
                                Text(
                                    "/ $carbsGoal g",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )

                                Spacer (modifier = Modifier.height(8.dp))

                                LinearProgressIndicator(
                                    progress = {
                                        if (carbsGoal > 0)
                                            (carbsCurrent.toFloat() / carbsGoal).coerceIn(0f, 1f)
                                        else
                                            0f
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = Color(0xFFFFD488),
                                    trackColor = Color(0xFFFFECCC),
                                    gapSize = 0.dp,
                                    strokeCap = StrokeCap.Butt,
                                    drawStopIndicator = {}
                                )
                            } else {
                                Text(
                                    "No goal set",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }

                        }
                    }

                }
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(150.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 0.dp
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Column(modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                        ) {
                            NutritionCardHeading(
                                title = "Fats",
                                icon = Icons.Default.WaterDrop,
                                backgroundColor = Color(0xFFF0E2F9),
                                iconColor = Color(0xFFA277C7)
                            )

                            Text(
                                "$fatsCurrent g",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )


                            if (fatsGoal != null && fatsGoal > 0) {
                                Text(
                                    "/ $fatsGoal g",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )

                                Spacer (modifier = Modifier.height(8.dp))

                                LinearProgressIndicator(
                                    progress = {
                                        if (fatsGoal > 0)
                                            (fatsCurrent.toFloat() / fatsGoal).coerceIn(0f, 1f)
                                        else
                                            0f
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = Color(0xFFBD8BD8),
                                    trackColor = Color(0xFFE3CDEE),
                                    gapSize = 0.dp,
                                    strokeCap = StrokeCap.Butt,
                                    drawStopIndicator = {}
                                )
                            } else {
                                Text(
                                    "No goal set",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }

                        }
                    }
                }
            }

            // ---------- "Today's Meals" section ----------

            // Section header + "view all" link

            Row(
                modifier = Modifier.fillMaxWidth(),
            ){
                Text(
                    "Today's Meals",
                    style=MaterialTheme.typography.titleLarge,
                    fontWeight= FontWeight.Bold,
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    "View Planner >",
                    modifier = Modifier.clickable {
                        onMealPlanClick()
                    },
                    style=MaterialTheme.typography.bodyMedium,
                    color=Color(0xFFFF9ECD),
                )
            }


            // ---------- Today's logged meals ----------


            // ---------- Today's Meals ----------
            if (todaysMeals.isEmpty()) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(150.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 0.dp
                    )
                ) {
                    Text(
                        text = "No meals planned or logged today.",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                mealsByType.forEach { (mealType, entries) ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outline
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 0.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = mealType.name.lowercase()
                                    .replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFB85F83)
                            )

                            entries.forEach { entry ->
                                val recipe = recipes.find {
                                    it.recipeID == entry.recipeID
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = recipe != null) {
                                            recipe?.let { onRecipeClick(it) }
                                        },
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Recipe image or placeholder
                                    if (!recipe?.imageURI.isNullOrBlank()) {
                                        AsyncImage(
                                            model = recipe?.imageURI,
                                            contentDescription = recipe?.name,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(12.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFFFFE0E8)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Restaurant,
                                                contentDescription = null,
                                                tint = Color(0xFFE68AA5),
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }

                                    // Meal information
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = recipe?.name ?: "Unknown Recipe",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )

                                        val servingsText = if (entry.servings % 1f == 0f) {
                                            entry.servings.toInt().toString()
                                        } else {
                                            entry.servings.toString()
                                        }

                                        val caloriesText = recipe?.calories?.let { calories ->
                                            "${(calories * entry.servings).toInt()} kcal · "
                                        } ?: ""

                                        Text(
                                            text = "$caloriesText$servingsText ${if (entry.servings == 1f) "serving" else "servings"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    // Planned / Logged status
                                    Text(
                                        text = if (entry.status == StatusType.LOGGED)
                                            "Logged"
                                        else
                                            "Planned",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (entry.status == StatusType.LOGGED)
                                            Color(0xFF39875B)
                                        else
                                            Color(0xFFB85F83)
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



@Composable
private fun NutritionCardHeading(
    title: String,
    icon: ImageVector,
    backgroundColor: Color,
    iconColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .background(
                    color = backgroundColor,
                    shape = RoundedCornerShape(50)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(15.dp)
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

