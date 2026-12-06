package ca.gbc.comp3074.group88.kitchensync.screens

import android.R.attr.text
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier,
    firstName: String,
    lastName: String,
    email: String,
    dietaryPreference: String,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onSaveProfile: (String, String, String, String) -> Unit
) {
    var firstNameInput by remember(firstName) { mutableStateOf(firstName) }
    var lastNameInput by remember(lastName) { mutableStateOf(lastName) }
    var emailInput by remember(email) { mutableStateOf(email) }
    var dietaryInput by remember(dietaryPreference) { mutableStateOf(dietaryPreference) }
    var profileSaved by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val settingsPrefs = remember(context) {
        context.getSharedPreferences(
            "kitchensync_settings",
            android.content.Context.MODE_PRIVATE
        )
    }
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
            OutlinedTextField(
                value = firstNameInput,
                onValueChange = {
                    firstNameInput = it
                    profileSaved = false
                },
                label = { Text("First name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = lastNameInput,
                onValueChange = {
                    lastNameInput = it
                    profileSaved = false
                },
                label = { Text("Last name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = emailInput,
                onValueChange = {
                    emailInput = it
                    profileSaved = false
                },
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))


            val dietaryOptions = listOf(
                "N/A",
                "Keto",
                "Low Sugar",
                "Low Carb",
                "High Protein",
                "Pescatarian",
                "Vegetarian",
                "Vegan",
                "Gluten-Free",
                "Dairy-Free"
            )

            var dietaryExpanded by remember {
                mutableStateOf(false)
            }

            ExposedDropdownMenuBox(
                expanded = dietaryExpanded,
                onExpandedChange = {
                    dietaryExpanded = !dietaryExpanded
                }
            ) {
                OutlinedTextField(
                    value = dietaryInput,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Dietary preference") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = dietaryExpanded
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )

                ExposedDropdownMenu(
                    expanded = dietaryExpanded,
                    onDismissRequest = {
                        dietaryExpanded = false
                    }
                ) {
                    dietaryOptions.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(option)
                            },
                            onClick = {
                                dietaryInput = option
                                profileSaved = false
                                dietaryExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    onSaveProfile(
                        firstNameInput.trim(),
                        lastNameInput.trim(),
                        emailInput.trim(),
                        dietaryInput.trim()
                    )
                    profileSaved = true
                },
                enabled = firstNameInput.isNotBlank() &&
                        emailInput.isNotBlank()
            ) {
                Text("Save Profile")
            }

            if (profileSaved) {
                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Profile saved!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        SettingsSection(title = "Nutrition Goals")
        {
            Text(
                text = "Set only the goals you want to track. Leave any field blank to skip that goal.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            goal?.let { savedGoal ->
                NutritionGoalsEditor(
                    goal = savedGoal,
                    onSave = { goalViewModel.updateGoal(it) }
                )
            }
        }
//        SettingsSection(title = "Notifications")
//        {
//            SettingsToggleRow(label = "Meal reminders", startsOn = true)
//            SettingsToggleRow(label = "Weekly summary", startsOn = false)
//        }
        SettingsSection(title = "App Settings")
        {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Dark mode")

                Switch(
                    checked = darkMode,
                    onCheckedChange = onDarkModeChange
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .background(
                MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(16.dp)
            )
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
    var calories by remember(goal) { mutableStateOf(goal.calories?.toString().orEmpty()) }
    var protein by remember(goal) { mutableStateOf(goal.protein?.toString().orEmpty()) }
    var carbs by remember(goal) { mutableStateOf(goal.carbs?.toString().orEmpty()) }
    var fat by remember(goal) { mutableStateOf(goal.fat?.toString().orEmpty()) }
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

                val invalid =
                    (calories.isNotBlank() && (newCalories == null || newCalories <= 0)) ||
                            (protein.isNotBlank() && (newProtein == null || newProtein <= 0)) ||
                            (carbs.isNotBlank() && (newCarbs == null || newCarbs <= 0)) ||
                            (fat.isNotBlank() && (newFat == null || newFat <= 0))

                if (invalid) {
                    error = "Enter a positive whole number or leave the field blank"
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