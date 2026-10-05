package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun RecipeCollectionScreen(modifier: Modifier, onRecipeClick: () -> Unit)
{
    Button(onClick = onRecipeClick) {
        Text("View Collection")
    }
}