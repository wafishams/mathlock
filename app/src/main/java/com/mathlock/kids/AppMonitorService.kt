package com.mathlock.kids

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class AppMonitorService : AccessibilityService() {

    private var lastBlockedPkg = ""
    private var lastForegroundPkg = ""
    private val handler = Handler(Looper.getMainLooper())
    private var periodicRunnable: Runnable? = null

    companion object {
        var isRunning = false
    }

    override fun onServiceConnected() {
        isRunning = true
        AppPrefs.init(applicationContext)

        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                    AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            notificationTimeout = 50
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }
        serviceInfo = info
        startPeriodicCheck()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (!AppPrefs.isEnabled) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val pkg = event.packageName?.toString() ?: return

        // Skip our own app and whitelisted apps
        if (pkg == packageName) return
        if (AppPrefs.isWhitelisted(pkg)) {
            lastForegroundPkg = pkg
            return
        }

        // Avoid showing lock for same package repeatedly unless interval expired
        val isTempOk = AppPrefs.isTempUnlocked(pkg)
        val intervalExpired = AppPrefs.isIntervalExpired()

        if (isTempOk && !intervalExpired) {
            lastForegroundPkg = pkg
            return
        }

        // Don't reshow if already showing lock for this package
        if (pkg == lastBlockedPkg) return

        lastForegroundPkg = pkg
        lastBlockedPkg = pkg

        val reason = if (intervalExpired && AppPrefs.lastUnlockTime > 0L)
            LockReason.TIMER_INTERVAL else LockReason.APP_OPEN

        launchLock(pkg, reason)
    }

    private fun launchLock(pkg: String, reason: LockReason) {
        try {
            val intent = Intent(this, MathLockActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
                putExtra(MathLockActivity.EXTRA_TARGET_PKG, pkg)
                putExtra(MathLockActivity.EXTRA_REASON, reason.name)
            }
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startPeriodicCheck() {
        periodicRunnable?.let { handler.removeCallbacks(it) }

        periodicRunnable = object : Runnable {
            override fun run() {
                if (AppPrefs.isEnabled &&
                    lastForegroundPkg.isNotEmpty() &&
                    !AppPrefs.isWhitelisted(lastForegroundPkg) &&
                    AppPrefs.isIntervalExpired() &&
                    AppPrefs.lastUnlockTime > 0L) {

                    lastBlockedPkg = ""   // reset so it shows again
                    launchLock(lastForegroundPkg, LockReason.TIMER_INTERVAL)
                }
                val nextMs = AppPrefs.timerIntervalMinutes * 60_000L
                handler.postDelayed(this, nextMs.coerceAtLeast(30_000L))
            }
        }

        val firstDelay = AppPrefs.timerIntervalMinutes * 60_000L
        handler.postDelayed(periodicRunnable!!, firstDelay.coerceAtLeast(30_000L))
    }

    fun onUnlockSuccess(pkg: String) {
        lastBlockedPkg = ""
    }

    override fun onInterrupt() {
        periodicRunnable?.let { handler.removeCallbacks(it) }
        isRunning = false
    }

    override fun onDestroy() {
        super.onDestroy()
        periodicRunnable?.let { handler.removeCallbacks(it) }
        isRunning = false
    }
}

enum class LockReason { APP_OPEN, TIMER_INTERVAL }
