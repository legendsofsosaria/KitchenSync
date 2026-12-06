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
import androidx.compose.ui.graphics.Color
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
    val caloriesGoal = goal?.calories
    val proteinGoal = goal?.protein
    val carbsGoal = goal?.carbs
    val fatsGoal = goal?.fat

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

            // calories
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
                        text = if (caloriesGoal != null && caloriesGoal > 0) {"$caloriesCurrent / $caloriesGoal kcal"}
                                else { "$caloriesCurrent kcal"},
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                    if (caloriesGoal != null && caloriesGoal > 0) {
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
                    } else {
                        Text(
                            text = "No goal set",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // protein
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
                        text = if (proteinGoal != null && proteinGoal > 0) {"$proteinCurrent / $proteinGoal grams"}
                        else { "$proteinCurrent grams"},
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                    if (proteinGoal != null && proteinGoal > 0) {
                        LinearProgressIndicator(
                            progress = {
                                proteinCurrent.toFloat() / proteinGoal
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = Color(0xFFA0DEA3),
                            trackColor = Color(0xFFD6F1D7),
                            strokeCap = StrokeCap.Butt,
                            gapSize = 0.dp,
                            drawStopIndicator = {}
                        )
                    } else {
                        Text(
                            text = "No goal set",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // carbs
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
                        text = if (carbsGoal != null && carbsGoal > 0) {"$carbsCurrent / $carbsGoal grams"}
                        else { "$carbsCurrent grams"},
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                    if (carbsGoal != null && carbsGoal > 0) {
                        LinearProgressIndicator(
                            progress = {
                                carbsCurrent.toFloat() / carbsGoal
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = Color(0xFFFFD488),
                            trackColor = Color(0xFFFFECCC),
                            strokeCap = StrokeCap.Butt,
                            gapSize = 0.dp,
                            drawStopIndicator = {}
                        )
                    } else {
                        Text(
                            text = "No goal set",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // fats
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
                        text = if (fatsGoal != null && fatsGoal > 0) {"$fatsCurrent / $fatsGoal grams"}
                        else { "$fatsCurrent grams"},
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                    if (fatsGoal != null && fatsGoal > 0) {
                        LinearProgressIndicator(
                            progress = {
                                fatsCurrent.toFloat() / fatsGoal
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = Color(0xFFBD8BD8),
                            trackColor = Color(0xFFE3CDEE),
                            strokeCap = StrokeCap.Butt,
                            gapSize = 0.dp,
                            drawStopIndicator = {}
                        )
                    } else {
                        Text(
                            text = "No goal set",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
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