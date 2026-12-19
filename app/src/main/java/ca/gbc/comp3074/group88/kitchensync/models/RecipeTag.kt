package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

// Links recipes and tags
// One recipe can have many tags.
// One tag can belong to many recipes.

@Entity(
    tableName = "recipe_tags",
    primaryKeys = ["recipeID", "tagID"],
    foreignKeys = [
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["recipeID"],
            childColumns = ["recipeID"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Tag::class,
            parentColumns = ["tagID"],
            childColumns = ["tagID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("tagID")
    ]
)
data class RecipeTag(
    val recipeID: Int,
    val tagID: Int
)