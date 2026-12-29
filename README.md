<div align="center">

<img src="docs/store/app-icon-512.png" alt="PrivGuard app icon" width="160" />

# PrivGuard — بريف جارد

**Permission Auditor · مدقق الخصوصية والصلاحيات**
[![Android CI](https://github.com/eslamhafez1412/PrivGuard/actions/workflows/android.yml/badge.svg)](https://github.com/eslamhafez1412/PrivGuard/actions/workflows/android.yml)
[![License: GPL v3](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-green.svg)](https://github.com/eslamhafez1412/PrivGuard/releases/tag/v1.4.0)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-purple.svg)](https://kotlinlang.org)
[![Release](https://img.shields.io/github/v/release/eslamhafez1412/PrivGuard)](https://github.com/eslamhafez1412/PrivGuard/releases/tag/v1.4.0)
Local-first Android privacy auditor — on-device scanning, no servers, no tracking. No internet permission; an in-app Updates link opens your browser.
مدقق خصوصية لأندرويد يعمل محليًا — دون خوادم ودون تتبع. بلا صلاحية إنترنت؛ لينك التحديثات جوه التطبيق يفتح متصفحك.

[العربية](#-النسخة-العربية) · [English](#-english-version)

![PrivGuard feature graphic](docs/store/feature-graphic-1024x500.png)

</div>

| | |
|---|---|
| Developer / المطوّر | **Eslam Hafez** |
| Package / معرّف الحزمة | `com.eslam.privguard` |
| Platform / المنصة | Android 8.0+ (API 26+) |
| Internet / الإنترنت | None — no `INTERNET` permission; Updates link opens your browser / لا توجد صلاحية إنترنت؛ لينك التحديثات يفتح متصفحك |
| License / الترخيص | [GNU GPL v3 (GPL-3.0)](LICENSE) |

---

## 🇸🇦 النسخة العربية

### ما هو بريف جارد؟

بريف جارد تطبيق أندرويد مفتوح المصدر يفحص التطبيقات المثبتة على هاتفك **محليًا بالكامل**، ويترجم صلاحياتها الحساسة إلى لغة بسيطة، ويحسب درجة خطورة لكل تطبيق، وينبّهك بالتطبيقات المهجورة التي ما زالت تحتفظ بصلاحيات خطيرة في الخلفية — ثم ينقلك بلمسة واحدة إلى إعدادات النظام لتلغي الصلاحية بنفسك.

لا حسابات، لا خوادم، لا إعلانات، لا أدوات تتبع. التطبيق لا يطلب كلمة سر ولا توكن أبدًا، لا توجد فيه صلاحية إنترنت من الأساس، ولينك التحديثات يفتح متصفحك، ولا تغادر أي بيانات جهازك.

### المميزات

- **فحص صلاحيات محلي 100%**: قراءة التطبيقات المثبتة (غير النظامية) وصلاحياتها الحساسة الممنوحة فعليًا عبر `PackageManager`، مع شرح بسيط لكل صلاحية ودرجة خطورة من 0 إلى 100.
- **مؤشر فحص ولوحة ملخص**: مؤشر يعكس نطاق الفحص الحقيقي (تطبيقاتك المثبتة فقط، تطبيقات النظام مستثناة) مع نسبة اكتمال الفحص — غياب سجل الاستخدام يقلل الاكتمال — وعدد التطبيقات عالية الخطورة والمهجورة، وقائمة مرتبة من الأعلى خطورة للأقل مع بحث وفلاتر (الكل / خطر مرتفع / مهجورة / كاميرا وميكروفون). المؤشر مش ادعاء أمان هاتف شامل.
- **كاشف التطبيقات المهجورة**: باستخدام سجل الاستخدام (`UsageStatsManager`) لاكتشاف التطبيقات غير المفتوحة منذ 30 يومًا أو أكثر وما زالت تملك صلاحيات حساسة، مع رفع درجة خطورتها. التطبيق اللي لا سجل استخدام له حالته «غير معروف» صراحة، لا مهجور ولا نشط جزافًا. إن رفضت تفعيل سجل الاستخدام يعمل الفحص الأساسي عاديًا وتظهر بطاقة تنبيه أعلى الشاشة.
- **كشف تناقض الفئة**: مقارنة فئة التطبيق (`ApplicationInfo.category`) بصلاحياته — مثل لعبة أو تطبيق وسائط يطلب قراءة الرسائل القصيرة أو جهات الاتصال.
- **بوابة موافقة موحدة**: نافذة إفصاح في أول تشغيل تشرح ما يقرأه التطبيق ولماذا، ولا يعمل أي فحص قبل موافقتك — بما فيه فحص الخلفية عند تثبيت تطبيق جديد.
- **مراقبة التطبيقات الجديدة**: فحص لأي تطبيق يُثبَّت حديثًا فعلاً (يُتحقق من حداثة التثبيت، ويُتجاهل أي بث مزوَّر لتطبيق قديم) عند وصول بث التثبيت، وإشعار يفصل الصلاحيات المطلوبة عن الممنوحة فعليًا (لا يدّعي منحًا لم يحدث)، وشارة «جديد» داخل التطبيق. ولو حُجب بث التثبيت في الخلفية (قيود بعض الواجهات مثل ColorOS)، مسار احتياطي عند فتح التطبيق يكتشف ما ثُبّت منذ آخر فحص ويعرضه كتنبيه جديد؛ لذلك لا يوجد وعد بوصول الإشعار قبل فتح التطبيق.
- **سجل محلي (Room)**: حفظ نتائج الفحوصات على الجهاز لاكتشاف التطبيقات الجديدة أو التي تغيّرت صلاحياتها بعد تحديث.
- **تصدير تقرير**: إنشاء تقرير نصي نظيف بمؤشر الفحص ونطاقه ومشاركته عبر `FileProvider`.
- **عربي / English**: مبدّل لغة داخل التطبيق نفسه يحفظ اختيارك، مع دعم كامل لاتجاه RTL في العربية.
- **إلغاء بلمسة واحدة**: زر «مراجعة وإلغاء الصلاحيات» ينقلك مباشرة لصفحة إعدادات التطبيق في نظام أندرويد.

### الصلاحيات التي يطلبها بريف جارد نفسه

ثلاث صلاحيات فقط، وكلها لسبب معلن:

| الصلاحية | لماذا؟ |
|---|---|
| `QUERY_ALL_PACKAGES` | قراءة قائمة التطبيقات المثبتة وصلاحياتها — هذا هو جوهر عمل المدقق. |
| `PACKAGE_USAGE_STATS` | معرفة آخر مرة فُتح فيها كل تطبيق لاكتشاف التطبيقات المهجورة. اختيارية: بدونها يعمل الفحص الأساسي. |
| `POST_NOTIFICATIONS` | إشعار عند اكتشاف تطبيق جديد بصلاحيات حساسة (أندرويد 13+). قد يظهر عند فتح التطبيق إذا حُجب بث التثبيت في الخلفية، ولا يوجد وعد بوصوله قبل الفتح. |

**لا توجد صلاحية `INTERNET`** — لينك «التحديثات» جوه التطبيق يفتح صفحة أحدث إصدار في متصفحك، ولا جمع بيانات، ولا مشاركة مع أي طرف ثالث. كل المعالجة والحفظ على جهازك فقط.

### حدود صادقة

- أندرويد يمنع أي تطبيق من إلغاء صلاحيات تطبيق آخر برمجيًا؛ بريف جارد يكشف وينبّه وينقلك لصفحة الإعدادات، والإلغاء الفعلي بيدك أنت.
- لا يستطيع بريف جارد سرد التطبيقات المرتبطة بحسابك على Google أو Facebook أو إلغاء وصولها تلقائيًا — لا توجد واجهة برمجية عامة تسمح بذلك لتطبيق خارجي. إلغاء وصول تطبيقات الحسابات يتم من الصفحات الرسمية لGoogle وMeta بنفسك.
- إلغاء صلاحية يوقف الوصول المستقبلي، ولا يضمن حذف بيانات وصلت للتطبيق قبل الإلغاء.
- درجة الخطورة تقدير إرشادي مبني على أوزان الصلاحيات وعوامل مثل الهجر وتناقض الفئة، وليست حكمًا نهائيًا على نية أي تطبيق.

### آلية العمل

```text
[تشغيل التطبيق]
       │
       ▼
[إفصاح الخصوصية والموافقة] ──(رفض)──► [إغلاق التطبيق]
       │ (موافقة)
       ▼
[SecurityScanner: قراءة التطبيقات عبر PackageManager]
       │
       ├──► تحليل الصلاحيات الحساسة الممنوحة وحساب درجة الخطورة
       ├──► مقارنة الصلاحيات مع فئة التطبيق (كشف التناقض)
       └──► دمج سجل الاستخدام (تحديد المهجور 30 يومًا فأكثر)
       │
       ▼
[حفظ النتائج في Room] ──► [عدّاد الأمان والقائمة في Jetpack Compose]
       │
       ▼
[بحث / فلترة / تصدير تقرير / الانتقال لإعدادات النظام لإلغاء الصلاحية]
```

![رسم المعمارية](docs/architecture-diagram.png)

### إزاي بنحسب درجة الخطورة؟

كل صلاحية حساسة ممنوحة لها وزن: قراءة الرسائل 35، الميكروفون 25، سجل المكالمات 25، الكاميرا 20، الموقع الدقيق 20، جهات الاتصال 15، والتخزين والصور والفيديو والصوت 10 لكل منها. مجموع الأوزان هو الدرجة بحد أقصى 100، ويُضاف 25 لو التطبيق مهجور من 30 يوم أو أكثر ولسه محتفظ بصلاحياته، و15 لو فئة التطبيق متناقضة مع صلاحياته (زي لعبة تطلب قراءة الرسائل). الدرجة تقدير إرشادي يساعدك ترتب المراجعة، مش حكم نهائي على نية أي تطبيق.

### إيه اللي التطبيق مش بيعمله؟

- مش بيلغي صلاحيات أي تطبيق بنفسه؛ أندرويد يمنع ده، فبينقلك لصفحة إعدادات التطبيق وتلغي بنفسك.
- مش بيسرد التطبيقات المرتبطة بحسابك على Google أو Facebook ولا بيلغي وصولها؛ لا توجد واجهة رسمية لكده، والإلغاء من صفحاتهم الرسمية بنفسك.
- مش بيجمع بيانات ولا يبعتها لأي خادم؛ مفيش صلاحية إنترنت أصلًا؛ لينك التحديثات يفتح متصفحك.
- مش بيطلب كلمة سر أو توكن، ومش بديل عن حكمك: الدرجة إرشادية.
- إلغاء صلاحية يوقف الوصول اللي جاي، ومش بيضمن حذف بيانات وصلت للتطبيق قبل الإلغاء.

### التثبيت والتحديثات

- **المصدر الرسمي الوحيد:** [GitHub Releases](https://github.com/eslamhafez1412/PrivGuard/releases) — نزّل أحدث APK من هناك.
- **تحديثات تلقائية بـ Obtainium:** استورد ملف [`privguard-obtainium.json`](privguard-obtainium.json) في تطبيق Obtainium، أو افتح [رابط الإضافة المباشر](obtainium://app/%7B%22id%22%3A%22com.eslam.privguard%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Feslamhafez1412%2FPrivGuard%22%2C%22author%22%3A%22Eslam%20Hafez%22%2C%22name%22%3A%22PrivGuard%22%7D) بعد تثبيت Obtainium، أو أضف يدويًا: Add App ثم الصق `https://github.com/eslamhafez1412/PrivGuard`.
- **بصمة SHA-256:** منشورة في ملاحظات كل إصدار على صفحة GitHub Releases. مثال موثق لإصدار v1.4.4 (`PrivGuard-v1.4.4-release.apk`): `61f90ef78debec679bf0e2e77bd147b1af1c0d05f3838eff898bd09fba4fb1d4`

### التحقق من SHA-256

نزّل ملف الـAPK من صفحة الإصدار، واحسب بصمته بأمر `sha256sum PrivGuard-vX.Y.Z-release.apk` على لينكس/ماك أو `Get-FileHash` على ويندوز (استبدل X.Y.Z برقم الإصدار الذي نزّلته)، وقارنها بالبصمة المنشورة في ملاحظات الإصدار نفسه؛ لازم يتطابقوا حرفيًا.

### الكود المصدري والبناء

الكود كامل هنا: https://github.com/eslamhafez1412/PrivGuard — للبناء: JDK 17 وAndroid SDK، ثم `./gradlew assembleDebug` ويخرج الـAPK التجريبي في `app/build/outputs/apk/debug/app-debug.apk`.

### البناء والتشغيل

المتطلبات: JDK 17 وAndroid SDK (أو Android Studio).

```bash
git clone <repository-url>
cd <repository-folder>
./gradlew assembleDebug
```

يخرج ملف APK التجريبي في:

```text
app/build/outputs/apk/debug/app-debug.apk
```

وللتثبيت المباشر على هاتف موصّل مع تفعيل تصحيح USB:

```bash
./gradlew installDebug
```

على ويندوز استخدم `gradlew.bat` بدل `./gradlew`.

### هيكل المشروع

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/eslam/privguard/
│   ├── MainActivity.kt               # نقطة الدخول واستضافة الواجهة فقط
│   ├── AppLanguage.kt                # مبدّل اللغة عربي/English داخل التطبيق
│   ├── SecurityScanner.kt            # محرك الفحص ودرجات الخطورة وكشف التناقض والهجر
│   ├── AuditLogic.kt                 # منطق نقي: الاستخدام/الفصل/مؤشر النطاق
│   ├── NewAppInstallReceiver.kt      # مراقبة التطبيقات المثبتة حديثًا والتنبيه
│   ├── InstallNotifier.kt            # إشعار التطبيق الجديد (مطلوبة/ممنوحة)
│   ├── ReportExporter.kt             # إنشاء ومشاركة تقرير الفحص النصي
│   ├── data/
│   │   ├── AuditDatabase.kt          # قاعدة بيانات Room المحلية
│   │   ├── AuditRepository.kt        # الفحص والحفظ والمسار الاحتياطي
│   │   └── ConsentGate.kt            # بوابة الموافقة الموحدة
│   └── ui/
│       ├── AuditScreen.kt            # قائمة التطبيقات وبطاقات الخطورة
│       ├── AuditViewModel.kt         # حالة الشاشة والبحث والفلترة
│       ├── EnhancedDashboard.kt      # مؤشر الفحص ونطاقه والإحصائيات
│       ├── DisclosureDialog.kt       # نافذة إفصاح الخصوصية قبل الفحص
│       └── Theme.kt                  # ألوان هوية بريف جارد
└── res/
    ├── values/strings.xml            # النصوص الإنجليزية
    ├── values-ar/strings.xml         # النصوص العربية
    └── xml/file_paths.xml            # مسارات مشاركة التقرير عبر FileProvider

docs/
├── architecture-diagram.png          # رسم المعمارية
├── store-listing.md                  # وصف متجر Google Play
├── pre-launch-checklist.md           # قائمة التحقق قبل الإطلاق
└── store/
    ├── app-icon-512.png              # أيقونة المتجر 512×512
    └── feature-graphic-1024x500.png  # غلاف المتجر 1024×500
```

### التقنيات

- Kotlin 2.0 وJetpack Compose (Material 3)
- Room 2.6.1 للحفظ المحلي، وKotlin Coroutines
- `minSdk 26` (أندرويد 8.0) · `targetSdk 36` · `compileSdk 36`
- Gradle Wrapper 8.13 وAndroid Gradle Plugin 8.9.1

---

## 🇬🇧 English Version

### What is PrivGuard?

PrivGuard is an open-source Android app that audits the apps installed on your phone **entirely on-device**. It translates their sensitive permissions into plain language, scores each app's risk, flags abandoned apps that still hold dangerous background permissions, and takes you in one tap to system settings so you can revoke access yourself.

No accounts, no servers, no ads, no tracking SDKs. PrivGuard never asks for a password or token, and it has no internet permission at all; the in-app Updates link opens your browser — no data ever leaves your device.

### Features

- **100% local permission audit**: reads installed non-system apps and their actually granted sensitive permissions via `PackageManager`, with a plain-language explanation and a 0–100 risk score per app.
- **Audit index and summary dashboard**: an index reflecting the real audit scope (your user-installed apps only, system apps excluded) with a scan-completeness percentage — missing usage access lowers completeness — plus counts of high-risk and abandoned apps and a risk-sorted list with search and filters (All / High risk / Abandoned / Camera & Mic). The index is not a whole-phone safety claim.
- **Abandoned-app detector**: uses usage history (`UsageStatsManager`) to flag apps not opened for 30+ days that still hold sensitive permissions, boosting their risk score. An app with no usage record is explicitly "unknown", never guessed abandoned or active. If you decline usage access, the basic audit still works and a warning card appears at the top.
- **Category-mismatch detection**: compares each app's category (`ApplicationInfo.category`) with its permissions — for example, a game or media app requesting SMS or contacts access.
- **Unified consent gate**: a first-launch disclosure explains what the app reads and why; no scan runs before you agree — including the background new-install check.
- **New-install monitor**: audits genuinely newly installed apps (install recency is verified, and a spoofed broadcast for an old app is ignored) when the install broadcast is delivered and sends a notification that separates requested permissions from actually granted ones (never claiming a grant that has not happened), with a "NEW" badge in-app. If the background install broadcast is blocked (some OEM skins such as ColorOS), a fallback on app open detects what was installed since the last scan and surfaces it as a new alert; there is no promise that the notification arrives before the app is opened.
- **Local history (Room)**: stores audit snapshots on-device to detect new apps or permission changes after updates.
- **Report export**: generates a clean text security report and shares it through `FileProvider`.
- **Arabic / English**: an in-app language switcher that remembers your choice, with full RTL support for Arabic.
- **One-tap revocation route**: the "Review & Revoke Permissions" button opens the app's system settings page directly.

### Permissions PrivGuard itself requests

Only three, each with a stated reason:

| Permission | Why? |
|---|---|
| `QUERY_ALL_PACKAGES` | Reading the installed-app list and their permissions — the core of the audit. |
| `PACKAGE_USAGE_STATS` | Knowing when each app was last opened, to detect abandoned apps. Optional: the basic audit works without it. |
| `POST_NOTIFICATIONS` | Alert when a new app with sensitive permissions is detected (Android 13+). It may appear when PrivGuard is opened if the background install broadcast was blocked; delivery before opening is not promised. |

**There is no `INTERNET` permission** — the in-app Updates link opens the latest release page in your browser, with no data collection, and no sharing with third parties. All processing and storage stay on your device.

### Honest limits

- Android does not allow any app to programmatically revoke another app's permissions. PrivGuard detects, warns, and routes you to system settings — the actual revocation is yours.
- PrivGuard cannot list apps connected to your Google or Facebook account or revoke their access automatically; no public API allows an external app to do that. Account-level access must be revoked by you on the official Google and Meta pages.
- Revoking a permission stops future access; it does not guarantee deletion of data an app already received.
- The risk score is an advisory estimate based on permission weights and factors such as abandonment and category mismatch — not a final verdict on any app's intent.

### How it works

1. **Unified consent gate** — first launch shows the privacy disclosure; declining closes the app, and no background scan runs before consent either.
2. **Scan** — `SecurityScanner` queries `PackageManager` for non-system apps and their granted sensitive permissions.
3. **Analysis** — permission weights produce a risk score; category mismatch and 30+ days of non-use raise it further.
4. **Local storage & UI** — results are saved in Room and shown in a Jetpack Compose dashboard and risk list.
5. **Action** — search, filter, export a report, or jump to system settings to revoke.
6. **Background guard + fallback** — `NewAppInstallReceiver` audits new installations when the install broadcast is delivered; if that broadcast is blocked, opening the app detects installs since the last scan. State lives in `AuditViewModel`, data in `AuditRepository`.

![Architecture diagram](docs/architecture-diagram.png)

### How is the risk score calculated?

Each granted sensitive permission has a weight: SMS 35, microphone 25, call log 25, camera 20, fine location 20, contacts 15, and storage/images/video/audio 10 each. The score is the sum, capped at 100, plus 25 if the app is abandoned for 30+ days while keeping its permissions, and plus 15 if the app category mismatches its permissions (e.g. a game asking to read SMS). The score is an advisory estimate to help you prioritise review, not a final verdict on any app's intent.

### What PrivGuard does not do

- It does not revoke other apps' permissions itself; Android forbids that, so it takes you to the app's system settings to revoke manually.
- It does not list or revoke apps connected to your Google or Facebook account; no official API allows that — revoke from their official pages yourself.
- It collects and sends no data anywhere; there is no internet permission at all; the Updates link opens your browser.
- It never asks for a password or token, and its score does not replace your judgment.
- Revoking a permission stops future access; it does not guarantee deletion of data an app already received.

### Install and updates

- **The only official source:** [GitHub Releases](https://github.com/eslamhafez1412/PrivGuard/releases) — download the latest APK there.
- **Automatic updates with Obtainium:** import [`privguard-obtainium.json`](privguard-obtainium.json) into Obtainium, open the [direct add link](obtainium://app/%7B%22id%22%3A%22com.eslam.privguard%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Feslamhafez1412%2FPrivGuard%22%2C%22author%22%3A%22Eslam%20Hafez%22%2C%22name%22%3A%22PrivGuard%22%7D) after installing Obtainium, or add it manually: Add App, then paste `https://github.com/eslamhafez1412/PrivGuard`.
- **SHA-256:** published in the release notes for each release on GitHub Releases. Documented example for v1.4.4 (`PrivGuard-v1.4.4-release.apk`): `61f90ef78debec679bf0e2e77bd147b1af1c0d05f3838eff898bd09fba4fb1d4`

### Verify the SHA-256

Download the APK from the release page, hash it with `sha256sum PrivGuard-vX.Y.Z-release.apk` on Linux/macOS or `Get-FileHash` on Windows (replace X.Y.Z with the version you downloaded), and compare it with the fingerprint in that same release's notes; they must match exactly.

### Source code and build

Full source: https://github.com/eslamhafez1412/PrivGuard — to build: JDK 17 and the Android SDK, then `./gradlew assembleDebug`; the debug APK lands in `app/build/outputs/apk/debug/app-debug.apk`.

### Build and run

Requirements: JDK 17 and the Android SDK (or Android Studio).

```bash
git clone <repository-url>
cd <repository-folder>
./gradlew assembleDebug
```

The debug APK is produced at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

To install directly on a connected phone with USB debugging enabled:

```bash
./gradlew installDebug
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

### Project structure

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/eslam/privguard/
│   ├── MainActivity.kt               # Entry point, UI hosting only
│   ├── AppLanguage.kt                # In-app Arabic/English language switcher
│   ├── SecurityScanner.kt            # Scan engine, risk scoring, mismatch & abandonment
│   ├── AuditLogic.kt                 # Pure logic: usage/split/audit index
│   ├── NewAppInstallReceiver.kt      # New-install monitor and alerts
│   ├── InstallNotifier.kt            # New-install notification (requested/granted)
│   ├── ReportExporter.kt             # Text report generation and sharing
│   ├── data/
│   │   ├── AuditDatabase.kt          # Room local database
│   │   ├── AuditRepository.kt        # Scan, persist, new-install fallback
│   │   └── ConsentGate.kt            # Unified consent gate
│   └── ui/
│       ├── AuditScreen.kt            # App list and risk cards
│       ├── AuditViewModel.kt         # Screen state, search, filters
│       ├── EnhancedDashboard.kt      # Audit index, scope and quick stats
│       ├── DisclosureDialog.kt       # Pre-scan privacy disclosure dialog
│       └── Theme.kt                  # PrivGuard identity colors
└── res/
    ├── values/strings.xml            # English strings
    ├── values-ar/strings.xml         # Arabic strings
    └── xml/file_paths.xml            # FileProvider paths for report sharing

docs/
├── architecture-diagram.png          # Architecture diagram
├── store-listing.md                  # Google Play store listing
├── pre-launch-checklist.md           # Pre-launch checklist
└── store/
    ├── app-icon-512.png              # Store icon 512×512
    └── feature-graphic-1024x500.png  # Feature graphic 1024×500
```

### Tech stack

- Kotlin 2.0 and Jetpack Compose (Material 3)
- Room 2.6.1 for local storage, Kotlin Coroutines
- `minSdk 26` (Android 8.0) · `targetSdk 36` · `compileSdk 36`
- Gradle Wrapper 8.13 and Android Gradle Plugin 8.9.1

---

### اتجرّب على إيه؟ · Tested on

| الجهاز / Device | أندرويد / Android | النسخة / Version |
|---|---|---|
| OPPO Reno6 5G | Android 12 (ColorOS 12) | 1.4.0 |

التطبيق يدعم أندرويد 8.0 (API 26) فأحدث. لو جرّبته على جهاز تاني، افتح Issue باسم الجهاز وإصدار أندرويد ونتيجتك ونضيفه هنا.

### توضيحات مهمة

- **تطبيقات النظام:** بريف جارد بيستثني تطبيقات النظام كلها من الفحص (أي تطبيق معلّم كتطبيق نظام في أندرويد)، فالقائمة فيها التطبيقات اللي ثبّتها بنفسك بس، عشان النتيجة تبقى مركزة وقابلة للتصرف. التطبيقات المثبتة مسبقًا من الشركة المصنعة والمعلّمة كتطبيقات نظام مش هتظهر.
- **لو رفضت صلاحية سجل الاستخدام (`PACKAGE_USAGE_STATS`):** الفحص الأساسي بيشتغل عادي ودرجات الخطورة بتتحسب من الصلاحيات الممنوحة، لكن كشف التطبيقات المهجورة وزيادة درجتها بيقف، وبتظهر بطاقة تنبيه أعلى الشاشة بتشرح كده وفيها زر للتفعيل لو حبيت.

---

### Tested on

| Device | Android | Version |
|---|---|---|
| OPPO Reno6 5G | Android 12 (ColorOS 12) | 1.4.0 |

PrivGuard supports Android 8.0 (API 26) and above. Tried it on another device? Open an issue with the device, Android version, and your result, and we will add it here.

### Important clarifications

- **System apps:** PrivGuard excludes all system apps from the audit (any app flagged as a system app by Android), so the list only contains apps you installed yourself and stays focused and actionable. Manufacturer pre-installed apps flagged as system apps will not appear.
- **If you decline usage access (`PACKAGE_USAGE_STATS`):** the basic audit still works and risk scores are calculated from granted permissions, but abandoned-app detection and its score boost are disabled, and a warning card at the top of the screen explains this with a button to enable it if you wish.

## فيديو العرض · Demo video

▶️ [شاهد فيديو عرض بريف جارد (34 ثانية)](docs/privguard-demo.mp4) — مركّب من لقطات حقيقية من التطبيق.

▶️ [Watch the PrivGuard demo video (34s)](docs/privguard-demo.mp4) — composed from real in-app screenshots.

## لقطات الشاشة · Screenshots

| عربي | English |
|---|---|
| ![شاشة إفصاح بريف جارد](docs/screenshots/ar-4-disclosure.jpg) | ![PrivGuard disclosure screen](docs/screenshots/en-4-disclosure.jpg) |
| ![لوحة بريف جارد](docs/screenshots/ar-1-dashboard.jpg) | ![PrivGuard dashboard](docs/screenshots/en-1-dashboard.jpg) |
| ![تطبيق مهجور](docs/screenshots/ar-2-abandoned.jpg) | ![Abandoned app](docs/screenshots/en-2-abandoned.jpg) |
| ![فلتر كاميرا وميكروفون](docs/screenshots/ar-3-camera-mic.jpg) | ![Camera and mic filter](docs/screenshots/en-3-camera-mic.jpg) |

## Contributing & Security · المساهمة والأمان

- [CONTRIBUTING.md](CONTRIBUTING.md) — how to contribute / كيفية المساهمة
- [SECURITY.md](SECURITY.md) — security policy / سياسة الأمان

## License · الترخيص

GNU General Public License v3.0 (GPL-3.0) — see [LICENSE](LICENSE). Copyright © 2026 **Eslam Hafez**.

الترخيص: GNU GPL v3 (GPL-3.0) — راجع ملف [LICENSE](LICENSE). حقوق النشر © 2026 **Eslam Hafez**.

PrivGuard — بريف جارد · Developer / المطوّر: **Eslam Hafez**
