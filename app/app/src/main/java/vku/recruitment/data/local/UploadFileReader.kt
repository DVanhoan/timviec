package vku.recruitment.data.local

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/** The picked file is larger than the server accepts. */
class FileTooLargeException(val limitMb: Int) : IOException("File larger than $limitMb MB")

/** The picked file could not be opened. */
class FileUnreadableException : IOException("Cannot read the selected file")

/** Reads a file the user picked (content Uri) into a multipart part for upload. */
class UploadFileReader(private val context: Context) {

    suspend fun read(uri: Uri, maxBytes: Int, field: String = FIELD_FILE): MultipartBody.Part =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val bytes = resolver.openInputStream(uri)?.use { input ->
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(BUFFER_SIZE)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    if (out.size() + read > maxBytes) throw FileTooLargeException(maxBytes / BYTES_PER_MB)
                    out.write(buffer, 0, read)
                }
                out.toByteArray()
            } ?: throw FileUnreadableException()
            val type = (resolver.getType(uri) ?: DEFAULT_TYPE).toMediaType()
            MultipartBody.Part.createFormData(field, displayName(uri), bytes.toRequestBody(type))
        }

    private fun displayName(uri: Uri): String =
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
            ?: DEFAULT_NAME

    private companion object {
        const val FIELD_FILE = "file"
        const val BUFFER_SIZE = 8 * 1024
        const val BYTES_PER_MB = 1024 * 1024
        const val DEFAULT_TYPE = "application/octet-stream"
        const val DEFAULT_NAME = "upload.bin"
    }
}
