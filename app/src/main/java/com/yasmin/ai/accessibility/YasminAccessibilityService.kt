package com.yasmin.ai.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

/**
 * Privacy-first accessibility service.
 *  - It does NOT read the screen (canRetrieveWindowContent=false) and ignores all events.
 *  - It only exposes global navigation actions, and the app calls them only after the user
 *    taps "Allow" in a confirmation dialog.
 */
class YasminAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally empty: Yasmin never inspects what is on your screen.
    }

    override fun onInterrupt() {}

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile
        var instance: YasminAccessibilityService? = null

        fun perform(kind: String): Boolean {
            val s = instance ?: return false
            val action = when (kind.uppercase()) {
                "BACK" -> GLOBAL_ACTION_BACK
                "HOME" -> GLOBAL_ACTION_HOME
                "RECENTS" -> GLOBAL_ACTION_RECENTS
                "NOTIFICATIONS" -> GLOBAL_ACTION_NOTIFICATIONS
                else -> return false
            }
            return s.performGlobalAction(action)
        }
    }
}
