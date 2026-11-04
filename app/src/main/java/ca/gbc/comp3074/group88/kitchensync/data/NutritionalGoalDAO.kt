package ca.gbc.comp3074.group88.kitchensync.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ca.gbc.comp3074.group88.kitchensync.models.NutritionalGoal
import kotlinx.coroutines.flow.Flow

@Dao
interface NutritionalGoalDAO {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertNutritionalGoal(nutritionalGoal: NutritionalGoal) : Long

    @Update
    suspend fun updateNutritionalGoal(nutritionalGoal: NutritionalGoal)

    // TODO: Discuss with team whether clearing nutritional goals should delete the record or reset goal values to 0 (or unset values).

    @Query("SELECT * FROM nutritional_goals")
    fun getAllNutritionalGoals(): Flow<List<NutritionalGoal>>

    @Query("SELECT * FROM nutritional_goals WHERE goalID = :goalID")
    fun getNutritionalGoalByID(goalID: Int): Flow<NutritionalGoal?>

    @Query("SELECT * FROM nutritional_goals WHERE userID = :userID")
    fun getNutritionalGoalsByUserID(userID: Int): Flow<List<NutritionalGoal>>
}