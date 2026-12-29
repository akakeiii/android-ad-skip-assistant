package cn.local.adskip

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.util.ArrayDeque
import java.util.Locale

class AdSkipAccessibilityService : AccessibilityService() {

    private var lastActionAt = 0L
    private var lastAttemptKey = ""

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> Unit
            else -> return
        }

        val now = SystemClock.elapsedRealtime()
        if (now - lastActionAt < ACTION_COOLDOWN_MS) return

        val root = rootInActiveWindow ?: return

        try {
            val packageName = event.packageName?.toString().orEmpty()
            val candidate = findClickableSkipTarget(root) ?: return

            try {
                val key = "$packageName:${candidate.viewIdResourceName}:${candidate.text}"

                if (key == lastAttemptKey &&
                    now - lastActionAt < REPEAT_GUARD_MS
                ) return

                if (candidate.isVisibleToUser &&
                    candidate.isEnabled &&
                    candidate.isClickable
                ) {
                    if (candidate.performAction(
                            AccessibilityNodeInfo.ACTION_CLICK
                        )
                    ) {
                        lastActionAt = now
                        lastAttemptKey = key
                    }
                }
            } finally {
                candidate.recycle()
            }
        } finally {
            root.recycle()
        }
    }

    private fun isSkipLabel(raw: String?): Boolean {
        if (raw.isNullOrBlank()) return false

        val value = normalize(raw)

        // 支持：跳过、跳过广告、跳过02、跳过广告02
        if (Regex("^跳过(?:广告)?\\d{0,3}(?:秒)?$")
                .matches(value)
        ) return true

        // 支持：skip、skip02、skipad02
        if (Regex("^skip(?:ad)?\\d{0,3}$")
                .matches(value)
        ) return true

        return value in setOf(
            "关闭广告",
            "closead"
        )
    }

    private fun findClickableSkipTarget(
        root: AccessibilityNodeInfo
    ): AccessibilityNodeInfo? {

        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(AccessibilityNodeInfo.obtain(root))

        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()

            val labelMatches = isSkipLabel(
                node.text?.toString()
            ) || isSkipLabel(
                node.contentDescription?.toString()
            )

            if (labelMatches && node.isVisibleToUser) {
                val clickable = findClickableAncestor(node)
                node.recycle()

                while (queue.isNotEmpty()) {
                    queue.removeFirst().recycle()
                }

                if (clickable != null) return clickable
                continue
            }

            if (node.childCount > 0 && node.isVisibleToUser) {
                for (index in 0 until node.childCount) {
                    node.getChild(index)?.let {
                        queue.addLast(it)
                    }
                }
            }

            node.recycle()
        }

        return null
    }

    private fun findClickableAncestor(
        start: AccessibilityNodeInfo
    ): AccessibilityNodeInfo? {

        var current: AccessibilityNodeInfo? =
            AccessibilityNodeInfo.obtain(start)

        var depth = 0

        while (current != null && depth < MAX_ANCESTOR_DEPTH) {
            if (current.isClickable &&
                current.isEnabled &&
                current.isVisibleToUser
            ) {
                return current
            }

            val parent = current.parent
            current.recycle()
            current = parent
            depth++
        }

        current?.recycle()
        return null
    }

    private fun normalize(value: String): String =
        value.trim()
            .lowercase(Locale.ROOT)
            .replace(" ", "")
            .replace("　", "")

    override fun onInterrupt() = Unit

    companion object {
        private const val ACTION_COOLDOWN_MS = 650L
        private const val REPEAT_GUARD_MS = 1800L
        private const val MAX_ANCESTOR_DEPTH = 6
    }
}
