# PrivGuard — Google Play Listing + Data Safety + Permissions Justification

Developer: Eslam Hafez  
Package: `com.eslam.privguard`  
License: GNU GPL v3  
Privacy Policy: https://eslamhafez1412.github.io/PrivGuard/privacy-policy.html  
Privacy contact: eeslamhafez@gmail.com

## 1) Google Play Listing — English

### App name (26 characters)
PrivGuard: Privacy Auditor

### Short description (79 characters)
See what permissions your apps request, and protect your privacy—fully offline.

### Full description
PrivGuard is an Android privacy and permission auditing tool that works 100% on-device. No accounts. No servers. No ads. No tracking. And no INTERNET permission at all.

What does PrivGuard do?
- Lists your user-installed apps and their sensitive permissions in plain language
- Separates requested permissions from actually granted permissions
- Calculates an advisory risk score for each app
- Detects apps abandoned for 30+ days that still hold sensitive permissions
- Detects category / permission mismatches
- Alerts you about newly installed apps requesting sensitive permissions; if background work is blocked, the alert may arrive through the on-open fallback when you open PrivGuard
- Takes you to system settings to review permissions yourself
- Lets you export an audit report only when you share it yourself

Privacy first:
No scan runs before you accept the privacy disclosure on first launch. If you decline, the app closes and no scan takes place. Audit results are stored on your device only. Uninstalling the app removes its local data with it.

Important:
PrivGuard never revokes any permission automatically, because Android does not allow it. It detects, warns, and routes you to settings. The decision is yours. The risk score is advisory, not a final verdict on any app's intent. PrivGuard is open source under GNU GPL v3.

## 2) Google Play Listing — Arabic

### اسم التطبيق (24 حرفًا)
بريف جارد: مدقق الخصوصية

### الوصف المختصر
اعرف تطبيقاتك بتطلب إيه من صلاحيات، واحمي خصوصيتك من غير إنترنت.

### الوصف الكامل
بريف جارد أداة أندرويد لتدقيق الخصوصية والصلاحيات، وتعمل بالكامل على جهازك. مفيش حسابات، ولا خوادم، ولا إعلانات، ولا تتبع، ومفيش صلاحية INTERNET أصلًا.

بيعمل إيه؟
- يعرض التطبيقات اللي ثبّتها بنفسك وصلاحياتها الحساسة بلغة واضحة
- يفرّق بين الصلاحيات المطلوبة والممنوحة فعليًا
- يحسب درجة خطورة إرشادية لكل تطبيق
- يكتشف التطبيقات المهجورة من 30 يوم أو أكثر ولسه معاها صلاحيات حساسة
- يكتشف عدم التوافق بين نوع التطبيق وصلاحياته
- ينبّهك بالتطبيقات الجديدة اللي بتطلب صلاحيات حساسة؛ ولو شغل الخلفية اتحجب، ممكن التنبيه يوصل بالمسار الاحتياطي عند فتح بريف جارد
- ينقلك لإعدادات النظام عشان تراجع الصلاحيات بنفسك
- يصدّر تقرير التدقيق بس لما تشاركه بنفسك

الخصوصية أولًا:
مفيش أي فحص قبل ما توافق على إفصاح الخصوصية عند أول تشغيل. لو رفضت، التطبيق بيقفل ومفيش فحص بيحصل. نتائج التدقيق بتتخزن على جهازك بس، ومسح التطبيق بيمسح بياناته المحلية معاه.

مهم:
بريف جارد ما بيلغيش أي صلاحية تلقائيًا، لأن أندرويد ما بيسمحش بكده. هو بيكتشف وينبّه وينقلك للإعدادات، والقرار قرارك. درجة الخطورة إرشادية، مش حكم نهائي على نية أي تطبيق. بريف جارد مفتوح المصدر برخصة GNU GPL v3.

## 3) Data Safety — Google Play Console

| Question | Answer |
|---|---|
| Does the app collect any data? | No — does not collect any data |
| Does the app share any data? | No — does not share any data |
| Is data encrypted in transit? | N/A — no data transmitted; no INTERNET permission |
| Can users request deletion? | Local data is deleted by uninstalling the app |
| Target audience | Not directed at children under 13 |
| Does the app use ads? | No |
| Data types to select | NONE for all data types |

Consistency check: the manifest contains no INTERNET permission, and there are no ads or analytics SDKs. Data Safety must match the Privacy Policy exactly.

## 4) QUERY_ALL_PACKAGES — Justification

PrivGuard is a privacy and permission auditor. Its core function is to list user-installed apps and their sensitive permissions, separate requested from granted permissions, calculate an advisory risk score, and detect abandoned apps and category mismatches. This is impossible without QUERY_ALL_PACKAGES. The app works fully offline, collects no data, and has no INTERNET permission.

### Other permissions
- PACKAGE_USAGE_STATS (optional): knows when each app was last opened, to detect abandoned apps. The basic audit works without it, and it works only if the user enables it in system settings.
- POST_NOTIFICATIONS (optional, Android 13+): alerts about newly installed apps requesting sensitive permissions and sends a user-requested test notification. An install alert may arrive at install time or through the on-open fallback if background work is blocked; delivery before opening PrivGuard is not promised.

## 5) Privacy Policy link for Play Console
https://eslamhafez1412.github.io/PrivGuard/privacy-policy.html
