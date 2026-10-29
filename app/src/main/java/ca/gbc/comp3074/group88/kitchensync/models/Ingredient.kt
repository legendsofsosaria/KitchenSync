package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ingredients") // TODO: Need to establish relationship w/ recipes
data class Ingredient (
    @PrimaryKey(autoGenerate  = true)
    val ingredientID: Int = 0,
    val recipeID: Int,
    val name: String,
    val quantity: Float,
    val unit: String)