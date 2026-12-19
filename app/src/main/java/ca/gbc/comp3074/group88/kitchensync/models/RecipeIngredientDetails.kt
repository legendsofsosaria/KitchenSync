package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Embedded

data class RecipeIngredientDetails(
    @Embedded val ingredient: Ingredient,
    val quantity: Double,
    val unit: String?,
    val recipeIngredientID: Int = 0,
    val maxQuantity: Double? = null,
    val sectionName: String? = null,
    val sortOrder: Int = 0
)