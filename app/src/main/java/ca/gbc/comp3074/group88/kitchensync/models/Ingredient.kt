package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.PrimaryKey

// Removed foreign key relationship with Recipe table
// Using a many-to-many relationship w/ junction table RecipeIngredient
@Entity(tableName = "ingredients")
data class Ingredient(
    @PrimaryKey(autoGenerate = true)
    val ingredientID: Int = 0,
    val name: String,
    val caloriesPerServing: Double?,
    val proteinPerServing: Double?,
    val carbsPerServing: Double?,
    val fatPerServing: Double?
)