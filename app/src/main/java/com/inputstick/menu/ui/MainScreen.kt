package com.inputstick.menu.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.ClearAll
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.inputstick.menu.InputStickTransmitter
import com.inputstick.menu.MainViewModel
import com.inputstick.menu.R
import com.inputstick.menu.Source
import com.inputstick.menu.ui.theme.InputStickMenuTheme

private val SectionSpacing = 16.dp
private val ControlSpacing = 8.dp
private val HorizontalPadding = 16.dp
private val EditorMinHeight = 120.dp
private val EditorMaxHeight = 320.dp
private val ControlsReserveHeight = 280.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    uiState: MainViewModel.MainUiState,
    onTextChanged: (String) -> Unit,
    onLayoutSelected: (String) -> Unit,
    onAppendEnterChanged: (Boolean) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    onSend: () -> Unit,
    onSettings: () -> Unit,
    onErrorDismissed: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    TextButton(
                        onClick = onPaste,
                        modifier = Modifier.semantics {
                            contentDescription = "Paste from clipboard"
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentPaste,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.action_paste),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    TextButton(
                        onClick = onClear,
                        modifier = Modifier.semantics {
                            contentDescription = "Clear editor"
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ClearAll,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.action_clear),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    IconButton(
                        onClick = onSettings,
                        modifier = Modifier.semantics {
                            contentDescription = "Open settings"
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .padding(horizontal = HorizontalPadding)
        ) {
            // Give the editor the space left after reserving room for the other controls,
            // but keep it within accessible min/max bounds.
            val editorHeight = (maxHeight - ControlsReserveHeight).coerceIn(
                EditorMinHeight,
                EditorMaxHeight
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(ControlSpacing)
            ) {
                Spacer(Modifier.padding(top = SectionSpacing - ControlSpacing))

                SourceHeader(
                    source = uiState.source,
                    filename = uiState.filename,
                    charCount = uiState.charCount
                )

                OutlinedTextField(
                    value = uiState.text,
                    onValueChange = onTextChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = EditorMinHeight, max = editorHeight)
                        .semantics {
                            contentDescription = "Text to send through InputStick"
                        },
                    placeholder = {
                        Text(stringResource(R.string.hint_editor))
                    },
                    minLines = 4,
                    maxLines = Int.MAX_VALUE,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    shape = MaterialTheme.shapes.medium
                )

                KeyboardLayoutSelector(
                    selected = uiState.keyboardLayout,
                    layouts = uiState.keyboardLayouts,
                    onSelected = onLayoutSelected
                )

                AppendEnterRow(
                    checked = uiState.appendEnter,
                    onCheckedChange = onAppendEnterChanged
                )

                StatusRow(status = uiState.status)

                Spacer(Modifier.padding(top = SectionSpacing - ControlSpacing))

                Button(
                    onClick = onSend,
                    enabled = uiState.sendEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .semantics {
                            contentDescription = "Send text to InputStick"
                        },
                    shape = MaterialTheme.shapes.large
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(stringResource(R.string.action_send))
                }

                Spacer(Modifier.padding(bottom = SectionSpacing))
            }
        }

        uiState.errorMessage?.let { message ->
            androidx.compose.material3.AlertDialog(
                onDismissRequest = onErrorDismissed,
                icon = {
                    Icon(Icons.Outlined.ErrorOutline, contentDescription = null)
                },
                title = { Text(stringResource(R.string.error_title)) },
                text = { Text(message) },
                confirmButton = {
                    TextButton(onClick = onErrorDismissed) {
                        Text(stringResource(R.string.action_ok))
                    }
                }
            )
        }
    }
}

@Composable
private fun SourceHeader(
    source: Source,
    filename: String?,
    charCount: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sourceText = remember(source, filename) {
        when (source) {
            Source.MANUAL -> context.getString(R.string.source_manual)
            Source.SELECTED_TEXT -> context.getString(R.string.source_selected_text)
            Source.SHARED_TEXT -> context.getString(R.string.source_shared_text)
            Source.SHARED_FILE -> context.getString(R.string.source_shared_file, filename ?: "")
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = sourceText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.character_count, charCount),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KeyboardLayoutSelector(
    selected: String,
    layouts: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = layouts.find { it.second == selected }?.first ?: selected

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.label_keyboard_layout)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                //noinspection DeprecatedCallableAddReplaceWith
                .menuAnchor()
                .semantics {
                    contentDescription = "Selected keyboard layout: $selectedName"
                },
            shape = MaterialTheme.shapes.medium,
            singleLine = true
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            layouts.forEach { (name, code) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        onSelected(code)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

@Composable
private fun AppendEnterRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.label_append_enter),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.semantics {
                contentDescription = "Append Enter after sending"
            }
        )
    }
}

@Composable
private fun StatusRow(
    status: InputStickTransmitter.Status,
    modifier: Modifier = Modifier
) {
    val (text, color) = when (status) {
        InputStickTransmitter.Status.IDLE ->
            stringResource(R.string.status_idle) to MaterialTheme.colorScheme.onSurfaceVariant
        InputStickTransmitter.Status.PREPARING ->
            stringResource(R.string.status_preparing) to MaterialTheme.colorScheme.primary
        InputStickTransmitter.Status.CONNECTING ->
            stringResource(R.string.status_connecting) to MaterialTheme.colorScheme.primary
        InputStickTransmitter.Status.SENDING ->
            stringResource(R.string.status_sending) to MaterialTheme.colorScheme.primary
        InputStickTransmitter.Status.SENT ->
            stringResource(R.string.status_sent) to Color(0xFF018786)
        InputStickTransmitter.Status.FAILED ->
            stringResource(R.string.status_failed) to MaterialTheme.colorScheme.error
    }

    AnimatedVisibility(visible = status != InputStickTransmitter.Status.IDLE) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = color
            )
        }
    }
}

@PreviewScreenSizes
@PreviewFontScale
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MainScreenPreview() {
    InputStickMenuTheme {
        MainScreen(
            uiState = previewUiState(),
            onTextChanged = {},
            onLayoutSelected = {},
            onAppendEnterChanged = {},
            onPaste = {},
            onClear = {},
            onSend = {},
            onSettings = {},
            onErrorDismissed = {}
        )
    }
}

@Preview(name = "Empty", showBackground = true)
@Composable
private fun MainScreenEmptyPreview() {
    InputStickMenuTheme {
        MainScreen(
            uiState = previewUiState(text = "", sendEnabled = false),
            onTextChanged = {},
            onLayoutSelected = {},
            onAppendEnterChanged = {},
            onPaste = {},
            onClear = {},
            onSend = {},
            onSettings = {},
            onErrorDismissed = {}
        )
    }
}

@Preview(name = "Sending", showBackground = true)
@Composable
private fun MainScreenSendingPreview() {
    InputStickMenuTheme {
        MainScreen(
            uiState = previewUiState(status = InputStickTransmitter.Status.SENDING),
            onTextChanged = {},
            onLayoutSelected = {},
            onAppendEnterChanged = {},
            onPaste = {},
            onClear = {},
            onSend = {},
            onSettings = {},
            onErrorDismissed = {}
        )
    }
}

@Preview(name = "Failed", showBackground = true)
@Composable
private fun MainScreenFailedPreview() {
    InputStickMenuTheme {
        MainScreen(
            uiState = previewUiState(
                status = InputStickTransmitter.Status.FAILED,
                errorMessage = "InputStickUtility is not installed"
            ),
            onTextChanged = {},
            onLayoutSelected = {},
            onAppendEnterChanged = {},
            onPaste = {},
            onClear = {},
            onSend = {},
            onSettings = {},
            onErrorDismissed = {}
        )
    }
}

@Preview(name = "Long layout name", showBackground = true)
@Composable
private fun MainScreenLongLayoutPreview() {
    InputStickMenuTheme {
        MainScreen(
            uiState = previewUiState(
                keyboardLayout = "en-US_INT",
                keyboardLayouts = listOf(
                    "English (United States International)" to "en-US_INT",
                    "English (United States)" to "en-US",
                    "German (Mac compatible version)" to "de-DE_MAC"
                )
            ),
            onTextChanged = {},
            onLayoutSelected = {},
            onAppendEnterChanged = {},
            onPaste = {},
            onClear = {},
            onSend = {},
            onSettings = {},
            onErrorDismissed = {}
        )
    }
}

private fun previewUiState(
    text: String = "Preview text to send through InputStick",
    source: Source = Source.MANUAL,
    status: InputStickTransmitter.Status = InputStickTransmitter.Status.IDLE,
    sendEnabled: Boolean = true,
    keyboardLayout: String = "en-US",
    keyboardLayouts: List<Pair<String, String>> = listOf(
        "English (US)" to "en-US",
        "German" to "de-DE",
        "French" to "fr-FR"
    ),
    errorMessage: String? = null
): MainViewModel.MainUiState = MainViewModel.MainUiState(
    text = text,
    source = source,
    charCount = text.length,
    keyboardLayout = keyboardLayout,
    appendEnter = true,
    status = status,
    sendEnabled = sendEnabled,
    keyboardLayouts = keyboardLayouts,
    errorMessage = errorMessage
)
