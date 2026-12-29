package com.eslam.privguard

import android.Manifest
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * اختبارات وحدة لمعادلة درجة الخطورة.
 * الأوزان: SMS 35، ميكروفون 25، سجل المكالمات 25، كاميرا 20، موقع دقيق 20، جهات اتصال 15، تخزين/وسائط/غيرها 10.
 */
class RiskScoreTest {

    @Test
    fun `no permissions scores zero`() {
        assertEquals(0, calculateRiskScore(emptyList()))
    }

    @Test
    fun `single sms permission scores 35`() {
        assertEquals(35, calculateRiskScore(listOf(Manifest.permission.READ_SMS)))
    }

    @Test
    fun `camera and microphone score 45`() {
        assertEquals(
            45,
            calculateRiskScore(
                listOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            )
        )
    }

    @Test
    fun `typical social app scores 70`() {
        // كاميرا 20 + ميكروفون 25 + جهات اتصال 15 + تخزين 10
        assertEquals(
            70,
            calculateRiskScore(
                listOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.READ_CONTACTS,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                )
            )
        )
    }

    @Test
    fun `unknown permission falls back to 10`() {
        assertEquals(10, calculateRiskScore(listOf("android.permission.SOME_FUTURE_PERMISSION")))
    }

    @Test
    fun `call log and media permissions use expected weights`() {
        assertEquals(25, calculateRiskScore(listOf(Manifest.permission.READ_CALL_LOG)))
        assertEquals(
            30,
            calculateRiskScore(
                listOf(
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_MEDIA_AUDIO
                )
            )
        )
    }

    @Test
    fun `score is capped at 100`() {
        val all = listOf(
            Manifest.permission.READ_SMS,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.READ_EXTERNAL_STORAGE
        )
        // المجموع الخام 135، والسقف 100
        assertEquals(100, calculateRiskScore(all))
    }
}
