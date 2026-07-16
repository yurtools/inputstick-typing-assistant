package com.inputstick.menu

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/**
 * Shows or hides the text-selection/share menu entries by enabling or disabling the
 * corresponding exported activity components. This is the only reliable way to remove
 * the entries from other apps' menus at runtime.
 *
 * [MainActivity] is intentionally left enabled so the launcher icon remains available
 * regardless of menu settings.
 */
object MenuComponentManager {

    private const val DIRECT_SEND = "com.inputstick.menu.DirectSendActivity"
    private const val EDITOR_MENU = "com.inputstick.menu.EditorMenuActivity"

    fun updateEnabledState(context: Context, settings: Settings = Settings(context)) {
        setComponentState(context, DIRECT_SEND, settings.enableDirectSendMenu)
        setComponentState(context, EDITOR_MENU, settings.enableEditorMenu)
    }

    private fun setComponentState(context: Context, className: String, enabled: Boolean) {
        val component = ComponentName(context.packageName, className)
        val newState = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        context.packageManager.setComponentEnabledSetting(
            component,
            newState,
            PackageManager.DONT_KILL_APP
        )
    }
}
