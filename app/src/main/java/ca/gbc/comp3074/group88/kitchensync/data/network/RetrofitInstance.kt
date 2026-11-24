package ca.gbc.comp3074.group88.kitchensync.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object MealRetrofitInstance {
    private const val MEAL_API_URL = "https://www.themealdb.com/api/json/v1/1/"

    val api: RecipeApiService by lazy {
        Retrofit.Builder()
            .baseUrl(MEAL_API_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RecipeApiService::class.java)
    }

    object NutritionRetrofitInstance {
        private const val NUTRITION_API_URL = "https://food-nutrition.canada.ca/api/canadian-nutrient-file/"

        val api: NutritionApiService by lazy {
            Retrofit.Builder()
                .baseUrl(NUTRITION_API_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(NutritionApiService::class.java)
        }
    }
}