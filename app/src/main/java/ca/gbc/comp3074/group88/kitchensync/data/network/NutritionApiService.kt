package ca.gbc.comp3074.group88.kitchensync.data.network

import ca.gbc.comp3074.group88.kitchensync.data.network.dto.CnfNutrientDto
import ca.gbc.comp3074.group88.kitchensync.data.network.dto.CnfServingDto
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface NutritionApiService {
    @GET("nutrientamount/?lang=en&type=json")
    suspend fun getNutrients(
        @Query("id") foodCode: Int
    ): List<CnfNutrientDto>

    @GET("servingsize/?lang=en&type=json")
    suspend fun getServings(
        @Query("id") foodCode: Int
    ): List<CnfServingDto>
}