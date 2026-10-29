package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipe_collections") // TODO: Need to establish relationship w/ recipes
data class RecipeCollection (
    @PrimaryKey(autoGenerate = true)
    val collectionID: Int = 0,
    val name: String,
    val tags: List<String>, // TODO: Replace with a Room-compatible relationship/junction table
    val recipeIDs: List<Int>) // TODO: Replace with a Room-compatible relationship/junction table