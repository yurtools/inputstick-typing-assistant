package com.inputstick.menu

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast

/**
 * "Edit in InputStick" menu entry.
 *
 * This activity has no UI of its own. It forwards the incoming intent to [MainActivity]
 * so the text can be reviewed before sending. Keeping it separate from [MainActivity]
 * allows the editor menu entry to be toggled on/off in Settings without affecting the
 * launcher icon.
 */
class EditorMenuActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val settings = Settings(this)
        if (!settings.enableEditorMenu) {
            Toast.makeText(this, getString(R.string.editor_menu_disabled), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            action = this@EditorMenuActivity.intent.action
            type = this@EditorMenuActivity.intent.type
            putExtras(this@EditorMenuActivity.intent)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        startActivity(intent)
        finish()
    }
}
