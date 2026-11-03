package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

// links recipes and collections
// one recipe can be in many collections , and one collection can have many recipes.
@Entity(
    tableName = "collection_recipes",
    primaryKeys = ["collectionID", "recipeID"], // stops the same recipe being added twice
    foreignKeys = [
        ForeignKey(
            entity = RecipeCollection::class,
            parentColumns = ["collectionID"],
            childColumns = ["collectionID"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["recipeID"],
            childColumns = ["recipeID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("recipeID")]
)
data class CollectionRecipe(
    val collectionID: Int,
    val recipeID: Int
)