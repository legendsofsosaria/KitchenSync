package ca.gbc.comp3074.group88.kitchensync.data.network.dto

import com.google.gson.annotations.SerializedName

data class CnfFoodDto(
    @SerializedName("food_code") val foodCode: Int,
    @SerializedName("food_description") val description: String
)

data class CnfNutrientDto(
    @SerializedName("food_code") val foodCode: Int,
    @SerializedName("nutrient_value") val value: Double,
    @SerializedName("nutrient_name_id") val nutrientId: Int
)

data class CnfServingDto(
    @SerializedName("food_code") val foodCode: Int,
    @SerializedName("measure_name") val measureName: String,
    @SerializedName("conversion_factor_value") val factor: Double
)