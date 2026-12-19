package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Index

// Links recipes and ingredients
// One recipe can have many ingredients, and one ingredient can be in many recipes.
@Entity(
    tableName="recipe_ingredients",
    foreignKeys = [
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["recipeID"],
            childColumns = ["recipeID"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Ingredient::class,
            parentColumns = ["ingredientID"],
            childColumns = ["ingredientID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("recipeID"),
        Index("ingredientID")
    ]
)
data class RecipeIngredient(
    val recipeID: Int,
    val ingredientID: Int,
    val quantity: Double,
    val unit: String,

    @PrimaryKey(autoGenerate = true)
    val recipeIngredientID: Int = 0,

    val maxQuantity: Double? = null,
    val sectionName: String? = null,
    val sortOrder: Int = 0
)
