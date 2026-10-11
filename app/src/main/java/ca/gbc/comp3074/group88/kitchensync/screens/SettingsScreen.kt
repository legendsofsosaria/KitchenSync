package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Switch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
@Composable
fun SettingsScreen(modifier: Modifier)
{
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
            SettingsRow(label = "Name", value = "Mathieu Masaro")
            SettingsRow(label = "Email", value = "MattyM@protonmail.com")
            SettingsRow(label = "Dietary preference", value = "Gluten Free")
        }
        SettingsSection(title = "Nutrition Goals")
        {
            SettingsRow(label = "Daily calories", value = "2000 kcal")
            SettingsRow(label = "Protein", value = "120 g")
            SettingsRow(label = "Carbs", value = "250 g")
            SettingsRow(label = "Fat", value = "70 g")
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
private fun SettingsSection(title: String, content: @Composable () -> Unit)
{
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
private fun SettingsRow(label: String, value: String)
{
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
private fun SettingsToggleRow(label: String, startsOn: Boolean)
{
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