package com.eslam.privguard.data

import android.content.Context

/**
 * تشخيص تنبيه التثبيت الجديد: آخر حدث وسبب أي تخطي، محفوظ محليًا
 * ويُعرض في بطاقة «آخر تنبيه» عشان التجربة على الجهاز تبقى واضحة
 * بدل التخمين. ومنع تكرار الإشعار لنفس التثبيت.
 */
object AlertDiagnostics {
    private const val PREFS_NAME = "alert_diagnostics"
    private const val KEY_LAST_EVENT = "last_event"
    private const val KEY_LAST_TIME = "last_time"
    private const val KEY_NOTIFIED = "notified_installs"

    fun record(context: Context, event: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_LAST_EVENT, event)
            .putLong(KEY_LAST_TIME, System.currentTimeMillis())
            .apply()
    }

    fun lastEvent(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LAST_EVENT, "") ?: ""

    /** true أول مرة فقط لكل تثبيت (حزمة + وقت أول تثبيت). */
    fun markNotifiedIfNew(context: Context, packageName: String, firstInstallTime: Long): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = "$packageName@$firstInstallTime"
        val notified = prefs.getStringSet(KEY_NOTIFIED, emptySet()) ?: emptySet()
        if (key in notified) return false
        prefs.edit().putStringSet(KEY_NOTIFIED, notified + key).apply()
        return true
    }
}
