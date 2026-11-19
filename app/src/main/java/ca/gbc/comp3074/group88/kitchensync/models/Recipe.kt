package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class Recipe (
    @PrimaryKey(autoGenerate  = true)
    val recipeID: Int = 0,
    val mealDbID: String? = null,
    val name: String,
    val imageURI: String? = null,
    val cookTime: Int? = null,
    val mealType: MealType,
    val difficulty: String? = null,
    val rating: Int? = null,
    val servings: Int,
    val calories: Int?,
    val protein: Int?,
    val carbs: Int?,
    val fat: Int?,
    val notes: String? = null,
    val instructions: String? = null
)