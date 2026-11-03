package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class Recipe (
    @PrimaryKey(autoGenerate  = true) // TODO: Need to establish relationship w/ ingredients
    val recipeID: Int = 0,
    val name: String,
    val imageURI: String,
    val cookTime: Int,
    val mealType: String,
    val difficulty: String,
    val servings: Int,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val notes: String,
    val instructions: String = "")