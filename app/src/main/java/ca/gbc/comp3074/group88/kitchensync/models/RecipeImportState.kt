package ca.gbc.comp3074.group88.kitchensync.models

sealed interface RecipeImportState {

    data object Idle : RecipeImportState

    data class Preview(
        val recipes: List<ImportedRecipe>
    ) : RecipeImportState

    data class Importing(
        val total: Int
    ) : RecipeImportState

    data class Completed(
        val result: RecipeImportResult
    ) : RecipeImportState
}