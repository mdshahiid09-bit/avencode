package com.avencode.android.terminal

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * No-op retained only for binary source compatibility; AVENCODE runs 100% online
 * on the 24x7 Cloud HTTPS backend with zero local background services.
 */
class VenomBridgeBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Zero local server to auto-start on boot.
    }
}
