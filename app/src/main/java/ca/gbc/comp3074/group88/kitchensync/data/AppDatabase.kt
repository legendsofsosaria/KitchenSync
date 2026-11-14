package ca.gbc.comp3074.group88.kitchensync.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import ca.gbc.comp3074.group88.kitchensync.models.*
import ca.gbc.comp3074.group88.kitchensync.data.dao.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// The app's Room database.
// Use AppDatabase.getDatabase(context) to access it.
@Database(
    entities = [
        Recipe::class,
        Ingredient::class,
        RecipeCollection::class,
        CollectionRecipe::class,
        MealEntry::class,
        NutritionalGoal::class,
        User::class,
        RecipeIngredient::class
    ],
    version = 4, // V4: Made recipe nutrition fields nullable, added field for API call to MealDb
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun recipeDao(): RecipeDAO
    abstract fun ingredientDao(): IngredientDAO
    abstract fun recipeCollectionDao(): RecipeCollectionDAO
    abstract fun collectionRecipeDao(): CollectionRecipeDAO
    abstract fun mealEntryDao(): MealEntryDAO
    abstract fun nutritionalGoalDao(): NutritionalGoalDAO
    abstract fun userDao(): UserDAO
    abstract fun recipeIngredientDao(): RecipeIngredientDAO

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Makes sure the whole app shares one database instance.
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kitchensync_database"
                )
                    // Migrations go here
                    .addMigrations(Migration1_2, Migration2_3, Migration3_4)
                    .addCallback(object : Callback() {
                        // Only runs the first time the database is created.
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                SeedData.seed(getDatabase(context))
                            }
                        }
                    }).build().also { INSTANCE = it }
            }
        }
    }
}