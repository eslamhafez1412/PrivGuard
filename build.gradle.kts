// ملف build.gradle.kts (على مستوى المشروع / Project Level)
// يحدد الإضافات الأساسية لـ Kotlin و Jetpack Compose وأداة معالجة الرموز KSP الخاصة بقاعدة بيانات Room
plugins {
    id("com.android.application") version "8.9.1" apply false
    id("org.jetbrains.kotlin.android") version "2.0.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.0" apply false
    id("com.google.devtools.ksp") version "2.0.0-1.0.21" apply false
}
