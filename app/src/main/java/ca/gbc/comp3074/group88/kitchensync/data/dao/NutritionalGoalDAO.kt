package ca.gbc.comp3074.group88.kitchensync.data.dao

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

    @Query("SELECT * FROM nutritional_goals WHERE userID = :userID LIMIT 1")
    fun getNutritionalGoalByUserID(userID: Int): Flow<NutritionalGoal?>
}