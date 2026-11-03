package ca.gbc.comp3074.group88.kitchensync.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import ca.gbc.comp3074.group88.kitchensync.models.CollectionRecipe
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import ca.gbc.comp3074.group88.kitchensync.models.MealEntry
import ca.gbc.comp3074.group88.kitchensync.models.NutritionalGoal
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeCollection
import ca.gbc.comp3074.group88.kitchensync.models.User

@Database(
    entities = [
        Recipe::class,
        Ingredient::class,
        RecipeCollection::class,
        CollectionRecipe::class,
        MealEntry::class,
        NutritionalGoal::class,
        User::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun recipeDao(): RecipeDAO
    abstract fun ingredientDao(): IngredientDAO
    abstract fun recipeCollectionDao(): RecipeCollectionDAO
    abstract fun collectionRecipeDao(): CollectionRecipeDAO
    abstract fun mealEntryDao(): MealEntryDAO
    abstract fun nutritionalGoalDao(): NutritionalGoalDAO
    abstract fun userDao(): UserDAO

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kitchensync_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}