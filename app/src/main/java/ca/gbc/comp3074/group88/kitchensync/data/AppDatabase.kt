package ca.gbc.comp3074.group88.kitchensync.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import ca.gbc.comp3074.group88.kitchensync.models.CollectionRecipe
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import ca.gbc.comp3074.group88.kitchensync.models.MealEntry
import ca.gbc.comp3074.group88.kitchensync.models.NutritionalGoal
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeCollection
import ca.gbc.comp3074.group88.kitchensync.models.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.room.migration.Migration

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {

        // Add the new User fields.
        // Existing users will have null values until they fill them in.
        db.execSQL("ALTER TABLE users ADD COLUMN email TEXT")
        db.execSQL("ALTER TABLE users ADD COLUMN dietaryPreference TEXT")

        // Create a replacement nutritional_goals table without goalName.
        db.execSQL(
            """
            CREATE TABLE nutritional_goals_new (
                goalID INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userID INTEGER NOT NULL,
                calories INTEGER NOT NULL,
                protein INTEGER NOT NULL,
                carbs INTEGER NOT NULL,
                fat INTEGER NOT NULL,
                FOREIGN KEY(userID) REFERENCES users(userID)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """
        )

        // Copy existing nutritional goal records into the new table.
        db.execSQL(
            """
            INSERT INTO nutritional_goals_new
                (goalID, userID, calories, protein, carbs, fat)
            SELECT
                goalID, userID, calories, protein, carbs, fat
            FROM nutritional_goals
        """
        )

        // Replace the old table.
        db.execSQL("DROP TABLE nutritional_goals")
        db.execSQL(
            """
            ALTER TABLE nutritional_goals_new
            RENAME TO nutritional_goals
        """
        )

        // Enforce one nutritional goal record per user.
        db.execSQL(
            """
            CREATE UNIQUE INDEX index_nutritional_goals_userID
            ON nutritional_goals(userID)
        """
        )
    }
}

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
        User::class
    ],
    version = 2,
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
                    .addMigrations(MIGRATION_1_2)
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