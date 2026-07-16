package com.inputstick.menu

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.inputstick.menu.ui.MainScreen
import com.inputstick.menu.ui.theme.InputStickMenuTheme

/**
 * Launcher entry point and main editor UI.
 *
 * The screen is implemented with Jetpack Compose and Material 3. All business state lives in
 * [MainViewModel]; the composables receive immutable state and callbacks.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val settings = Settings(this)
        val fileLoader = SharedFileLoader(this)
        val intentParser = IntentParser(fileLoader)
        val transmitter = InputStickTransmitter(this)
        val layouts = loadKeyboardLayouts()

        viewModel = ViewModelProvider(
            this,
            MainViewModel.Factory(
                context = this,
                intentParser = intentParser,
                fileLoader = fileLoader,
                transmitter = transmitter,
                keyboardLayouts = layouts
            )
        )[MainViewModel::class.java]

        MenuComponentManager.updateEnabledState(this, settings)

        setContent {
            InputStickMenuTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen(
                        uiState = viewModel.uiState.value,
                        onTextChanged = viewModel::onTextChanged,
                        onLayoutSelected = viewModel::onKeyboardLayoutSelected,
                        onAppendEnterChanged = viewModel::onAppendEnterChanged,
                        onPaste = viewModel::onPaste,
                        onClear = viewModel::onClear,
                        onSend = viewModel::onSend,
                        onSettings = { startActivity(Intent(this, SettingsActivity::class.java)) },
                        onErrorDismissed = viewModel::onErrorDismissed
                    )
                }
            }
        }

        viewModel.loadIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.loadIntent(intent)
    }

    private fun loadKeyboardLayouts(): List<Pair<String, String>> {
        val names = resources.getStringArray(R.array.keyboard_layouts)
        val values = resources.getStringArray(R.array.keyboard_layout_values)
        return names.zip(values)
    }
}
