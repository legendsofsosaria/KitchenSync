package ca.gbc.comp3074.group88.kitchensync.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tags",
    indices = [
        Index(value = ["tagName"], unique = true)
    ]
)
data class Tag(
    @PrimaryKey(autoGenerate = true)
    val tagID: Int = 0,

    @ColumnInfo(collate = ColumnInfo.NOCASE)
    val tagName: String
)