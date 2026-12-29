package com.eslam.privguard

import android.Manifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** اختبارات منطق الفحص الجديد: الاستخدام، فصل الصلاحيات، مؤشر النطاق. */
class AuditLogicTest {

    private val day = 86_400_000L
    private val now = 1_800_000_000_000L

    @Test
    fun `no usage access means unknown, never abandoned`() {
        val (state, days) = classifyUsage(now - 200 * day, now - 300 * day, now, false)
        assertEquals(UsageState.UNKNOWN, state)
        assertEquals(0L, days)
    }

    @Test
    fun `recently used app is active`() {
        val (state, days) = classifyUsage(now - 2 * day, now - 300 * day, now, true)
        assertEquals(UsageState.ACTIVE, state)
        assertEquals(2L, days)
    }

    @Test
    fun `not opened for 45 days is abandoned`() {
        val (state, days) = classifyUsage(now - 45 * day, now - 300 * day, now, true)
        assertEquals(UsageState.ABANDONED, state)
        assertEquals(45L, days)
    }

    @Test
    fun `usage access granted with zero lastTimeUsed returns unknown instead of guessing from install time`() {
        val (state, days) = classifyUsage(0L, now - 40 * day, now, true)
        assertEquals(UsageState.UNKNOWN, state)
        assertEquals(0L, days)
    }

    @Test
    fun `no usage record and no install time is unknown`() {
        val (state, days) = classifyUsage(0L, 0L, now, true)
        assertEquals(UsageState.UNKNOWN, state)
        assertEquals(0L, days)
    }

    @Test
    fun `requested and granted are split honestly`() {
        val requested = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.INTERNET
        )
        // الكاميرا ممنوحة (0x2)، الميكروفون مطلوب فقط
        val flags = intArrayOf(0x2, 0x0, 0x2)
        val sensitive = listOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        val (req, granted) = splitRequestedAndGranted(requested, flags, sensitive)
        assertEquals(sensitive, req)
        assertEquals(listOf(Manifest.permission.CAMERA), granted)
    }

    @Test
    fun `new app with nothing granted reports empty granted list`() {
        val (req, granted) = splitRequestedAndGranted(
            arrayOf(Manifest.permission.READ_SMS),
            intArrayOf(0x0),
            listOf(Manifest.permission.READ_SMS)
        )
        assertEquals(listOf(Manifest.permission.READ_SMS), req)
        assertEquals(emptyList<String>(), granted)
    }

    private fun result(score: Int, state: UsageState) = AppAuditResult(
        appName = "x", packageName = "x.x",
        dangerousPermissions = emptyList(), permissionCodes = emptyList(),
        riskScore = score, daysUnused = 0L, usageState = state
    )

    @Test
    fun `audit index without usage access reports 70 percent completeness`() {
        val index = computeAuditIndex(
            listOf(result(20, UsageState.UNKNOWN), result(40, UsageState.UNKNOWN)),
            usageAccessGranted = false
        )
        assertEquals(70, index.score) // 100 - متوسط 30
        assertEquals(70, index.completenessPercent)
        assertEquals(2, index.unknownUsageCount)
    }

    @Test
    fun `audit index completeness drops with unknown usage apps`() {
        val index = computeAuditIndex(
            listOf(result(0, UsageState.ACTIVE), result(0, UsageState.UNKNOWN)),
            usageAccessGranted = true
        )
        assertEquals(100, index.score)
        assertEquals(85, index.completenessPercent) // 100 - 30/2
    }

    @Test
    fun `installed after last scan is newly installed`() {
        assertTrue(isNewlyInstalledSince(now - day, now - 2 * day))
    }

    @Test
    fun `installed before last scan is not new`() {
        assertFalse(isNewlyInstalledSince(now - 5 * day, now - 2 * day))
    }

    @Test
    fun `first scan ever marks nothing as new`() {
        assertFalse(isNewlyInstalledSince(now - day, 0L))
    }

    @Test
    fun `empty audit index is 100 with full completeness when usage granted`() {
        val index = computeAuditIndex(emptyList(), usageAccessGranted = true)
        assertEquals(100, index.score)
        assertEquals(100, index.completenessPercent)
        assertEquals(0, index.scannedCount)
    }

    @Test
    fun `baseline falls back to own install time on first scan`() {
        assertEquals(now - 2 * day, effectiveAlertBaseline(0L, now - 2 * day))
        assertEquals(now - day, effectiveAlertBaseline(now - day, now - 2 * day))
    }

    @Test
    fun `requested but not granted new install still alerts`() {
        // خط الأساس من تثبيت بريف جارد، والتطبيق الجديد بعده ويطلب صلاحية حساسة
        val baseline = effectiveAlertBaseline(0L, now - 2 * day)
        assertTrue(shouldAlertNewInstall(now - day, baseline, requestedSensitiveCount = 1))
    }

    @Test
    fun `new install without sensitive requests does not alert`() {
        assertFalse(shouldAlertNewInstall(now - day, now - 2 * day, requestedSensitiveCount = 0))
    }

    @Test
    fun `app installed before baseline does not alert`() {
        assertFalse(shouldAlertNewInstall(now - 5 * day, now - 2 * day, requestedSensitiveCount = 2))
    }

    @Test
    fun `fresh install time accepts installs within 15 minutes and rejects old or future timestamps`() {
        val min = 60_000L
        assertTrue(isFreshInstallTime(now - 2 * min, now))
        assertTrue(isFreshInstallTime(now - 15 * min, now))
        assertFalse(isFreshInstallTime(now - 16 * min, now))
        assertFalse(isFreshInstallTime(now + 1_000L, now))
        assertFalse(isFreshInstallTime(0L, now))
    }
}
