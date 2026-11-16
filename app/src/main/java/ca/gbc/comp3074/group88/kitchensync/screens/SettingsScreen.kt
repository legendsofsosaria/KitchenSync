package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase
import ca.gbc.comp3074.group88.kitchensync.models.NutritionalGoal
import ca.gbc.comp3074.group88.kitchensync.viewmodelfactories.NutritionalGoalViewModelFactory
import ca.gbc.comp3074.group88.kitchensync.viewmodels.NutritionalGoalViewModel

@Composable
fun SettingsScreen(modifier: Modifier) {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val goalViewModel: NutritionalGoalViewModel = viewModel(
        factory = NutritionalGoalViewModelFactory(database.nutritionalGoalDao())
    )
    val goal by goalViewModel.goals.collectAsState(initial = null)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    )
    {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        SettingsSection(title = "Profile")
        {
            SettingsRow(label = "Name", value = "Carrie A")
            SettingsRow(label = "Email", value = "carrie.arevalo@georgebrown.ca")
            SettingsRow(label = "Dietary preference", value = "Low Sugar")
        }
        SettingsSection(title = "Nutrition Goals")
        {
            goal?.let { savedGoal ->
                NutritionGoalsEditor(
                    goal = savedGoal,
                    onSave = { goalViewModel.updateGoal(it) }
                )
            }
        }
        SettingsSection(title = "Notifications")
        {
            SettingsToggleRow(label = "Meal reminders", startsOn = true)
            SettingsToggleRow(label = "Weekly summary", startsOn = false)
        }
        SettingsSection(title = "App Settings")
        {
            SettingsToggleRow(label = "Dark mode", startsOn = false)
            SettingsRow(label = "Units", value = "Metric")
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    )
    {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun SettingsRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    )
    {
        Text(text = label)
        Text(
            text = value,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun SettingsToggleRow(label: String, startsOn: Boolean) {
    var isOn by remember { mutableStateOf(startsOn) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    )
    {
        Text(text = label)
        Switch(
            checked = isOn,
            onCheckedChange = { isOn = it }
        )
    }
}

@Composable
private fun NutritionGoalsEditor(goal: NutritionalGoal, onSave: (NutritionalGoal) -> Unit) {
    var calories by remember(goal) { mutableStateOf(goal.calories.toString()) }
    var protein by remember(goal) { mutableStateOf(goal.protein.toString()) }
    var carbs by remember(goal) { mutableStateOf(goal.carbs.toString()) }
    var fat by remember(goal) { mutableStateOf(goal.fat.toString()) }
    var error by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    NutritionGoalField(
        label = "Daily calories (kcal)",
        value = calories,
        onValueChange = { newValue ->
            if (newValue.all {
                it.isDigit() }) {
                calories = newValue
            } }
    )
    NutritionGoalField(
        label = "Protein (g)",
        value = protein,
        onValueChange = { newValue ->
            if (newValue.all { it.isDigit() }) {
                protein = newValue
            }
        }
    )
    NutritionGoalField(
        label = "Carbs (g)",
        value = carbs,
        onValueChange = { newValue ->
            if (newValue.all {
                    it.isDigit()
                }) {
                carbs = newValue
            }
        }
    )
    NutritionGoalField(
        label = "Fat (g)",
        value = fat,
        onValueChange = { newValue ->
            if (newValue.all {
                    it.isDigit()
                }) {
                fat = newValue
            }
        }
    )
    if (error.isNotEmpty()) {
        Text(
            text = error,
            color = MaterialTheme.colorScheme.error
        )
    }
    if (saved) {
        Text(
            text = "Goals saved",
            color = MaterialTheme.colorScheme.primary
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Button(
        onClick =
            {
                val newCalories = calories.toIntOrNull()
                val newProtein = protein.toIntOrNull()
                val newCarbs = carbs.toIntOrNull()
                val newFat = fat.toIntOrNull()
                if (newCalories == null || newProtein == null || newCarbs == null || newFat == null
                    || newCalories <= 0 || newProtein <= 0 || newCarbs <= 0 || newFat <= 0
                ) {
                    error = "Enter whole numbers above 0"
                    saved = false
                } else {
                    error = ""
                    onSave(
                        goal.copy(
                            calories = newCalories,
                            protein = newProtein,
                            carbs = newCarbs,
                            fat = newFat
                        )
                    )
                    saved = true
                }
            }
    )
    {
        Text("Save goals")
    }
}

@Composable
private fun NutritionGoalField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}