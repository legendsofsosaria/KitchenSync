package ca.gbc.comp3074.group88.kitchensync.data.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migration6_7 : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE recipes ADD COLUMN recipeYield TEXT"
        )
    }
}