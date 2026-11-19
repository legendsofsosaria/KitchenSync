
package ca.gbc.comp3074.group88.kitchensync.utils

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import androidx.core.net.toUri

object ImageStorage {

    // Copy a selected image into the app's internal storage.
    suspend fun saveImage(context: Context, imageUri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val imagesDirectory = File(context.filesDir, "recipe_images")

                if (!imagesDirectory.exists()) {
                    imagesDirectory.mkdirs()
                }

                val extension = context.contentResolver
                    .getType(imageUri)
                    ?.substringAfter("/", "jpg")
                    ?.let { ".$it" } ?: ".jpg"

                val imageFile = File(
                    imagesDirectory,
                    "${UUID.randomUUID()}$extension"
                )

                context.contentResolver.openInputStream(imageUri)?.use { input ->
                    FileOutputStream(imageFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null

                Uri.fromFile(imageFile).toString()

            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

    // Delete an image previously saved by the app.
    suspend fun deleteImage(context: Context, imageURI: String?) =
        withContext(Dispatchers.IO) {
            if (imageURI.isNullOrBlank()) return@withContext

            try {
                val file = File(imageURI.toUri().path ?: return@withContext)
                val imagesDirectory = File(context.filesDir, "recipe_images")

                // Only delete files belonging to this app's image directory.
                if (file.canonicalPath.startsWith(
                        imagesDirectory.canonicalPath + File.separator
                    )
                ) {
                    file.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
}
