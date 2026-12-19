package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ca.gbc.comp3074.group88.kitchensync.models.ImportedRecipe

@Composable
fun RecipeImportPreviewDialog(
    recipes: List<ImportedRecipe>,
    onDismiss: () -> Unit,
    onImport: (List<ImportedRecipe>) -> Unit
) {
    // Select all recipes by default
    var selectedRecipes by remember(recipes) {
        mutableStateOf(recipes.indices.toSet())
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text("Import Recipes")
        },

        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Found ${recipes.size} recipes in the selected file.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Select all checkbox
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = selectedRecipes.size == recipes.size,
                            role = Role.Checkbox,
                            onValueChange = { checked ->
                                selectedRecipes = if (checked) {
                                    recipes.indices.toSet()
                                } else {
                                    emptySet()
                                }
                            }
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = selectedRecipes.size == recipes.size,
                        onCheckedChange = null
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Select All (${selectedRecipes.size}/${recipes.size})",
                        fontWeight = FontWeight.Bold
                    )
                }

                HorizontalDivider()

                // Scrollable recipe list
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                ) {
                    itemsIndexed(recipes) { index, recipe ->

                        val isSelected = index in selectedRecipes

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = isSelected,
                                    role = Role.Checkbox,
                                    onValueChange = { checked ->
                                        selectedRecipes = if (checked) {
                                            selectedRecipes + index
                                        } else {
                                            selectedRecipes - index
                                        }
                                    }
                                )
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = null
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = recipe.name,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                HorizontalDivider()

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Previously imported recipes will be skipped.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },

        confirmButton = {
            Button(
                onClick = {
                    val selected = recipes.filterIndexed { index, _ ->
                        index in selectedRecipes
                    }

                    onImport(selected)
                },
                enabled = selectedRecipes.isNotEmpty()
            ) {
                Text("Import (${selectedRecipes.size})")
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}