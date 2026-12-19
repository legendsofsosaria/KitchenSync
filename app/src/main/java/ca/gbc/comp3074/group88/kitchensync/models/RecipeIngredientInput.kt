package ca.gbc.comp3074.group88.kitchensync.models

// Holds temporary ingredient data before saving
data class RecipeIngredientInput(
    val name: String,
    val quantity: Double,
    val unit: String,
    val maxQuantity: Double? = null,
    val sectionName: String? = null
)