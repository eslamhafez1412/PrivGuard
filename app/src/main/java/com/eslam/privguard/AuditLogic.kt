package com.eslam.privguard

import java.util.concurrent.TimeUnit

/** حالة استخدام تطبيق: نشط، مهجور، أو غير معروف (لا سجل متاح). */
enum class UsageState { ACTIVE, ABANDONED, UNKNOWN }

/**
 * تصنيف استخدام تطبيق واحد بصدق:
 * - بلا صلاحية سجل الاستخدام: UNKNOWN دائمًا، لا مهجور ولا نشط جزافًا.
 * - بسجل استخدام: آخر فتح معروف => الأيام منه.
 * - بلا سجل فتح حتى مع توفر الصلاحية (lastTimeUsed == 0) => UNKNOWN إلى 0 صراحةً؛
 *   لا تخمين أبدًا من تاريخ التثبيت (firstInstallTime).
 */
fun classifyUsage(
    lastTimeUsed: Long,
    @Suppress("UNUSED_PARAMETER") firstInstallTime: Long,
    now: Long,
    usageAccessGranted: Boolean,
    abandonedThresholdDays: Long = 30L
): Pair<UsageState, Long> {
    if (!usageAccessGranted || lastTimeUsed <= 0L) return UsageState.UNKNOWN to 0L
    val days = TimeUnit.MILLISECONDS.toDays((now - lastTimeUsed).coerceAtLeast(0L))
    val state = if (days >= abandonedThresholdDays) UsageState.ABANDONED else UsageState.ACTIVE
    return state to days
}

/**
 * التحقق من حداثة وقت التثبيت عند استلام بث PACKAGE_ADDED:
 * يجب أن يكون صالحًا، غير مستقبلي، وخلال 15 دقيقة من الوقت الحالي،
 * لتجاهل النوايا المزوّرة المرسلة لتطبيقات قديمة.
 */
fun isFreshInstallTime(
    firstInstallTime: Long,
    now: Long,
    maxAgeMs: Long = TimeUnit.MINUTES.toMillis(15)
): Boolean = firstInstallTime > 0L && firstInstallTime <= now && (now - firstInstallTime) <= maxAgeMs

/**
 * فصل الصلاحيات الحساسة المطلوبة عن الممنوحة فعليًا.
 * [requestedFlags] هي PackageInfo.requestedPermissionsFlags؛ العلم
 * REQUESTED_PERMISSION_GRANTED = 0x2. المطلوبة تشمل الممنوحة وغير الممنوحة.
 */
fun splitRequestedAndGranted(
    requestedPermissions: Array<String>,
    requestedFlags: IntArray?,
    sensitivePermissions: Collection<String>
): Pair<List<String>, List<String>> {
    val requested = mutableListOf<String>()
    val granted = mutableListOf<String>()
    requestedPermissions.forEachIndexed { index, perm ->
        if (perm in sensitivePermissions) {
            requested.add(perm)
            val isGranted = requestedFlags != null && index < requestedFlags.size &&
                (requestedFlags[index] and GRANTED_FLAG) != 0
            if (isGranted) granted.add(perm)
        }
    }
    return requested to granted
}

private const val GRANTED_FLAG = 0x00000002 // PackageInfo.REQUESTED_PERMISSION_GRANTED

/** مؤشر نطاق الفحص: درجة واكتمال، لا ادعاء أمان هاتف شامل. */
data class AuditIndex(
    /** 100 ناقص متوسط خطورة التطبيقات المفحوصة (المثبتة من المستخدم فقط). */
    val score: Int,
    /** اكتمال الفحص: فحص الصلاحيات 70% + سجل الاستخدام 30% عند توفره. */
    val completenessPercent: Int,
    val scannedCount: Int,
    val unknownUsageCount: Int
)

fun computeAuditIndex(results: List<AppAuditResult>, usageAccessGranted: Boolean): AuditIndex {
    val score = if (results.isEmpty()) {
        100
    } else {
        (100 - results.map { it.riskScore }.average().toInt()).coerceIn(0, 100)
    }
    val unknown = results.count { it.usageState == UsageState.UNKNOWN }
    val completeness = when {
        !usageAccessGranted -> 70
        results.isEmpty() -> 100
        else -> 100 - (unknown * 30 / results.size)
    }
    return AuditIndex(
        score = score,
        completenessPercent = completeness.coerceIn(0, 100),
        scannedCount = results.size,
        unknownUsageCount = unknown
    )
}

/**
 * مسار احتياطي لتنبيه التثبيت: لو بث PACKAGE_ADDED اتحجب (قيود خلفية
 * ColorOS مثلًا)، عند فتح التطبيق نكتشف ما ثُبّت منذ آخر فحص.
 * أول فحص (لا وقت سابق) لا يعتبر كل شيء جديدًا.
 */
fun isNewlyInstalledSince(firstInstallTime: Long, lastScanTime: Long): Boolean =
    lastScanTime > 0L && firstInstallTime > lastScanTime

/**
 * خط أساس الاكتشاف الاحتياطي: آخر فحص إن وُجد، وإلا وقت تثبيت
 * بريف جارد نفسه. من غير ده، أول فحص بعد إعادة تثبيت كان بيعتبر
 * لا شيء جديدًا ويمسح أثر أي تطبيق ثُبّت قبل أول فتح.
 */
fun effectiveAlertBaseline(lastScanTime: Long, ownFirstInstallTime: Long): Long =
    if (lastScanTime > 0L) lastScanTime else ownFirstInstallTime

/** تنبيه جديد: ثُبّت بعد خط الأساس ويطلب صلاحية حساسة ولو لم تُمنح بعد. */
fun shouldAlertNewInstall(
    firstInstallTime: Long,
    baseline: Long,
    requestedSensitiveCount: Int
): Boolean =
    baseline > 0L && firstInstallTime > baseline && requestedSensitiveCount > 0
