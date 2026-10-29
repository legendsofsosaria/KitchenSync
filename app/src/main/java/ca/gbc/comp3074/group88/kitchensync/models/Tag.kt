package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tags") // TODO: Needs to have a relationship w/ recipe collections
data class Tag(
    @PrimaryKey(autoGenerate = true)
    val tagID: Int = 0,
    val collectionID: Int,
    val tagName: String,
    val predefined: Boolean,
    val userID: Int
)
