package com.mathlock.kids

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            AppPrefs.init(context)
            // The AccessibilityService restarts automatically by Android
            // This receiver is kept for future foreground service support
        }
    }
}
