package com.eslam.privguard

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * مبدّل لغة داخل التطبيق نفسه: الاختيار يتحفظ في SharedPreferences
 * ويُطبَّق على سياق النشاط والإشعارات والتقرير، من غير الاعتماد على لغة الهاتف.
 */
object AppLanguage {
    private const val PREFS = "privacy_prefs"
    private const val KEY = "app_language"

    /** اللغة الحالية: المحفوظة، أو لغة النظام عند أول تشغيل (عربي/إنجليزي فقط). */
    fun current(context: Context): String {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null)
        if (saved == "ar" || saved == "en") return saved
        val system = Locale.getDefault().language
        return if (system == "ar") "ar" else "en"
    }

    fun set(context: Context, language: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, language).apply()
    }

    fun toggle(context: Context): String {
        val next = if (current(context) == "ar") "en" else "ar"
        set(context, next)
        return next
    }

    /** سياق ملفوف بلغة التطبيق المختارة لقراءة strings.xml الصحيحة. */
    fun wrap(context: Context): Context {
        val locale = Locale(current(context))
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return context.createConfigurationContext(config)
    }
}
