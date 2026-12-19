package ca.gbc.comp3074.group88.kitchensync.models

data class ImportedRecipe(
    val sourceId: String?,
    val name: String,
    val ingredients: List<String>,
    val instructions: String?,
    val notes: String?,
    val recipeYield: String?,
    val prepTime: String?,
    val cookTime: String?,
    val courses: List<String>,
    val categories: List<String>,
    val rating: Int?,
    val source: String?,
    val imagePath: String?
)