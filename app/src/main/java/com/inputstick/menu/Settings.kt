package com.inputstick.menu

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager

/**
 * Typed accessors for application preferences.
 */
class Settings(context: Context) {

    private val prefs: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)

    var keyboardLayout: String
        get() = prefs.getString(KEY_KEYBOARD_LAYOUT, DEFAULT_LAYOUT) ?: DEFAULT_LAYOUT
        set(value) = prefs.edit().putString(KEY_KEYBOARD_LAYOUT, value).apply()

    var appendEnter: Boolean
        get() = prefs.getBoolean(KEY_APPEND_ENTER, false)
        set(value) = prefs.edit().putBoolean(KEY_APPEND_ENTER, value).apply()

    var immediateSelected: Boolean
        get() = prefs.getBoolean(KEY_IMMEDIATE_SELECTED, false)
        set(value) = prefs.edit().putBoolean(KEY_IMMEDIATE_SELECTED, value).apply()

    var immediateShared: Boolean
        get() = prefs.getBoolean(KEY_IMMEDIATE_SHARED, false)
        set(value) = prefs.edit().putBoolean(KEY_IMMEDIATE_SHARED, value).apply()

    var preserveTabs: Boolean
        get() = prefs.getBoolean(KEY_PRESERVE_TABS, false)
        set(value) = prefs.edit().putBoolean(KEY_PRESERVE_TABS, value).apply()

    var tabSize: Int
        get() = (prefs.getString(KEY_TAB_SIZE, "4") ?: "4").toIntOrNull() ?: 4
        set(value) = prefs.edit().putString(KEY_TAB_SIZE, value.toString()).apply()

    var normalizeLineEndings: Boolean
        get() = prefs.getBoolean(KEY_NORMALIZE_LINE_ENDINGS, true)
        set(value) = prefs.edit().putBoolean(KEY_NORMALIZE_LINE_ENDINGS, value).apply()

    var trimWhitespace: Boolean
        get() = prefs.getBoolean(KEY_TRIM_WHITESPACE, false)
        set(value) = prefs.edit().putBoolean(KEY_TRIM_WHITESPACE, value).apply()

    var warningThreshold: Int
        get() = (prefs.getString(KEY_WARNING_THRESHOLD, DEFAULT_WARNING_THRESHOLD) ?: DEFAULT_WARNING_THRESHOLD)
            .toIntOrNull() ?: TextProcessor.DEFAULT_WARNING_THRESHOLD
        set(value) = prefs.edit().putString(KEY_WARNING_THRESHOLD, value.toString()).apply()

    var enableDirectSendMenu: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_DIRECT_SEND, true)
        set(value) = prefs.edit().putBoolean(KEY_ENABLE_DIRECT_SEND, value).apply()

    var enableEditorMenu: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_EDITOR, true)
        set(value) = prefs.edit().putBoolean(KEY_ENABLE_EDITOR, value).apply()

    var directSendLargeContent: Boolean
        get() = prefs.getBoolean(KEY_DIRECT_SEND_LARGE, false)
        set(value) = prefs.edit().putBoolean(KEY_DIRECT_SEND_LARGE, value).apply()

    fun toTextProcessingConfig(): TextProcessingConfig = TextProcessingConfig(
        removeBom = true,
        normalizeLineEndings = normalizeLineEndings,
        replaceTabs = !preserveTabs,
        tabSize = tabSize,
        trimWhitespace = trimWhitespace
    )

    companion object {
        const val KEY_KEYBOARD_LAYOUT = "keyboard_layout"
        const val KEY_APPEND_ENTER = "append_enter"
        const val KEY_IMMEDIATE_SELECTED = "immediate_selected"
        const val KEY_IMMEDIATE_SHARED = "immediate_shared"
        const val KEY_PRESERVE_TABS = "preserve_tabs"
        const val KEY_TAB_SIZE = "tab_size"
        const val KEY_NORMALIZE_LINE_ENDINGS = "normalize_line_endings"
        const val KEY_TRIM_WHITESPACE = "trim_whitespace"
        const val KEY_WARNING_THRESHOLD = "warning_threshold"
        const val KEY_ENABLE_DIRECT_SEND = "enable_direct_send"
        const val KEY_ENABLE_EDITOR = "enable_editor"
        const val KEY_DIRECT_SEND_LARGE = "direct_send_large"

        const val DEFAULT_LAYOUT = "en-US"
        const val DEFAULT_WARNING_THRESHOLD = "10000"
    }
}
