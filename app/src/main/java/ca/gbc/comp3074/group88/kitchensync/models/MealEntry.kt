package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import androidx.room.ForeignKey
import java.time.LocalDate

@Entity(
    tableName = "meal_entries",
    foreignKeys = [
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["recipeID"],
            childColumns = ["recipeID"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = User::class,
            parentColumns = ["userID"],
            childColumns = ["userID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("recipeID"), Index("userID")]
)

data class MealEntry(
    @PrimaryKey(autoGenerate = true)
    val entryID: Int = 0,
    val userID: Int,
    val date: LocalDate, // format: yyyy-MM-dd
    val mealType: MealType, // breakfast, lunch, dinner, or snack
    val recipeID: Int,
    val servings: Float = 1.0f,
    val status: StatusType // Planned or Logged
)
