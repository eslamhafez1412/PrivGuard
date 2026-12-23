# 🛡️ بريف جارد | PrivGuard (Offline Privacy & Permission Auditor)

*(تبديل اللغة / Switch Language: [العربية](#-النسخة-العربية) | [English](#-english-version))*

---

## 🇸🇦 النسخة العربية

### 📖 مقدمة المشروع
**بريف جارد (PrivGuard)** هو تطبيق أندرويد مفتوح المصدر يهدف إلى حماية خصوصية المستخدمين دون الحاجة للاتصال بالإنترنت أو مشاركة أي بيانات مع خوادم خارجية. يقوم التطبيق بفحص جميع التطبيقات المثبتة على الهاتف محليًا، وتحليل منطقية الصلاحيات الممنوحة لها مقارنة بتصنيفها الفعلي، بالإضافة إلى اكتشاف التطبيقات المهجورة التي لا تزال تملك صلاحيات وصول حساسة في الخلفية.

### ✨ المميزات الرئيسية
* **فحص محلي 100% (Offline-First):** تتم جميع العمليات داخل ذاكرة الهاتف دون جمع أو إرسال أي بيانات.
* **محرك التقييم الذكي (Smart Risk Scoring):** حساب درجة خطورة لكل تطبيق واكتشاف التناقض (مثل: لعبة تطلب قراءة الرسائل القصيرة SMS).
* **كاشف التطبيقات المهجورة:** دمج سجل الاستخدام (`UsageStatsManager`) لتنبيه المستخدم بالتطبيقات غير المستخدمة منذ أكثر من 30 يومًا.
* **المراقبة الفورية (Real-Time Monitor):** فحص تلقائي لأي تطبيق جديد فور تثبيته وإرسال إشعار تحذيري فوري.
* **قاعدة بيانات محلية (Room Database):** حفظ سجل الفحوصات ومراقبة التغييرات في الصلاحيات بمرور الوقت.
* **تصدير التقارير:** إنشاء ومشاركة تقرير نصي مفصل بحالة أمان الهاتف.

### 🗺️ خريطة هيكلية المشروع (Project Structure)
app/src/main/
├── java/com/example/privacyauditor/
│   ├── MainActivity.kt               # نقطة الدخول، إدارة الصلاحيات، وربط الشاشات
│   ├── SecurityScanner.kt            # المحرك الأساسي للفحص وتحليل التناقضات
│   ├── NewAppInstallReceiver.kt      # مستقبل الخلفية لمراقبة التطبيقات المثبتة حديثاً
│   ├── ReportExporter.kt             # مولد ومشارك تقارير الفحص النصية
│   ├── data/
│   │   └── AuditDatabase.kt          # قاعدة بيانات Room (Entity, DAO, Database)
│   └── ui/
│       ├── AuditScreen.kt            # شاشة عرض القائمة، البحث، والفلترة (Jetpack Compose)
│       ├── EnhancedDashboard.kt      # العداد الدائري لمؤشر الأمان والإحصائيات
│       └── DisclosureDialog.kt       # نافذة الإفصاح الإلزامية لمتجر Google Play
└── res/
    └── xml/
        └── file_paths.xml            # مسارات التخزين المؤقت لمشاركة التقارير

---

## 🇬🇧 English Version

### 📖 Introduction
**PrivGuard** is a privacy-focused Android application built with Kotlin and Jetpack Compose. It operates **100% offline** with zero external servers or tracking SDKs. The app audits all user-installed applications on the device, detects logical mismatches between an app's category and its granted permissions, and identifies abandoned apps that silently retain dangerous background permissions.

### ✨ Key Features
* **100% Offline-First:** All scanning and risk calculations happen strictly on-device.
* **Smart Risk Scoring Engine:** Evaluates permission weights and flags category mismatches (e.g., a game requesting `READ_SMS` or `READ_CONTACTS`).
* **Abandoned App Detector:** Uses `UsageStatsManager` to highlight apps unused for 30+ days that still hold sensitive permissions.
* **Real-Time Install Guard:** A `BroadcastReceiver` that automatically audits newly installed apps and triggers instant security notifications.
* **Local Persistence (Room):** Stores audit snapshots locally to track permission changes over time.
* **One-Click Report Export:** Generates and shares a clean `.txt` security audit report via Android's `FileProvider`.

### 🛠️ Tech Stack & Requirements
* **Language:** Kotlin 1.9+
* **UI Toolkit:** Jetpack Compose (Material 3)
* **Local Database:** Android Room
* **Minimum SDK:** Android 8.0 (API 26) | **Target SDK:** Android 14/15 (API 34+)

