package com.inputstick.menu

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.IOException

/**
 * Loads a single shared file and returns a [ContentResult].
 *
 * This class intentionally avoids requesting broad storage permissions; it relies on the
 * temporary read permission granted by the sending app via the content URI.
 */
class SharedFileLoader(private val context: Context) : FileLoader {

    private val contentResolver: ContentResolver = context.contentResolver

    override fun load(uri: Uri): ContentResult {
        val filename = queryDisplayName(uri)
        val mimeType = contentResolver.getType(uri)

        if (!TextProcessor.isAcceptableMimeType(mimeType) && !TextProcessor.isTextExtension(filename)) {
            return ContentResult.Error(ErrorReason.UNSUPPORTED_TYPE, mimeType)
        }

        val bytes = try {
            contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return ContentResult.Error(ErrorReason.INACCESSIBLE)
        } catch (e: IOException) {
            return ContentResult.Error(ErrorReason.INACCESSIBLE, e.message)
        } catch (e: SecurityException) {
            return ContentResult.Error(ErrorReason.INACCESSIBLE, e.message)
        }

        if (bytes.size > TextProcessor.HARD_CHARACTER_LIMIT * 4) {
            // UTF-8 can be up to 4 bytes per character; this is a conservative early rejection.
            return ContentResult.Error(ErrorReason.TOO_LARGE, bytes.size.toString())
        }

        if (!TextProcessor.looksLikeText(bytes)) {
            return ContentResult.Error(ErrorReason.BINARY)
        }

        val text = try {
            TextProcessor.decodeUtf8(bytes, stripBom = true)
        } catch (e: Exception) {
            return ContentResult.Error(ErrorReason.UNDECODABLE, e.message)
        }

        return TextProcessor.validateText(text, Source.SHARED_FILE, filename)
    }

    private fun queryDisplayName(uri: Uri): String? {
        if (uri.scheme == "file") {
            return uri.lastPathSegment
        }
        if (uri.scheme != ContentResolver.SCHEME_CONTENT) {
            return null
        }
        return try {
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) cursor.getString(index) else null
                } else null
            }
        } catch (e: Exception) {
            null
        }
    }
}
