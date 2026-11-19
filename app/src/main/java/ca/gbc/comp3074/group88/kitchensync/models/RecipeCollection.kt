package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.PrimaryKey

// stores one recipe collection
// recipes are linked through CollectionRecipe join table
// and are not stored as a list in this class
@Entity(tableName = "recipe_collections")
data class RecipeCollection(
    @PrimaryKey(autoGenerate = true)
    val collectionID: Int = 0, // room generates ID, leave at 0 for new collections
    val name: String,
    val tag: String = "", // one optional tag for now
    val imageURI: String? = null
)