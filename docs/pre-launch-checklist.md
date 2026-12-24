# قائمة التحقق النهائية قبل النشر (Pre-Launch Checklist)

المطوّر: Eslam Hafez · معرّف الحزمة: `com.eslam.privguard` · اسم التطبيق: بريف جارد / PrivGuard

## 1. الإعدادات التقنية والبرمجية (Android Studio)

• تحديث اسم التطبيق النهائي. تأكد أن android:label="بريف جارد" في ملف AndroidManifest.xml (وفي ملف strings.xml للنسخة الإنجليزية "PrivGuard").
• تغيير معرّف الحزمة (Package Name). المعرّف النهائي `com.eslam.privguard` باسم المطوّر Eslam Hafez.
• تعيين الأيقونة الرسمية. أيقونة بريف جارد بجميع المقاسات والخلفيات الدائرية (mipmap + adaptive icon).
• تفعيل التشفير وتقليص الحجم (R8 / ProGuard). تأكد أن isMinifyEnabled = true في وضع release مع إضافة قواعد الحفاظ على جداول قاعدة بيانات Room في ملف proguard-rules.pro حتى لا يتوقف التطبيق عند التشغيل:

```pro
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
```

• اختبار العمل بدون إنترنت. فعّل "وضع الطيران" على هاتفك وجرّب الفحص، الفلترة، وتصدير التقرير للتأكد من عمل كل الميزات بسلاسة تامة.

## 2. متطلبات لوحة تحكم المطورين (Google Play Console)

• صورة الغلاف المميزة (Feature Graphic). صورة عرضية بمقاس 1024x500 بكسل: `docs/store/feature-graphic-1024x500.png`.
• نموذج أمان البيانات (Data Safety Form). في قسم App content، أجب بـ "No" على سؤال جمع البيانات ومشاركتها مع أطراف ثالثة، لأن التطبيق محلي 100%.
• نموذج إفصاح الصلاحيات (QUERY_ALL_PACKAGES). تأكد من رفع فيديو اليوتيوب غير المدرج (30–60 ثانية) الذي يوضح ظهور نافذة الإفصاح (ProminentDisclosureDialog) ثم فحص التطبيقات والانتقال لإعدادات النظام.
• رابط سياسة الخصوصية. تأكد من أن الرابط عام ويعمل بدون الحاجة لتسجيل دخول، ويحتوي على اسم التطبيق بريف جارد (PrivGuard) وبريد الدعم الفني الخاص بك.

## 3. توليد ملف النشر النهائي (Signed App Bundle)

• من قائمة Build في Android Studio اختر Generate Signed Bundle / APK -> Android App Bundle (AAB).
• التوقيع النهائي بعد تجربة النسخة التجريبية: مفتاح توقيع باسم Eslam Hafez، وكلمة سره يدخلها المطوّر بنفسه بطريقة آمنة (مش في الشات)، ويُحفظ المفتاح في مكان آمن جدًا لأنه لازم لأي تحديثات مستقبلية.
