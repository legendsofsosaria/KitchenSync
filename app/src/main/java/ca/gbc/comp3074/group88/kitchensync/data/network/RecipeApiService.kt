package ca.gbc.comp3074.group88.kitchensync.data.network

import ca.gbc.comp3074.group88.kitchensync.data.network.dto.MealSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface RecipeApiService {
    @GET("search.php")
    suspend fun searchRecipes(
        @Query("s") query: String
    ): MealSearchResponse

    @GET("lookup.php")
    suspend fun getRecipeById(
        @Query("i") id: String
    ): MealSearchResponse
}