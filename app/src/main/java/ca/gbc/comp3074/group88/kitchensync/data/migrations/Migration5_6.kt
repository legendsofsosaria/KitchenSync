package ca.gbc.comp3074.group88.kitchensync.data.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migration5_6 : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {

        // Add the recipe rating field.
        // Existing recipes will have a null rating until the user rates them.
        db.execSQL(
            "ALTER TABLE recipes ADD COLUMN rating INTEGER"
        )

        // Add the collection image field.
        // Existing collections will have no image until the user uploads one.
        db.execSQL(
            "ALTER TABLE recipe_collections ADD COLUMN imageURI TEXT"
        )
    }
}