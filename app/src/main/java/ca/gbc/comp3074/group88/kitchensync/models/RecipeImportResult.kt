package ca.gbc.comp3074.group88.kitchensync.models

data class RecipeImportResult(
    val total: Int,
    val imported: Int,
    val skipped: Int,
    val failed: Int,
    val errors: List<String> = emptyList()
)