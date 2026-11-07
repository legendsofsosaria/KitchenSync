package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase
import ca.gbc.comp3074.group88.kitchensync.nutrition.NutritionTotals
import ca.gbc.comp3074.group88.kitchensync.ui.theme.KitchenSyncTheme
import ca.gbc.comp3074.group88.kitchensync.viewmodelfactories.MealEntryViewModelFactory
import ca.gbc.comp3074.group88.kitchensync.viewmodelfactories.NutritionalGoalViewModelFactory
import ca.gbc.comp3074.group88.kitchensync.viewmodels.MealEntryViewModel
import ca.gbc.comp3074.group88.kitchensync.viewmodels.NutritionalGoalViewModel
import java.time.LocalDate

// Temporary Nutrition Data
val caloriesCurrent = 1750
val caloriesGoal = 2100
val proteinCurrent = 120
val proteinGoal = 230
val carbsCurrent = 100
val carbsGoal = 190
val fatsCurrent = 44
val fatsGoal = 70
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionTrackerScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val mealEntryViewModel: MealEntryViewModel = viewModel(
        factory = MealEntryViewModelFactory(database.mealEntryDao())
    )
    val totals by remember {
        mealEntryViewModel.getLoggedTotalsForDate(LocalDate.now())
    }.collectAsState(initial = NutritionTotals())
    val caloriesCurrent = totals.calories
    val proteinCurrent = totals.protein
    val carbsCurrent = totals.carbs
    val fatsCurrent = totals.fat
    val goalViewModel: NutritionalGoalViewModel = viewModel(
        factory = NutritionalGoalViewModelFactory(database.nutritionalGoalDao())
    )
    val goal by goalViewModel.goals.collectAsState(initial = null)
    val caloriesGoal = goal?.calories ?: 2100
    val proteinGoal = goal?.protein ?: 230
    val carbsGoal = goal?.carbs ?: 190
    val fatsGoal = goal?.fat ?: 70

    Column(
        modifier = modifier.fillMaxSize()
    ) {

        CenterAlignedTopAppBar(
            title = {
                Text("Nutrition Tracker")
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
                .padding(16.dp)
        ) {
            Text(
                text = "Today's Details",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Calories",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "$caloriesCurrent / $caloriesGoal kcal",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                    LinearProgressIndicator(
                        progress = {
                            caloriesCurrent.toFloat() / caloriesGoal
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.tertiary,
                        strokeCap = StrokeCap.Butt,
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Protein",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )


                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "$proteinCurrent / $proteinGoal grams",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                    LinearProgressIndicator(
                        progress = {
                            proteinCurrent.toFloat() / proteinGoal
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.tertiary,
                        strokeCap = StrokeCap.Butt,
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Carbs",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )


                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "$carbsCurrent / $carbsGoal grams",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                    LinearProgressIndicator(
                        progress = {
                            carbsCurrent.toFloat() / carbsGoal
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.tertiary,
                        strokeCap = StrokeCap.Butt,
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Fats",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )


                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "$fatsCurrent / $fatsGoal grams",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                    LinearProgressIndicator(
                        progress = {
                            fatsCurrent.toFloat() / fatsGoal
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.tertiary,
                        strokeCap = StrokeCap.Butt,
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                }
            }
        }
    }
}
// Android Studio preview
@Preview(showBackground = true)
@Composable
fun NutritionTrackerScreenPreview() {
    KitchenSyncTheme {
        NutritionTrackerScreen(
            modifier = Modifier
        )
    }
}