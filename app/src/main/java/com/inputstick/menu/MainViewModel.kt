package com.inputstick.menu

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * UI state holder for the main Compose screen.
 *
 * Business logic (intent parsing, text normalization, validation, transmission) is kept here.
 * Composables receive only immutable state and callbacks.
 */
class MainViewModel(
    private val settings: Settings,
    private val intentParser: IntentParser,
    private val fileLoader: SharedFileLoader,
    private val transmitter: InputStickTransmitter,
    private val clipboard: ClipboardManager,
    private val keyboardLayouts: List<Pair<String, String>>
) : ViewModel() {

    private val _uiState = mutableStateOf(
        MainUiState(
            keyboardLayout = settings.keyboardLayout,
            appendEnter = settings.appendEnter,
            keyboardLayouts = keyboardLayouts
        )
    )
    val uiState: State<MainUiState> = _uiState

    /**
     * Loads content from an external intent into the editor.
     */
    fun loadIntent(intent: Intent?) {
        if (intent == null) return
        val result = intentParser.parse(intent)
        when (result) {
            is ContentResult.Text -> setTextFromResult(result)
            is ContentResult.Error -> {
                _uiState.value = _uiState.value.copy(
                    errorMessage = formatError(result),
                    status = InputStickTransmitter.Status.IDLE
                )
            }
        }
    }

    /**
     * Sets the editor text directly, used for manual entry and paste.
     */
    fun onTextChanged(text: String) {
        _uiState.value = _uiState.value.copy(
            text = text,
            charCount = TextProcessor.countCharacters(text),
            sendEnabled = text.isNotBlank(),
            status = if (_uiState.value.status == InputStickTransmitter.Status.SENT ||
                _uiState.value.status == InputStickTransmitter.Status.FAILED
            ) {
                InputStickTransmitter.Status.IDLE
            } else {
                _uiState.value.status
            }
        )
    }

    fun onKeyboardLayoutSelected(layoutCode: String) {
        settings.keyboardLayout = layoutCode
        _uiState.value = _uiState.value.copy(keyboardLayout = layoutCode)
    }

    fun onAppendEnterChanged(enabled: Boolean) {
        settings.appendEnter = enabled
        _uiState.value = _uiState.value.copy(appendEnter = enabled)
    }

    fun onPaste() {
        val clip = clipboard.primaryClip
        if (clip != null && clip.itemCount > 0) {
            val text = clip.getItemAt(0).text?.toString() ?: ""
            val current = _uiState.value.text
            onTextChanged(current + text)
        }
    }

    fun onClear() {
        _uiState.value = _uiState.value.copy(
            text = "",
            charCount = 0,
            source = Source.MANUAL,
            filename = null,
            sendEnabled = false,
            status = InputStickTransmitter.Status.IDLE
        )
    }

    fun onSend() {
        val text = TextProcessor.normalize(_uiState.value.text, settings.toTextProcessingConfig())
        if (text.isEmpty()) {
            _uiState.value = _uiState.value.copy(errorMessage = "There is no text to send.")
            return
        }
        if (text.length > TextProcessor.HARD_CHARACTER_LIMIT) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "The content is too large (${text.length} characters). Reduce it before sending."
            )
            return
        }

        transmitter.send(text, _uiState.value.keyboardLayout, _uiState.value.appendEnter,
            object : InputStickTransmitter.Callback {
                override fun onStatusChanged(status: InputStickTransmitter.Status) {
                    _uiState.value = _uiState.value.copy(status = status)
                }

                override fun onError(message: String) {
                    _uiState.value = _uiState.value.copy(
                        status = InputStickTransmitter.Status.FAILED,
                        errorMessage = message
                    )
                }
            })
    }

    fun onErrorDismissed() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    private fun setTextFromResult(result: ContentResult.Text) {
        val normalized = TextProcessor.normalize(result.text, settings.toTextProcessingConfig())
        _uiState.value = _uiState.value.copy(
            text = normalized,
            source = result.source,
            filename = result.filename,
            charCount = TextProcessor.countCharacters(normalized),
            sendEnabled = normalized.isNotBlank(),
            status = InputStickTransmitter.Status.IDLE
        )
    }

    private fun formatError(result: ContentResult.Error): String {
        return when (result.reason) {
            ErrorReason.EMPTY -> "There is no text to send."
            ErrorReason.TOO_LARGE -> "The content is too large. Reduce it before sending."
            ErrorReason.BINARY -> "The file appears to be binary."
            ErrorReason.UNDECODABLE -> "The file could not be read as UTF-8 text."
            ErrorReason.INACCESSIBLE -> "The file could not be read."
            ErrorReason.UNSUPPORTED_TYPE -> "The shared file is not a supported text file."
            ErrorReason.MULTIPLE_FILES -> "Please share only one file at a time."
        }
    }

    data class MainUiState(
        val text: String = "",
        val source: Source = Source.MANUAL,
        val filename: String? = null,
        val charCount: Int = 0,
        val keyboardLayout: String = "en-US",
        val appendEnter: Boolean = false,
        val status: InputStickTransmitter.Status = InputStickTransmitter.Status.IDLE,
        val sendEnabled: Boolean = false,
        val errorMessage: String? = null,
        val keyboardLayouts: List<Pair<String, String>> = emptyList()
    )

    class Factory(
        private val context: Context,
        private val intentParser: IntentParser,
        private val fileLoader: SharedFileLoader,
        private val transmitter: InputStickTransmitter,
        private val keyboardLayouts: List<Pair<String, String>>
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(
                settings = Settings(context),
                intentParser = intentParser,
                fileLoader = fileLoader,
                transmitter = transmitter,
                clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager,
                keyboardLayouts = keyboardLayouts
            ) as T
        }
    }
}
