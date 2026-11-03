package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ingredients",
    foreignKeys = [
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["recipeID"],
            childColumns = ["recipeID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("recipeID")]
)
data class Ingredient(
    @PrimaryKey(autoGenerate = true)
    val ingredientID: Int = 0,
    val recipeID: Int,
    val name: String,
    val quantity: Float,
    val unit: String
)