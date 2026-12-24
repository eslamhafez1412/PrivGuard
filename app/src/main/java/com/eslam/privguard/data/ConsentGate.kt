package com.eslam.privguard.data

import android.content.Context

/**
 * بوابة موافقة موحدة: لا يعمل أي فحص — واجهة أو خلفية — قبل موافقة
 * المستخدم على إفصاح الخصوصية. كل مسارات الفحص (MainActivity و
 * NewAppInstallReceiver) تتحقق من هنا، لا من نسخ متفرقة.
 */
object ConsentGate {
    private const val PREFS_NAME = "privacy_prefs"
    private const val KEY_ACCEPTED = "disclosure_accepted"

    fun isAccepted(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ACCEPTED, false)

    fun accept(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ACCEPTED, true)
            .apply()
    }
}
