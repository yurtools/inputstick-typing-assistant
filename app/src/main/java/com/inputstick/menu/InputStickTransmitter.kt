package com.inputstick.menu

import android.content.Context
import com.inputstick.api.broadcast.InputStickBroadcast
import com.inputstick.api.hid.HIDKeycodes

/**
 * Wraps the official InputStick broadcast API.
 *
 * Using [InputStickBroadcast] delegates Bluetooth pairing, connection, and HID queuing to
 * the official InputStickUtility app. The transmitting app therefore does not need Bluetooth
 * permissions; it only needs to verify that InputStickUtility is installed and up to date.
 */
class InputStickTransmitter(private val context: Context) {

    enum class Status {
        IDLE,
        PREPARING,
        CONNECTING,
        SENDING,
        SENT,
        FAILED
    }

    interface Callback {
        fun onStatusChanged(status: Status)
        fun onError(message: String)
    }

    /**
     * Returns true if InputStickUtility is installed and supports the broadcast intent API
     * (version code >= 11). When [showDownloadDialog] is true, the API will show its own
     * download/update dialog if the utility is missing or too old.
     */
    fun isSupported(showDownloadDialog: Boolean): Boolean {
        return InputStickBroadcast.isSupported(context, showDownloadDialog)
    }

    /**
     * Sends [text] through InputStick using the requested [layoutCode].
     * If [appendEnter] is true, an Enter keystroke is appended.
     *
     * This method always returns immediately; the actual HID transmission happens inside
     * InputStickUtility. There is no target-side delivery confirmation.
     */
    fun send(text: String, layoutCode: String, appendEnter: Boolean, callback: Callback?) {
        callback?.onStatusChanged(Status.PREPARING)

        if (!isSupported(showDownloadDialog = true)) {
            callback?.onStatusChanged(Status.FAILED)
            callback?.onError(context.getString(R.string.status_inputstick_missing))
            return
        }

        callback?.onStatusChanged(Status.CONNECTING)
        InputStickBroadcast.requestConnection(context)

        callback?.onStatusChanged(Status.SENDING)
        InputStickBroadcast.type(context, text, layoutCode)

        if (appendEnter) {
            InputStickBroadcast.pressAndRelease(context, 0x00.toByte(), HIDKeycodes.KEY_ENTER)
        }

        callback?.onStatusChanged(Status.SENT)
    }

    /**
     * Clears the InputStick HID queue. Depending on InputStickUtility preferences and firmware,
     * already-buffered keystrokes may still be transmitted.
     */
    fun clearQueue() {
        InputStickBroadcast.clearQueue(context)
    }
}
