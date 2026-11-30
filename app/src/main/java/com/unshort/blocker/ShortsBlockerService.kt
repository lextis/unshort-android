package com.unshort.blocker

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent

class ShortsBlockerService : AccessibilityService() {

    private var lastActionTime = 0L

    companion object {
        private const val YOUTUBE_PACKAGE = "com.google.android.youtube"
        private const val COOLDOWN_MS = 600L

        const val PREFS_NAME = "unshort_prefs"
        const val KEY_ENABLED = "is_blocker_enabled"
        const val KEY_BLOCKED_COUNT = "blocked_count"

        // Known YouTube Shorts container View IDs
        private val SHORTS_VIEW_IDS = listOf(
            "com.google.android.youtube:id/reel_recycler",
            "com.google.android.youtube:id/reel_watch_fragment_root",
            "com.google.android.youtube:id/reel_player_page_container",
            "com.google.android.youtube:id/reel_progress_bar",
            "com.google.android.youtube:id/shorts_player_container"
        )
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName?.toString() != YOUTUBE_PACKAGE) return

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_ENABLED, true)) return

        val now = SystemClock.elapsedRealtime()
        if (now - lastActionTime < COOLDOWN_MS) return

        val rootNode = rootInActiveWindow ?: return

        val isShortsVisible = SHORTS_VIEW_IDS.any { viewId ->
            val nodes = rootNode.findAccessibilityNodeInfosByViewId(viewId)
            nodes != null && nodes.any { it.isVisibleToUser }
        }

        if (isShortsVisible) {
            lastActionTime = now
            val count = prefs.getInt(KEY_BLOCKED_COUNT, 0)
            prefs.edit().putInt(KEY_BLOCKED_COUNT, count + 1).apply()
            performGlobalAction(GLOBAL_ACTION_BACK)
        }
    }

    override fun onInterrupt() {
        // No cleanup needed
    }
}