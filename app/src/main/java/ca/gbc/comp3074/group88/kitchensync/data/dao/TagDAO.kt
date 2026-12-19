package ca.gbc.comp3074.group88.kitchensync.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ca.gbc.comp3074.group88.kitchensync.models.Tag
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDAO {

    // Create a new tag
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: Tag): Long

    // Update an existing tag
    @Update
    suspend fun updateTag(tag: Tag)

    // Delete a tag
    @Delete
    suspend fun deleteTag(tag: Tag)

    // Get all tags alphabetically
    @Query("SELECT * FROM tags ORDER BY tagName ASC")
    fun getAllTags(): Flow<List<Tag>>

    // Find an existing tag by name
    @Query("SELECT * FROM tags WHERE tagName = :name LIMIT 1")
    suspend fun getTagByName(name: String): Tag?

    // Search tags by partial name
    @Query("""
        SELECT * FROM tags
        WHERE tagName LIKE '%' || :query || '%'
        ORDER BY tagName ASC
    """)
    fun searchTags(query: String): Flow<List<Tag>>
}