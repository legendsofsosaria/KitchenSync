package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meal_entries") // TODO: Needs to have a relationship w/ users
data class MealEntry(
    @PrimaryKey(autoGenerate = true)
    val entryID: Int = 0,
    val userID: Int,
    val date: String,
    val mealType: String,
    val recipeID: Int,
    val servings: Float = 1.0f
)
