package com.inputstick.menu

import android.net.Uri

/**
 * Abstraction over file loading so that [IntentParser] can be unit tested without a content resolver.
 */
interface FileLoader {
    fun load(uri: Uri): ContentResult
}
