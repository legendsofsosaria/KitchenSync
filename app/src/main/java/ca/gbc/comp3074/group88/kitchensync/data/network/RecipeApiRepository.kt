package ca.gbc.comp3074.group88.kitchensync.data.network

import ca.gbc.comp3074.group88.kitchensync.data.network.dto.MealDto


class RecipeApiRepository(
    private val api: RecipeApiService = MealRetrofitInstance.api
) {

    suspend fun searchRecipes(query: String): List<MealDto> {
        return api.searchRecipes(query).meals ?: emptyList()
    }
}