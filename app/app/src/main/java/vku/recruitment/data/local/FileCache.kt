package vku.recruitment.data.local

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** A downloaded file in the app cache, ready to hand to another app. */
data class CachedFile(val uri: Uri, val mimeType: String)

/** Saves downloaded files under the cache dir and shares them through the FileProvider. */
class FileCache(private val context: Context) {

    suspend fun save(folder: String, name: String, bytes: ByteArray): CachedFile = withContext(Dispatchers.IO) {
        val safeName = name.substringAfterLast('/').substringAfterLast('\\').ifBlank { DEFAULT_NAME }
        val directory = File(context.cacheDir, folder).apply { mkdirs() }
        val file = File(directory, safeName).apply { writeBytes(bytes) }
        CachedFile(
            uri = FileProvider.getUriForFile(context, context.packageName + AUTHORITY_SUFFIX, file),
            mimeType = mimeTypeOf(file.extension),
        )
    }

    private fun mimeTypeOf(extension: String): String = when (extension.lowercase()) {
        "pdf" -> "application/pdf"
        "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        else -> "text/plain"
    }

    private companion object {
        const val AUTHORITY_SUFFIX = ".files"
        const val DEFAULT_NAME = "resume.pdf"
    }
}
