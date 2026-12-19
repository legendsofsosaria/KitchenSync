package ca.gbc.comp3074.group88.kitchensync.data.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migration1_2 : Migration(1, 2) {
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