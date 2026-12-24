package com.eslam.privguard.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eslam.privguard.R

/**
 * لوجو PrivGuard الحالي (نفس أصل أيقونة التشغيل) داخل التطبيق.
 * نستخدم طبقة المقدمة لأن ic_launcher أيقونة تكيفية XML لا يرسمها Compose مباشرة،
 * ونكبّرها قليلًا لقص هوامشها الشفافة فتملأ الإطار المدوّر من غير قص الدرع.
 * زخرفي بجانب الاسم المكتوب، فلا وصف محتوى.
 */
@Composable
fun PrivGuardLogo(size: Dp = 40.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(percent = 22))
    ) {
        Image(
            painter = painterResource(R.mipmap.ic_launcher_foreground),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .scale(1.42f)
        )
    }
}
