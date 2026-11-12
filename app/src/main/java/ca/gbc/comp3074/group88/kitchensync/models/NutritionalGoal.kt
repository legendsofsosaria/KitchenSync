package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "nutritional_goals",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["userID"],
            childColumns = ["userID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userID"], unique = true)]
)
data class NutritionalGoal(
    @PrimaryKey(autoGenerate = true)
    val goalID: Int = 0,
    val userID: Int,
    val calories: Int?,
    val protein: Int?,
    val carbs: Int?,
    val fat: Int?
)
