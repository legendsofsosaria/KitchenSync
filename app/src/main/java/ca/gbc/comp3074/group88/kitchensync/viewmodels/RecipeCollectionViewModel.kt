package ca.gbc.comp3074.group88.kitchensync.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.gbc.comp3074.group88.kitchensync.data.dao.CollectionRecipeDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeCollectionDAO
import ca.gbc.comp3074.group88.kitchensync.models.CollectionRecipe
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeCollection
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

// This view model handles both recipe collections and collection recipes.
// Recipe collections are the container, whereas collection recipes are the recipes inside those containers.
class RecipeCollectionViewModel(
    private val recipeCollectionDao: RecipeCollectionDAO,
    private val collectionRecipeDao: CollectionRecipeDAO
) : ViewModel() {
    val recipeCollections: Flow<List<RecipeCollection>> =
        recipeCollectionDao.getAllRecipeCollections()
    private val searchText = MutableStateFlow("")

    // Adds a recipe collection
    fun addRecipeCollection(
        recipeCollection: RecipeCollection,
        onSuccess: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                recipeCollectionDao.insertCollection(recipeCollection)
                onSuccess()
            } catch (e: Exception) {
                onError(e)
            }
        }
    }

    // Updates a recipe collection
    fun updateRecipeCollection(
        collectionID: Int,
        name: String,
        tag: String?,
        imageURI: String?,
        onSuccess: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                recipeCollectionDao.updateRecipeCollection(
                    collectionID,
                    name,
                    tag,
                    imageURI
                )
                onSuccess()
            } catch (e: Exception) {
                onError(e)
            }
        }
    }

    // Delete a recipe collection
    fun deleteRecipeCollection(recipeCollection: RecipeCollection) {
        viewModelScope.launch {
            recipeCollectionDao.deleteRecipeCollection(recipeCollection)
        }
    }

    // Search recipe collections by name, or show all recipe collections if query is blank
    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults: Flow<List<RecipeCollection>> =
        searchText.flatMapLatest { query ->

            if (query.isBlank()) {
                recipeCollectionDao.getAllRecipeCollections()
            } else {
                recipeCollectionDao.getRecipeCollectionByName(query)
            }
        }

    fun searchRecipeCollections(query: String) {
        searchText.value = query
    }

    // adds a recipe to a collection
    fun addRecipeToCollection(collectionID: Int, recipeID: Int) {
        viewModelScope.launch {
            collectionRecipeDao.addRecipeToCollection(
                CollectionRecipe(
                    collectionID = collectionID,
                    recipeID = recipeID
                )
            )
        }
    }

    // removes a recipe from a collection
    fun removeRecipeFromCollection(collectionID: Int, recipeID: Int) {
        viewModelScope.launch {
            collectionRecipeDao.removeRecipeFromCollection(
                collectionID,
                recipeID
            )
        }
    }

    // retrieves all recipes belonging to a collection, used in individual collection screen
    fun getRecipesInCollection(collectionID: Int): Flow<List<Recipe>> {
        return collectionRecipeDao.getRecipesInCollection(collectionID)
    }
    // gets collection by ID
    fun getRecipeCollectionByID(collectionID: Int): Flow<RecipeCollection?> {
        return recipeCollectionDao.getRecipeCollectionByID(collectionID)
    }
}