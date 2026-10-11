package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.Button
import androidx.compose.runtime.mutableStateMapOf
data class Meal(
    val type: String,
    val name: String,
    val calories: Int
)
private val startingMeals = mapOf(
    "Mon" to listOf(
        Meal("Breakfast", "Oatmeal with berries", 320),
        Meal("Lunch", "Chicken Caesar wrap", 520),
        Meal("Dinner", "Spaghetti bolognese", 650)
    ),
    "Tue" to listOf(
        Meal("Breakfast", "Greek yogurt parfait", 280),
        Meal("Lunch", "Veggie stir fry", 450),
        Meal("Dinner", "Baked salmon with rice", 600)
    ),
    "Wed" to listOf(
        Meal("Breakfast", "Avocado toast", 350),
        Meal("Dinner", "Beef tacos", 580)
    ),
    "Thu" to listOf(
        Meal("Lunch", "Tomato soup and grilled cheese", 480),
        Meal("Dinner", "Chicken curry", 620)
    )
)
@Composable
fun MealPlannerScreen(modifier: Modifier)
{
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    var selectedDay by remember { mutableStateOf("Mon") }
    val mealPlan = remember { mutableStateMapOf<String, List<Meal>>().apply { putAll(startingMeals) } }
    val meals = mealPlan[selectedDay] ?: emptyList()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    )
    {
        Text(
            text = "Meal Planner",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        // Week selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        )
        {
            days.forEach { day ->
                val isSelected = day == selectedDay

                Text(
                    text = day,
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.tertiary
                        )
                        .clickable { selectedDay = day }
                        .padding(vertical = 12.dp),
                    textAlign = TextAlign.Center,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onBackground
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        // Meals for the selected day
        if (meals.isEmpty())
        {
            Text(
                text = "No meals planned for $selectedDay",
                color = MaterialTheme.colorScheme.secondary
            )
        }
        meals.forEach { meal ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            )
            {
                Text(
                    text = meal.type,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = meal.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${meal.calories} kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
        // Add meal button
        Button(
            onClick = {
                mealPlan[selectedDay] = meals + Meal("Snack", "Apple with peanut butter", 200)
            },
            modifier = Modifier.fillMaxWidth()
        )
        {
            Text("Add Meal")
        }
    }
}