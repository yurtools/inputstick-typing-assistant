package com.inputstick.menu

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.PreferenceFragmentCompat
import com.google.android.material.appbar.MaterialToolbar

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val toolbar = findViewById<MaterialToolbar>(R.id.settings_toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.settings_container, SettingsFragment())
                .commit()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    class SettingsFragment : PreferenceFragmentCompat(),
        androidx.preference.Preference.OnPreferenceChangeListener {

        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.preferences, rootKey)

            findPreference<androidx.preference.SwitchPreferenceCompat>(Settings.KEY_ENABLE_DIRECT_SEND)
                ?.onPreferenceChangeListener = this
            findPreference<androidx.preference.SwitchPreferenceCompat>(Settings.KEY_ENABLE_EDITOR)
                ?.onPreferenceChangeListener = this

            findPreference<androidx.preference.Preference>("third_party_notices")
                ?.setOnPreferenceClickListener {
                    showThirdPartyNotices()
                    true
                }
        }

        private fun showThirdPartyNotices() {
            val text = try {
                requireContext().assets.open("THIRD_PARTY_NOTICES.md").bufferedReader().use { it.readText() }
            } catch (e: Exception) {
                "Third-party notices could not be loaded."
            }
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.pref_title_third_party)
                .setMessage(text)
                .setPositiveButton(R.string.action_ok, null)
                .show()
        }

        override fun onPreferenceChange(preference: androidx.preference.Preference, newValue: Any?): Boolean {
            return when (preference.key) {
                Settings.KEY_ENABLE_DIRECT_SEND,
                Settings.KEY_ENABLE_EDITOR -> {
                    val context = requireContext()
                    val settings = Settings(context)
                    // The new value hasn't been persisted yet, so apply it explicitly for the component update.
                    val enabled = newValue as? Boolean ?: return true
                    when (preference.key) {
                        Settings.KEY_ENABLE_DIRECT_SEND -> settings.enableDirectSendMenu = enabled
                        Settings.KEY_ENABLE_EDITOR -> settings.enableEditorMenu = enabled
                    }
                    MenuComponentManager.updateEnabledState(context, settings)
                    true
                }
                else -> true
            }
        }
    }
}
