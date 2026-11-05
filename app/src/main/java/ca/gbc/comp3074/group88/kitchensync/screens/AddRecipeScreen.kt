
package ca.gbc.comp3074.group88.kitchensync.screens

import android.R.attr.description
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

import ca.gbc.comp3074.group88.kitchensync.models.Ingredient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecipeScreen(
    modifier: Modifier,
    navController: NavController
)
{
    var recipeName by remember { mutableStateOf("") }
    var prepTime by remember { mutableStateOf("") }
    var servings by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    val ingredients = remember { mutableStateListOf<Ingredient>() }
    var notes by remember { mutableStateOf("") }


    Column(modifier = modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = {
                Text("Add Recipe")
            },
            navigationIcon = {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            windowInsets = WindowInsets(0,0,0,0),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        // ---------- Add Recipe form ----------
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Image placeholder - no image uploading yet
            Card(
                modifier = Modifier.fillMaxWidth().height(140.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ){
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "Recipe Photo",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text("Add Recipe Photo")
                }
            }

            // Recipe name
            Text(
                "Recipe Name",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = recipeName,
                onValueChange = { recipeName = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Enter recipe name") }
            )

            // Prep time and servings row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ){
                Column(
                    modifier = Modifier.weight(1f)
                ){
                    Text("Prep Time")

                    OutlinedTextField(
                        value = prepTime,
                        onValueChange = { prepTime = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Minutes") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                Column(modifier = Modifier.weight(1f)){
                    Text("Servings")

                    OutlinedTextField(
                        value = servings,
                        onValueChange = { servings = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }

            // Ingredients section
            Text(
                "Ingredients",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Enter ingredients") },
                minLines = 4
            )

            // Instructions section
            Text(
                "Instructions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = instructions,
                onValueChange = { instructions = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Enter instructions") },
                minLines = 4
            )

            // Notes
            Text(
                "Notes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Additional notes") },
                minLines = 3
            )

            // Save recipe button - prototype only!
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            ){
                Text("Save Recipe")
            }
        }
    }
}
