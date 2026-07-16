package com.inputstick.menu

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TextProcessorTest {

    @Test
    fun `normalize removes UTF-8 BOM`() {
        val text = "\uFEFFhello"
        val result = TextProcessor.normalize(text)
        assertThat(result).doesNotContain("\uFEFF")
        assertThat(result).isEqualTo("hello")
    }

    @Test
    fun `normalize converts CRLF to LF`() {
        val text = "line1\r\nline2"
        val result = TextProcessor.normalize(text, TextProcessingConfig(normalizeLineEndings = true))
        assertThat(result).isEqualTo("line1\nline2")
    }

    @Test
    fun `normalize converts standalone CR to LF`() {
        val text = "line1\rline2"
        val result = TextProcessor.normalize(text, TextProcessingConfig(normalizeLineEndings = true))
        assertThat(result).isEqualTo("line1\nline2")
    }

    @Test
    fun `normalize preserves line endings when disabled`() {
        val text = "line1\r\nline2\rline3"
        val result = TextProcessor.normalize(text, TextProcessingConfig(normalizeLineEndings = false))
        assertThat(result).isEqualTo("line1\r\nline2\rline3")
    }

    @Test
    fun `normalize replaces tabs with spaces`() {
        val text = "a\tb"
        val result = TextProcessor.normalize(text, TextProcessingConfig(replaceTabs = true, tabSize = 2))
        assertThat(result).isEqualTo("a  b")
    }

    @Test
    fun `normalize preserves tabs when disabled`() {
        val text = "a\tb"
        val result = TextProcessor.normalize(text, TextProcessingConfig(replaceTabs = false))
        assertThat(result).isEqualTo("a\tb")
    }

    @Test
    fun `normalize trims whitespace when enabled`() {
        val text = "  hello  "
        val result = TextProcessor.normalize(text, TextProcessingConfig(trimWhitespace = true))
        assertThat(result).isEqualTo("hello")
    }

    @Test
    fun `normalize does not trim whitespace when disabled`() {
        val text = "  hello  "
        val result = TextProcessor.normalize(text, TextProcessingConfig(trimWhitespace = false))
        assertThat(result).isEqualTo("  hello  ")
    }

    @Test
    fun `validateText returns empty error for whitespace only when trimming`() {
        val text = TextProcessor.normalize("   ", TextProcessingConfig(trimWhitespace = true))
        val result = TextProcessor.validateText(text, Source.MANUAL)
        assertThat(result).isInstanceOf(ContentResult.Error::class.java)
        val error = result as ContentResult.Error
        assertThat(error.reason).isEqualTo(ErrorReason.EMPTY)
    }

    @Test
    fun `validateText returns too large error beyond hard limit`() {
        val huge = "a".repeat(TextProcessor.HARD_CHARACTER_LIMIT + 1)
        val result = TextProcessor.validateText(huge, Source.MANUAL)
        assertThat(result).isInstanceOf(ContentResult.Error::class.java)
        val error = result as ContentResult.Error
        assertThat(error.reason).isEqualTo(ErrorReason.TOO_LARGE)
    }

    @Test
    fun `countCharacters returns correct length`() {
        assertThat(TextProcessor.countCharacters("hello")).isEqualTo(5)
        assertThat(TextProcessor.countCharacters("")).isEqualTo(0)
    }

    @Test
    fun `looksLikeText accepts plain UTF-8`() {
        val bytes = "Hello, world!\n".toByteArray(Charsets.UTF_8)
        assertThat(TextProcessor.looksLikeText(bytes)).isTrue()
    }

    @Test
    fun `looksLikeText rejects null bytes`() {
        val bytes = byteArrayOf(0x48, 0x00, 0x49)
        assertThat(TextProcessor.looksLikeText(bytes)).isFalse()
    }

    @Test
    fun `looksLikeText accepts UTF-8 multi-byte characters`() {
        val bytes = "日本語テキスト".toByteArray(Charsets.UTF_8)
        assertThat(TextProcessor.looksLikeText(bytes)).isTrue()
    }

    @Test
    fun `isTextExtension recognizes common text extensions`() {
        assertThat(TextProcessor.isTextExtension("notes.txt")).isTrue()
        assertThat(TextProcessor.isTextExtension("README.md")).isTrue()
        assertThat(TextProcessor.isTextExtension("MainActivity.kt")).isTrue()
        assertThat(TextProcessor.isTextExtension("document.pdf")).isFalse()
    }

    @Test
    fun `isAcceptableMimeType handles generic and text types`() {
        assertThat(TextProcessor.isAcceptableMimeType("text/plain")).isTrue()
        assertThat(TextProcessor.isAcceptableMimeType("application/json")).isTrue()
        assertThat(TextProcessor.isAcceptableMimeType("application/octet-stream")).isTrue()
        assertThat(TextProcessor.isAcceptableMimeType(null)).isTrue()
        assertThat(TextProcessor.isAcceptableMimeType("application/pdf")).isFalse()
    }

    @Test
    fun `decodeUtf8 strips BOM`() {
        val bytes = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte(), 0x68, 0x69)
        val result = TextProcessor.decodeUtf8(bytes)
        assertThat(result).isEqualTo("hi")
    }

    @Test
    fun `decodeUtf8 keeps non-bom content`() {
        val bytes = "hello".toByteArray(Charsets.UTF_8)
        val result = TextProcessor.decodeUtf8(bytes)
        assertThat(result).isEqualTo("hello")
    }
}
