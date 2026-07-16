package com.inputstick.menu

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class SettingsTest {

    private lateinit var context: Context
    private lateinit var settings: Settings

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        settings = Settings(context)
        // Reset to defaults by clearing the default shared preferences.
        context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
        settings = Settings(context)
    }

    @Test
    fun `default keyboard layout is en-US`() {
        assertThat(settings.keyboardLayout).isEqualTo("en-US")
    }

    @Test
    fun `keyboard layout persists`() {
        settings.keyboardLayout = "de-DE"
        val restored = Settings(context)
        assertThat(restored.keyboardLayout).isEqualTo("de-DE")
    }

    @Test
    fun `append enter persists`() {
        settings.appendEnter = true
        val restored = Settings(context)
        assertThat(restored.appendEnter).isTrue()
    }

    @Test
    fun `immediate selected defaults to false`() {
        assertThat(settings.immediateSelected).isFalse()
    }

    @Test
    fun `warning threshold persists`() {
        settings.warningThreshold = 5000
        val restored = Settings(context)
        assertThat(restored.warningThreshold).isEqualTo(5000)
    }

    @Test
    fun `text processing config reflects settings`() {
        settings.normalizeLineEndings = true
        settings.preserveTabs = false
        settings.tabSize = 2
        settings.trimWhitespace = true

        val config = settings.toTextProcessingConfig()
        assertThat(config.normalizeLineEndings).isTrue()
        assertThat(config.replaceTabs).isTrue()
        assertThat(config.tabSize).isEqualTo(2)
        assertThat(config.trimWhitespace).isTrue()
    }

    @Test
    fun `menu enable flags persist`() {
        settings.enableDirectSendMenu = false
        settings.enableEditorMenu = false

        val restored = Settings(context)
        assertThat(restored.enableDirectSendMenu).isFalse()
        assertThat(restored.enableEditorMenu).isFalse()
    }

    @Test
    fun `direct send large content flag defaults to false`() {
        assertThat(settings.directSendLargeContent).isFalse()
    }
}
