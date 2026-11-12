package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

// Links recipes and ingredients
// One recipe can have many ingredients, and one ingredient can be in many recipes.
@Entity(
    tableName="recipe_ingredients",
    primaryKeys = ["recipeID", "ingredientID"],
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
    indices = [Index("ingredientID")]
)
data class RecipeIngredient(
    val recipeID: Int,
    val ingredientID: Int,
    val quantity: Double,
    val unit: String
)
