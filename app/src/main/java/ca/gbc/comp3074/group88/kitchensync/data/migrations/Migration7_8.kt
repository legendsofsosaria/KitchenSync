package ca.gbc.comp3074.group88.kitchensync.data.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migration7_8 : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {

        // Create the replacement table with the new schema
        db.execSQL(
            """
            CREATE TABLE recipe_ingredients_new (
                recipeIngredientID INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                recipeID INTEGER NOT NULL,
                ingredientID INTEGER NOT NULL,
                quantity REAL NOT NULL,
                unit TEXT NOT NULL,
                maxQuantity REAL,
                sectionName TEXT,
                sortOrder INTEGER NOT NULL,

                FOREIGN KEY(recipeID)
                    REFERENCES recipes(recipeID)
                    ON DELETE CASCADE,

                FOREIGN KEY(ingredientID)
                    REFERENCES ingredients(ingredientID)
                    ON DELETE CASCADE
            )
            """.trimIndent()
        )

        // Copy existing ingredient relationships
        db.execSQL(
            """
            INSERT INTO recipe_ingredients_new (
                recipeID,
                ingredientID,
                quantity,
                unit,
                maxQuantity,
                sectionName,
                sortOrder
            )
            SELECT
                ri.recipeID,
                ri.ingredientID,
                ri.quantity,
                ri.unit,
                NULL,
                NULL,
                0
            FROM recipe_ingredients AS ri
            LEFT JOIN ingredients AS i
                ON ri.ingredientID = i.ingredientID
            ORDER BY ri.recipeID, i.name, ri.ingredientID
            """.trimIndent()
        )

        // Remove the old table
        db.execSQL("DROP TABLE recipe_ingredients")

        // Rename the replacement table
        db.execSQL(
            "ALTER TABLE recipe_ingredients_new RENAME TO recipe_ingredients"
        )

        // Recreate the recipeID index
        db.execSQL(
            """
            CREATE INDEX index_recipe_ingredients_recipeID
            ON recipe_ingredients(recipeID)
            """.trimIndent()
        )

        // Recreate the ingredientID index
        db.execSQL(
            """
            CREATE INDEX index_recipe_ingredients_ingredientID
            ON recipe_ingredients(ingredientID)
            """.trimIndent()
        )
    }
}