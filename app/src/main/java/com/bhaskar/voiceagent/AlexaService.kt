package com.bhaskar.voiceagent

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AlexaService : AccessibilityService() {

    companion object {
        var instance: AlexaService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    fun lockScreen(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
    }

    fun goHome(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_HOME)
    }

    fun goBack(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_BACK)
    }

    fun clickFirstVideoResult(): Boolean {
        val root = rootInActiveWindow ?: return false
        val found = findFirstClickableWithDescription(root)
        if (found != null) {
            var target: AccessibilityNodeInfo? = found
            while (target != null) {
                if (target.isClickable && target.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                    return true
                }
                target = target.parent
            }
        }
        return false
    }

    private fun findFirstClickableWithDescription(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val desc = node.contentDescription?.toString() ?: ""
        val txt = node.text?.toString() ?: ""
        val all = desc + " " + txt
        if (all.length > 15 &&
            (all.contains("Play video", true) || all.contains("वीडियो चलाएं") ||
                all.contains("minutes", true) || all.contains("मिनट") ||
                all.contains("seconds", true) || all.contains("सेकंड") ||
                all.contains("views", true) || all.contains("व्यू") ||
                all.contains("ago", true) || all.contains("पहले"))) {
            return node
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val result = findFirstClickableWithDescription(child)
            if (result != null) return result
        }
        return null
    }

    fun toggleSwitchWanted(wantOn: Boolean): Boolean {
        val root = rootInActiveWindow ?: return false
        val switches = ArrayList<AccessibilityNodeInfo>()
        collectSwitches(root, switches)
        for (sw in switches) {
            if (sw.isChecked != wantOn) {
                var target: AccessibilityNodeInfo? = sw
                while (target != null && !target.isClickable) {
                    target = target.parent
                }
                if (target != null && target.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                    return true
                }
            } else {
                return true
            }
        }
        return false
    }

    private fun collectSwitches(node: AccessibilityNodeInfo, out: MutableList<AccessibilityNodeInfo>) {
        val cls = node.className?.toString() ?: ""
        if (node.isCheckable && (cls.contains("Switch") || cls.contains("Toggle") || cls.contains("CheckBox"))) {
            out.add(node)
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            collectSwitches(child, out)
        }
    }
}
