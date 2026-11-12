package ca.gbc.comp3074.group88.kitchensync.data.network.dto

import com.google.gson.annotations.SerializedName

data class MealDto(
    // TODO: Add more fields as needed. Starting with a simple response
    @SerializedName("idMeal") val id: String,
    @SerializedName("strMeal") val name: String,
    @SerializedName("strMealThumb") val thumbnailUrl: String?
)