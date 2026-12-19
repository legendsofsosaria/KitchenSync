package ca.gbc.comp3074.group88.kitchensync.data.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migration8_9 : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {

        // Add new optional recipe fields
        db.execSQL(
            "ALTER TABLE recipes ADD COLUMN prepTime INTEGER"
        )

        db.execSQL(
            "ALTER TABLE recipes ADD COLUMN source TEXT"
        )

        db.execSQL(
            "ALTER TABLE recipes ADD COLUMN importSourceId TEXT"
        )

        // Prevent duplicate recipe imports
        db.execSQL(
            """
            CREATE UNIQUE INDEX index_recipes_importSourceId
            ON recipes(importSourceId)
            """.trimIndent()
        )

        // Create tags table
        db.execSQL(
            """
            CREATE TABLE tags (
                tagID INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                tagName TEXT COLLATE NOCASE NOT NULL
            )
            """.trimIndent()
        )

        // Prevent duplicate tag names
        db.execSQL(
            """
            CREATE UNIQUE INDEX index_tags_tagName
            ON tags(tagName)
            """.trimIndent()
        )

        // Create recipe and tag junction table
        db.execSQL(
            """
            CREATE TABLE recipe_tags (
                recipeID INTEGER NOT NULL,
                tagID INTEGER NOT NULL,

                PRIMARY KEY(recipeID, tagID),

                FOREIGN KEY(recipeID)
                    REFERENCES recipes(recipeID)
                    ON DELETE CASCADE,

                FOREIGN KEY(tagID)
                    REFERENCES tags(tagID)
                    ON DELETE CASCADE
            )
            """.trimIndent()
        )

        // Create index for tag lookups
        db.execSQL(
            """
            CREATE INDEX index_recipe_tags_tagID
            ON recipe_tags(tagID)
            """.trimIndent()
        )
    }
}