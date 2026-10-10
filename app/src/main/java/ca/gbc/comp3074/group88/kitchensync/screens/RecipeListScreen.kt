package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun RecipeListScreen(modifier: Modifier, onRecipeClick: () -> Unit)
{
    // ---------- "Filters" section ----------
    // To be replaced with FilterChip
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Recipes",
            style=MaterialTheme.typography.headlineMedium,
            fontWeight= FontWeight.Bold,
        )

        // Replace with SearchBar
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            state = rememberTextFieldState(),
            lineLimits = TextFieldLineLimits.SingleLine,
            label = { Text("Label") },
        )

        Row {
            Button(onClick = {}) {
                Text(
                    "All",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(onClick = {}) {
                Text(
                    "Breakfast",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(onClick = {}) {
                Text(
                    "Lunch",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(onClick = {}) {
                Text(
                    "Dinner",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(onClick = {}) {
                Text(
                    "Snacks",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }



        // ---------- "Today's Meals" section ----------

        // Section header + "view all" link


        Row(
            modifier = Modifier.fillMaxWidth(),
        ){


            Spacer(modifier = Modifier.weight(1f))

            Text(
                "View All",
                modifier = Modifier.clickable {
                    // onMealPlanClick()
                },
                color=Color(0xFFFF9ECD),
            )
        }


        // Breakfast card
        Card (
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ){
            Box(
                modifier = Modifier.padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Breakfast",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        // Lunch card
        Card (
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ){
            Box(
                modifier = Modifier.padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Lunch",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        // Dinner card
        Card (
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ){
            Box(
                modifier = Modifier.padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Dinner",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        // Snacks card
        Card (
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ){
            Box(
                modifier = Modifier.padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Snacks",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Button(onClick = onRecipeClick) {
            Text("View Recipe")
        }
    }


}
