package ca.gbc.comp3074.group88.kitchensync.data.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migration2_3 : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Create the new ingredients table without recipeID, quantity, or unit.
        db.execSQL(
            """
            CREATE TABLE ingredients_new (
                ingredientID INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                caloriesPerServing REAL,
                proteinPerServing REAL,
                carbsPerServing REAL,
                fatPerServing REAL
            )
            """
        )

        // Copy existing ingredient records into the new table.
        // Nutrition values are initialized as NULL because the old table
        // does not contain these nutrition columns.
        db.execSQL(
            """
            INSERT INTO ingredients_new (
                ingredientID,
                name,
                caloriesPerServing,
                proteinPerServing,
                carbsPerServing,
                fatPerServing
            )
            SELECT
                ingredientID,
                name,
                NULL,
                NULL,
                NULL,
                NULL
            FROM ingredients
            """
        )

        // Temporarily preserve the old recipe/ingredient relationships.
        // This table has no foreign keys because it is only used during migration.
        db.execSQL(
            """
            CREATE TABLE recipe_ingredients_temp (
                recipeID INTEGER NOT NULL,
                ingredientID INTEGER NOT NULL,
                quantity REAL NOT NULL,
                unit TEXT NOT NULL,
                PRIMARY KEY(recipeID, ingredientID)
            )
            """
        )

        db.execSQL(
            """
            INSERT INTO recipe_ingredients_temp (
                recipeID,
                ingredientID,
                quantity,
                unit
            )
            SELECT
                recipeID,
                ingredientID,
                quantity,
                unit
            FROM ingredients
            """
        )

        // Remove the old ingredients table.
        db.execSQL("DROP TABLE ingredients")

        // Rename the replacement table to its final name.
        db.execSQL(
            """
            ALTER TABLE ingredients_new
            RENAME TO ingredients
            """
        )

        // Now create the junction table using the final ingredients table name.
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

        // Restore the existing recipe/ingredient relationships.
        db.execSQL(
            """
            INSERT INTO recipe_ingredients (
                recipeID,
                ingredientID,
                quantity,
                unit
            )
            SELECT
                recipeID,
                ingredientID,
                quantity,
                unit
            FROM recipe_ingredients_temp
            """
        )

        // Remove the temporary relationship table.
        db.execSQL("DROP TABLE recipe_ingredients_temp")

        // Rebuild nutritional_goals to allow individual targets to be NULL.
        db.execSQL(
            """
            CREATE TABLE nutritional_goals_new (
                goalID INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userID INTEGER NOT NULL,
                calories INTEGER,
                protein INTEGER,
                carbs INTEGER,
                fat INTEGER,
                FOREIGN KEY(userID) REFERENCES users(userID)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """
        )

        // Preserve existing nutritional goal records and values.
        db.execSQL(
            """
            INSERT INTO nutritional_goals_new (
                goalID,
                userID,
                calories,
                protein,
                carbs,
                fat
            )
            SELECT
                goalID,
                userID,
                calories,
                protein,
                carbs,
                fat
            FROM nutritional_goals
            """
        )

        // Replace the old nutritional_goals table.
        db.execSQL("DROP TABLE nutritional_goals")
        db.execSQL(
            """
            ALTER TABLE nutritional_goals_new
            RENAME TO nutritional_goals
            """
        )

        // Restore the unique index on userID.
        db.execSQL(
            """
            CREATE UNIQUE INDEX index_nutritional_goals_userID
            ON nutritional_goals(userID)
            """
        )

        // Add the index required by the RecipeIngredient entity.
        db.execSQL(
            """
            CREATE INDEX index_recipe_ingredients_ingredientID
            ON recipe_ingredients(ingredientID)
            """
        )
    }
}
