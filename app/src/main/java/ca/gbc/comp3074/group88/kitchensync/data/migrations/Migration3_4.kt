package ca.gbc.comp3074.group88.kitchensync.data.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migration3_4 : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {

        // 1. Back up the three tables that reference recipes.
        db.execSQL(
            "CREATE TABLE recipe_ingredients_backup AS SELECT * FROM recipe_ingredients"
        )
        db.execSQL(
            "CREATE TABLE meal_entries_backup AS SELECT * FROM meal_entries"
        )
        db.execSQL(
            "CREATE TABLE collection_recipes_backup AS SELECT * FROM collection_recipes"
        )

        // 2. Drop the child tables before replacing recipes.
        db.execSQL("DROP TABLE recipe_ingredients")
        db.execSQL("DROP TABLE meal_entries")
        db.execSQL("DROP TABLE collection_recipes")

        // 3. Create the replacement recipes table.
        db.execSQL(
            """
            CREATE TABLE recipes_new (
                recipeID INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                mealDbID TEXT,
                name TEXT NOT NULL,
                imageURI TEXT NOT NULL,
                cookTime INTEGER NOT NULL,
                mealType TEXT NOT NULL,
                difficulty TEXT NOT NULL,
                servings INTEGER NOT NULL,
                calories INTEGER,
                protein INTEGER,
                carbs INTEGER,
                fat INTEGER,
                notes TEXT,
                instructions TEXT
            )
            """
        )

        // 4. Copy existing recipes into the replacement table.
        db.execSQL(
            """
            INSERT INTO recipes_new (
                recipeID, mealDbID, name, imageURI, cookTime,
                mealType, difficulty, servings, calories,
                protein, carbs, fat, notes, instructions
            )
            SELECT
                recipeID, NULL, name, imageURI, cookTime,
                mealType, difficulty, servings, calories,
                protein, carbs, fat, notes, instructions
            FROM recipes
            """
        )

        // 5. Replace the old recipes table.
        db.execSQL("DROP TABLE recipes")
        db.execSQL("ALTER TABLE recipes_new RENAME TO recipes")

        // 6. Recreate recipe_ingredients.
        db.execSQL(
            """
            CREATE TABLE recipe_ingredients (
                recipeID INTEGER NOT NULL,
                ingredientID INTEGER NOT NULL,
                quantity REAL NOT NULL,
                unit TEXT NOT NULL,
                PRIMARY KEY(recipeID, ingredientID),
                FOREIGN KEY(recipeID) REFERENCES recipes(recipeID)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(ingredientID) REFERENCES ingredients(ingredientID)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """
        )

        db.execSQL(
            """
            CREATE INDEX index_recipe_ingredients_ingredientID
            ON recipe_ingredients(ingredientID)
            """
        )

        // 7. Recreate meal_entries.
        db.execSQL(
            """
            CREATE TABLE meal_entries (
                entryID INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userID INTEGER NOT NULL,
                date TEXT NOT NULL,
                mealType TEXT NOT NULL,
                recipeID INTEGER NOT NULL,
                servings REAL NOT NULL,
                status TEXT NOT NULL,
                FOREIGN KEY(recipeID) REFERENCES recipes(recipeID)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(userID) REFERENCES users(userID)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """
        )

        db.execSQL(
            """
            CREATE INDEX index_meal_entries_recipeID
            ON meal_entries(recipeID)
            """
        )

        db.execSQL(
            """
            CREATE INDEX index_meal_entries_userID
            ON meal_entries(userID)
            """
        )

        // 8. Recreate collection_recipes.
        db.execSQL(
            """
            CREATE TABLE collection_recipes (
                collectionID INTEGER NOT NULL,
                recipeID INTEGER NOT NULL,
                PRIMARY KEY(collectionID, recipeID),
                FOREIGN KEY(collectionID) REFERENCES recipe_collections(collectionID)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(recipeID) REFERENCES recipes(recipeID)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """
        )

        db.execSQL(
            """
            CREATE INDEX index_collection_recipes_recipeID
            ON collection_recipes(recipeID)
            """
        )

        // 9. Restore the original relationship records.
        db.execSQL(
            """
            INSERT INTO recipe_ingredients
            SELECT * FROM recipe_ingredients_backup
            """
        )

        db.execSQL(
            """
            INSERT INTO meal_entries
            SELECT * FROM meal_entries_backup
            """
        )

        db.execSQL(
            """
            INSERT INTO collection_recipes
            SELECT * FROM collection_recipes_backup
            """
        )

        // 10. Remove temporary backup tables.
        db.execSQL("DROP TABLE recipe_ingredients_backup")
        db.execSQL("DROP TABLE meal_entries_backup")
        db.execSQL("DROP TABLE collection_recipes_backup")
    }
}
