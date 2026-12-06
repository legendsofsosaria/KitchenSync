package ca.gbc.comp3074.group88.kitchensync.screens

import ca.gbc.comp3074.group88.kitchensync.data.network.NutritionInfo

data class EditableIngredient(
    val name: String = "",
    val measurement: String = "",
    val nutrition: NutritionInfo? = null,
    val isManual: Boolean = false,
    val manualCalories: String = "",
    val manualProtein: String = "",
    val manualCarbs: String = "",
    val manualFat: String = ""
)