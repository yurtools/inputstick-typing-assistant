package com.inputstick.menu

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast

/**
 * No-UI entry point that sends incoming text directly through InputStick.
 *
 * This activity uses a transparent theme and finishes immediately after queuing the
 * transmission. It is surfaced in the Android text-selection and share menus as
 * "Send to InputStick", while [MainActivity] is surfaced as "Edit in InputStick".
 */
class DirectSendActivity : Activity() {

    private lateinit var settings: Settings
    private lateinit var fileLoader: SharedFileLoader
    private lateinit var intentParser: IntentParser
    private lateinit var transmitter: InputStickTransmitter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        settings = Settings(this)
        fileLoader = SharedFileLoader(this)
        intentParser = IntentParser(fileLoader)
        transmitter = InputStickTransmitter(this)

        if (!settings.enableDirectSendMenu) {
            Toast.makeText(this, getString(R.string.direct_send_disabled), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        val result = intentParser.parse(intent)
        when (result) {
            is ContentResult.Text -> sendDirectly(result)
            is ContentResult.Error -> showError(result)
        }
        finish()
    }

    private fun sendDirectly(result: ContentResult.Text) {
        val text = TextProcessor.normalize(result.text, settings.toTextProcessingConfig())
        if (text.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty_text), Toast.LENGTH_SHORT).show()
            return
        }

        if (text.length > TextProcessor.HARD_CHARACTER_LIMIT) {
            Toast.makeText(this, getString(R.string.error_hard_limit, text.length), Toast.LENGTH_LONG).show()
            return
        }

        if (text.length > settings.warningThreshold) {
            // For direct send, still warn for very large content but offer no UI; require confirmation setting.
            if (!settings.directSendLargeContent) {
                Toast.makeText(this, getString(R.string.error_large_content, text.length), Toast.LENGTH_LONG).show()
                return
            }
        }

        transmitter.send(text, settings.keyboardLayout, settings.appendEnter,
            object : InputStickTransmitter.Callback {
                override fun onStatusChanged(status: InputStickTransmitter.Status) {
                    runOnUiThread {
                        when (status) {
                            InputStickTransmitter.Status.SENT ->
                                Toast.makeText(this@DirectSendActivity, R.string.status_sent, Toast.LENGTH_SHORT).show()
                            InputStickTransmitter.Status.FAILED ->
                                Toast.makeText(this@DirectSendActivity, R.string.status_failed, Toast.LENGTH_SHORT).show()
                            else -> { /* ignore transient states */ }
                        }
                    }
                }

                override fun onError(message: String) {
                    runOnUiThread {
                        Toast.makeText(this@DirectSendActivity, message, Toast.LENGTH_LONG).show()
                    }
                }
            })
    }

    private fun showError(result: ContentResult.Error) {
        val message = when (result.reason) {
            ErrorReason.EMPTY -> getString(R.string.error_empty_text)
            ErrorReason.TOO_LARGE -> getString(R.string.error_hard_limit, result.detail ?: "")
            ErrorReason.BINARY -> getString(R.string.error_binary_file)
            ErrorReason.UNDECODABLE -> getString(R.string.error_unreadable_file)
            ErrorReason.INACCESSIBLE -> getString(R.string.error_unreadable_file)
            ErrorReason.UNSUPPORTED_TYPE -> getString(R.string.error_unsupported_file)
            ErrorReason.MULTIPLE_FILES -> getString(R.string.error_multiple_files)
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
