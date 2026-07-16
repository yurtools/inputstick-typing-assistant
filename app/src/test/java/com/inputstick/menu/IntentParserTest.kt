package com.inputstick.menu

import android.content.Intent
import android.net.Uri
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class IntentParserTest {

    private val fakeLoader = object : FileLoader {
        override fun load(uri: Uri): ContentResult {
            return ContentResult.Text("file-content", Source.SHARED_FILE, "test.txt")
        }
    }

    private val parser = IntentParser(fakeLoader)

    @Test
    fun `parse PROCESS_TEXT returns selected text`() {
        val intent = Intent(Intent.ACTION_PROCESS_TEXT).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_PROCESS_TEXT, "selected words")
        }
        val result = parser.parse(intent)
        assertThat(result).isInstanceOf(ContentResult.Text::class.java)
        val text = result as ContentResult.Text
        assertThat(text.text).isEqualTo("selected words")
        assertThat(text.source).isEqualTo(Source.SELECTED_TEXT)
    }

    @Test
    fun `parse SEND with text plain returns shared text`() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "shared words")
        }
        val result = parser.parse(intent)
        assertThat(result).isInstanceOf(ContentResult.Text::class.java)
        val text = result as ContentResult.Text
        assertThat(text.text).isEqualTo("shared words")
        assertThat(text.source).isEqualTo(Source.SHARED_TEXT)
    }

    @Test
    fun `parse SEND_MULTIPLE returns multiple files error`() {
        val intent = Intent(Intent.ACTION_SEND_MULTIPLE)
        val result = parser.parse(intent)
        assertThat(result).isInstanceOf(ContentResult.Error::class.java)
        val error = result as ContentResult.Error
        assertThat(error.reason).isEqualTo(ErrorReason.MULTIPLE_FILES)
    }

    @Test
    fun `parse unknown action returns manual empty result`() {
        val intent = Intent(Intent.ACTION_VIEW)
        val result = parser.parse(intent)
        assertThat(result).isInstanceOf(ContentResult.Text::class.java)
        val text = result as ContentResult.Text
        assertThat(text.text).isEqualTo("")
        assertThat(text.source).isEqualTo(Source.MANUAL)
    }

    @Test
    fun `parse SEND file delegates to file loader`() {
        val uri = Uri.parse("content://example/files/test.txt")
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_STREAM, uri)
        }
        val result = parser.parse(intent)
        assertThat(result).isInstanceOf(ContentResult.Text::class.java)
        val text = result as ContentResult.Text
        assertThat(text.text).isEqualTo("file-content")
        assertThat(text.filename).isEqualTo("test.txt")
    }
}
