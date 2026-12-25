import java.util.Properties

// ملف build.gradle.kts (على مستوى التطبيق / Module :app)
// جميع الاعتماديات المطلوبة لتشغيل Jetpack Compose (Material 3)، وRoom Database، وKotlin Coroutines،
// مع إعدادات التوافق مع أندرويد 8 إلى أندرويد 16
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

// بيانات توقيع الإصدار النهائي تُقرأ من keystore.properties المحلي فقط.
// الملف ده ومفتاح التوقيع برّه المستودع (في .gitignore)، وكلمة السر يدخلها
// المطوّر Eslam Hafez بنفسه. من غير الملف بناء debug يشتغل عادي، وبناء
// release يطلع غير موقّع لحد ما المفتاح يجهز.
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
val hasReleaseSigning = keystorePropertiesFile.exists()
if (hasReleaseSigning) {
    keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
}

android {
    // معرّف الحزمة النهائي باسم المطوّر Eslam Hafez
    namespace = "com.eslam.privguard"
    compileSdk = 36
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    defaultConfig {
        applicationId = "com.eslam.privguard"
        // مصفوفة CI تبني بقيم minSdk مختلفة للتحقق من التوافق؛ الافتراضي 26
        minSdk = (project.findProperty("privguard.minSdk") as String?)?.toIntOrNull() ?: 26
        targetSdk = 36
        versionCode = 22
        versionName = "1.4.7"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    // نواة أندرويد و Kotlin
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.4")
    implementation("androidx.activity:activity-compose:1.9.1")

    // Jetpack Compose & Material 3
    val composeBom = platform("androidx.compose:compose-bom:2024.08.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // قاعدة بيانات Room المحلية
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    // مكتبة Coroutines للعمليات غير المتزامنة
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // اختبارات وحدة لمعادلة الخطورة
    testImplementation("junit:junit:4.13.2")
}
