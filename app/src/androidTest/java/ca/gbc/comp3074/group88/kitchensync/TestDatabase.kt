package ca.gbc.comp3074.group88.kitchensync

import android.content.Context
import androidx.room.Room
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase

object TestDatabase {

    fun create(context: Context): AppDatabase {
        return Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
    }
}