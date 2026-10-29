package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users") // TODO: Needs to have a relationship w/ NutritionalGoals
data class User(
    @PrimaryKey(autoGenerate = true)
    val userID: Int = 0,
    val name: String
)