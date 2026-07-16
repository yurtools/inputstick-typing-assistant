package com.inputstick.menu

import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat

/**
 * Parses external intents into a [ContentResult] without performing any UI work.
 * File loading is delegated to [SharedFileLoader].
 */
class IntentParser(private val fileLoader: FileLoader) {

    fun parse(intent: Intent): ContentResult {
        return when (intent.action) {
            Intent.ACTION_PROCESS_TEXT -> {
                val text = intent.getStringExtra(Intent.EXTRA_PROCESS_TEXT) ?: ""
                TextProcessor.validateText(text, Source.SELECTED_TEXT)
            }
            Intent.ACTION_SEND -> {
                parseSendIntent(intent)
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                ContentResult.Error(ErrorReason.MULTIPLE_FILES)
            }
            else -> ContentResult.Text("", Source.MANUAL)
        }
    }

    private fun parseSendIntent(intent: Intent): ContentResult {
        val mimeType = intent.type
        return when {
            mimeType?.startsWith("text/") == true -> {
                val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""
                TextProcessor.validateText(text, Source.SHARED_TEXT)
            }
            else -> {
                val uri = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
                    ?: return ContentResult.Error(ErrorReason.INACCESSIBLE)
                fileLoader.load(uri)
            }
        }
    }
}
