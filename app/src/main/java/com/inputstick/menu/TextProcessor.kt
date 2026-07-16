package com.inputstick.menu

import android.net.Uri
import java.nio.charset.Charset

/**
 * Result of loading and validating shared content.
 */
sealed class ContentResult {
    data class Text(
        val text: String,
        val source: Source,
        val filename: String? = null
    ) : ContentResult()

    data class Error(val reason: ErrorReason, val detail: String? = null) : ContentResult()
}

enum class Source {
    MANUAL,
    SELECTED_TEXT,
    SHARED_TEXT,
    SHARED_FILE
}

enum class ErrorReason {
    EMPTY,
    TOO_LARGE,
    BINARY,
    UNDECODABLE,
    INACCESSIBLE,
    UNSUPPORTED_TYPE,
    MULTIPLE_FILES
}

/**
 * Configuration controlling how text is normalized before transmission.
 */
data class TextProcessingConfig(
    val removeBom: Boolean = true,
    val normalizeLineEndings: Boolean = true,
    val replaceTabs: Boolean = false,
    val tabSize: Int = 4,
    val trimWhitespace: Boolean = false
)

object TextProcessor {

    /**
     * Hard limit on characters that can be sent in a single operation.
     * Chosen to keep memory use bounded and avoid overwhelming the HID queue.
     */
    const val HARD_CHARACTER_LIMIT = 100_000

    /**
     * Default threshold above which the user is warned about large content.
     */
    const val DEFAULT_WARNING_THRESHOLD = 10_000

    private val TEXT_EXTENSIONS = setOf(
        "txt", "md", "csv", "json", "xml", "yaml", "yml", "properties",
        "java", "kt", "py", "js", "ts", "sh", "sql", "log",
        "c", "cpp", "h", "hpp", "cs", "go", "rs", "rb", "php", "swift",
        "html", "htm", "css", "scss", "less", "ini", "conf", "config",
        "bash", "zsh", "fish", "ksh", "pwsh", "ps1"
    )

    private val GENERIC_MIME_TYPES = setOf(
        "application/octet-stream",
        "application/binary",
        "*/*"
    )

    private val TEXT_MIME_PREFIXES = listOf("text/", "application/json", "application/xml", "application/x-yaml")

    /**
     * Returns true if the given filename extension suggests a text file.
     */
    fun isTextExtension(filename: String?): Boolean {
        if (filename.isNullOrBlank()) return false
        val extension = filename.substringAfterLast('.', "").lowercase()
        return extension in TEXT_EXTENSIONS
    }

    /**
     * Returns true if the MIME type is a known text type or a generic type that should be
     * validated by filename/content instead.
     */
    fun isAcceptableMimeType(mimeType: String?): Boolean {
        if (mimeType.isNullOrBlank() || mimeType in GENERIC_MIME_TYPES) return true
        return TEXT_MIME_PREFIXES.any { mimeType.startsWith(it, ignoreCase = true) }
    }

    /**
     * Inspects the first bytes of content to decide whether it looks like text.
     * Returns true if the content passes the text sniff.
     */
    fun looksLikeText(bytes: ByteArray): Boolean {
        if (bytes.isEmpty()) return true
        var printable = 0
        var nonPrintable = 0
        val sampleSize = minOf(bytes.size, 4096)
        for (i in 0 until sampleSize) {
            val b = bytes[i].toInt() and 0xFF
            if (b == 0x00) return false // strong binary indicator
            if (b in 0x07..0x0D || b == 0x1B || b >= 0x20 || b == 0x09) {
                printable++
            } else {
                nonPrintable++
            }
        }
        // Allow a small ratio of control/extended bytes (e.g. UTF-8 multi-byte sequences).
        return nonPrintable <= sampleSize / 10
    }

    /**
     * Decodes bytes as UTF-8. Accepts a leading BOM and strips it.
     */
    fun decodeUtf8(bytes: ByteArray, stripBom: Boolean = true): String {
        val data = if (stripBom && bytes.size >= 3 &&
            bytes[0] == 0xEF.toByte() &&
            bytes[1] == 0xBB.toByte() &&
            bytes[2] == 0xBF.toByte()
        ) {
            bytes.copyOfRange(3, bytes.size)
        } else {
            bytes
        }
        return String(data, Charset.forName("UTF-8"))
    }

    /**
     * Validates raw decoded text and wraps it in a [ContentResult].
     */
    fun validateText(
        raw: String,
        source: Source,
        filename: String? = null,
        hardLimit: Int = HARD_CHARACTER_LIMIT
    ): ContentResult {
        if (raw.length > hardLimit) {
            return ContentResult.Error(ErrorReason.TOO_LARGE, raw.length.toString())
        }
        val normalized = normalize(raw)
        if (normalized.isEmpty()) {
            return ContentResult.Error(ErrorReason.EMPTY)
        }
        return ContentResult.Text(normalized, source, filename)
    }

    /**
     * Normalizes text according to the provided configuration.
     */
    fun normalize(
        input: String,
        config: TextProcessingConfig = TextProcessingConfig()
    ): String {
        var text = input

        if (config.removeBom && text.startsWith('\uFEFF')) {
            text = text.substring(1)
        }

        if (config.normalizeLineEndings) {
            text = text.replace("\r\n", "\n").replace("\r", "\n")
        }

        if (config.replaceTabs) {
            text = text.replace("\t", " ".repeat(config.tabSize.coerceIn(1, 32)))
        }

        if (config.trimWhitespace) {
            text = text.trim()
        }

        return text
    }

    /**
     * Counts characters in the text. This is a simple length count; it matches the
     * visible character-count label.
     */
    fun countCharacters(text: String): Int = text.length
}
