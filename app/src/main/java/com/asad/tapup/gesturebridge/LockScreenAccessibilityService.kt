package com.asad.tapup.gesturebridge

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class LockScreenAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d("LockScreenService", "Accessibility Service Connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // We do not need to process any accessibility events.
        // We only use this service to execute GLOBAL_ACTION_LOCK_SCREEN.
    }

    override fun onInterrupt() {
        Log.d("LockScreenService", "Accessibility Service Interrupted")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_LOCK_SCREEN) {
            lockScreen()
        }
        return super.onStartCommand(intent, flags, startId)
    }

    fun lockScreen() {
        Log.d("LockScreenService", "Executing Lock Screen Action")
        val success = performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
        Log.d("LockScreenService", "Lock screen success: $success")
    }

    companion object {
        const val ACTION_LOCK_SCREEN = "com.asad.tapup.gesturebridge.ACTION_LOCK_SCREEN"
    }
}
