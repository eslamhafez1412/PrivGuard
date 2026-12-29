# الخصوصية · Privacy — PrivGuard

بريف جارد يعمل محليًا بالكامل على جهازك: لا حسابات، لا خوادم، لا إعلانات، لا أدوات تتبع، وصول الإنترنت فيه لتشيك التحديث الاختياري على GitHub فقط وقابل للإيقاف من داخل التطبيق، ولا تغادر أي بيانات هاتفك.

- لا يعمل أي فحص قبل موافقتك على إفصاح الخصوصية — بما فيه فحص الخلفية عند تثبيت تطبيق جديد.
- يقرأ قائمة التطبيقات المثبتة منك (تطبيقات النظام مستثناة) وصلاحياتها الحساسة لعرضها لك وحساب درجة الخطورة، ويفصل في التنبيهات بين الصلاحيات المطلوبة والممنوحة فعليًا.
- سجل الاستخدام اختياري لاكتشاف التطبيقات المهجورة؛ بدونه يعمل الفحص الأساسي.

### الصلاحيات الثلاث التي يطلبها بريف جارد

| الصلاحية | سببها | اختيارية أم لازمة؟ |
|---|---|---|
| `QUERY_ALL_PACKAGES` | عرض التطبيقات التي ثبّتها بنفسك وفحص صلاحياتها الحساسة بعد موافقتك على إفصاح الخصوصية. | لازمة للفحص الأساسي |
| `PACKAGE_USAGE_STATS` | معرفة آخر مرة فُتح فيها كل تطبيق لاكتشاف التطبيقات المهجورة، ولا تعمل إلا إذا فعّلتها بنفسك من إعدادات النظام. | اختيارية — بدونها يعمل الفحص الأساسي |
| `POST_NOTIFICATIONS` | إرسال تنبيهات التطبيق الجديد والإشعار التجريبي الذي تطلبه بنفسك. قد يصل تنبيه التثبيت عبر المسار الاحتياطي عند فتح التطبيق إذا حُجب في الخلفية، فلا نعد بوصوله قبل فتح التطبيق. | اختيارية — رفضها يوقف الإشعارات ولا يوقف الفحص |
- نتائج الفحص تُحفظ محليًا على الجهاز فقط (Room) لاكتشاف التطبيقات الجديدة.
- لا يطلب كلمة سر أو توكن أبدًا، ولا يجمع أو يشارك أي بيانات مع أي طرف ثالث.
- تصدير التقرير يتم بيدك أنت عبر مشاركة أندرويد، ولا يُرسل تلقائيًا لأي مكان.
- هذه الصفحة مستضافة على GitHub Pages، وقد تُطبَّق سياسة خصوصية GitHub على زيارتك للصفحة نفسها، وهذا منفصل تمامًا عن التطبيق الذي لا يتصل بالإنترنت.
- التطبيق غير موجّه للأطفال دون 13 سنة، ولا يجمع بيانات من أي مستخدم.
- للتواصل بشأن الخصوصية: eeslamhafez@gmail.com · https://github.com/eslamhafez1412/PrivGuard/issues

---

PrivGuard works entirely on your device: no accounts, no servers, no ads, no tracking SDKs, and there is no internet permission at all; the in-app Updates link opens your browser — no data ever leaves your phone.

- No scan runs before you accept the privacy disclosure — including the background new-install check.
- It reads your user-installed apps (system apps excluded) and their sensitive permissions to show them to you and score risk, separating requested from actually granted permissions in alerts.
- Usage access is optional, used only to flag abandoned apps; the basic audit works without it.

### The three permissions PrivGuard requests

| Permission | Why it is needed | Optional or required? |
|---|---|---|
| `QUERY_ALL_PACKAGES` | Listing the apps you installed yourself and auditing their sensitive permissions after you accept the privacy disclosure. | Required for the basic audit |
| `PACKAGE_USAGE_STATS` | Knowing when each app was last opened, to detect abandoned apps. It works only if you enable it yourself in system settings. | Optional — the basic audit works without it |
| `POST_NOTIFICATIONS` | Sending new-app alerts and the test notification you request yourself. A new-install alert may arrive through the on-open fallback if it was blocked in the background, so we do not promise delivery before you open the app. | Optional — declining it stops notifications, not the audit |
- Audit results are stored locally on-device only (Room) to detect newly installed apps.
- It never asks for a password or token, and collects or shares no data with any third party.
- Report export happens only when you share it yourself through Android sharing.
- This page is hosted on GitHub Pages, and GitHub's privacy policy may apply to your visit to the page itself; this is entirely separate from the app, which does not connect to the internet.
- The app is not directed at children under 13 and does not collect data from any user.
- Privacy contact: eeslamhafez@gmail.com · https://github.com/eslamhafez1412/PrivGuard/issues

المطوّر / Developer: Eslam Hafez · الرخصة / License: GNU GPL v3
