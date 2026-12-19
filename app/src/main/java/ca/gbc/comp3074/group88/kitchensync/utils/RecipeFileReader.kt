package ca.gbc.comp3074.group88.kitchensync.utils

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

object RecipeFileReader {

    suspend fun readHtmlFile(
        context: Context,
        uri: Uri
    ): String = withContext(Dispatchers.IO) {

        val inputStream = context.contentResolver
            .openInputStream(uri)
            ?: throw IOException("Unable to open recipe file.")

        inputStream.bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
    }
}