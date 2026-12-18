# علي وعبودي — Scholars 2

**التطبيق التعليمي لعلي (KG2) وعبودي (Grade 2)**

تطبيق تعليمي مستقل يعمل دون اتصال بالإنترنت (Offline-first) لعلي وعبودي. يستضيف Android التطبيق باستخدام Kotlin، بينما واجهة المتعلم الفعلية تعمل عبر WebView لمطابقة تجربة Vercel. يستخدم محرك تعلم مشتركاً مع مسارين منفصلين لكل طفل؛ بحيث تبقى المواد والأنشطة والمحاولات والتقدم والتوصيات مستقلة.

> **اللغة:** العربية هي لغة هذا الدليل والوثائق الأساسية. يمكن فتح [الدليل الإنجليزي الكامل](README.en.md) عند الحاجة. داخل التطبيق، تُعرض واجهات ولي الأمر باللغة التي يختارها (اتباع لغة الجهاز / English / العربية)، بينما تظل أنشطة الطفل باللغة الإنجليزية وفق تصميم التعلم المعتمد.

## حالة المشروع

- **الفرع الأساسي:** `main` هو المصدر المعتمد لتطبيق Android وموقع الويب والمحتوى.
- **آخر دمج:** PR [#31](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/pull/31) دُمج في 18 ديسمبر 2026، ويشمل تجهيز v0.3.5، وتقوية التحقق من مسار التوقيع والنشر، وتحديث التوثيق.
- **Android CI:** نجح [PR run #50275152765](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/50275152765)، بما يشمل JVM tests وAndroid lint وتجميع Debug وAndroidTest والتحقق من Room schema واختبارات API 35 emulator.
- **Content Validation:** نجح [main run #50276020107](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/50276020107) على Commit الدمج.
- **أحدث إصدار إنتاجي:** [v0.3.5](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/tag/v0.3.5)، versionCode 9، وApplication ID هو `com.asimalimikial.aas2`.
- **[تنزيل APK الإنتاجي الموقّع v0.3.5](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/download/v0.3.5/Ali-Aboudy-Scholars-2-v0.3.5.apk)** — الحجم 60,133,167 bytes.
- **SHA-256:** `cc868410e21e0589e39c29ee00288a99fabf14cab40ade1e47f1e1252acc0fa3` (بصمة ملف الإصدار المسجلة في GitHub).
- **مسار بناء ونشر الإصدار الموقّع:** [run #50276173073](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/50276173073) اكتمل بنجاح؛ وتحقق من بصمة شهادة التوقيع وبيانات package/version داخل APK قبل النشر.
- **موقع الويب:** [https://aas2-web.vercel.app](https://aas2-web.vercel.app).
- **تدقيق الأذونات:** لا يطلب التطبيق حالياً أي Android permissions؛ راجع [تقرير تدقيق الأذونات](docs/android-permissions-audit-v0.3.5.md).
- **اختبار الهاتف الفعلي:** ما زال اختبار Force Stop واستعادة التقدم وعزل بيانات المتعلمين مطلوباً على هاتف حقيقي؛ نجاح CI والمحاكي لا يعني أن الاختبار اليدوي قد تم.

### مسارات التعلم والكتب

| المتعلم | المرحلة | الكتب / المسارات | الأنشطة المرتبطة |
|---|---|---|---:|
| علي | KG2 | Hop, Skip and Jump Senior KG | 46 |
| علي | KG2 | Maths Xpress Senior KG | 41 |
| علي | KG2 | My World Discovery (مسار مرافق) | 16 |
| عبودي | Grade 2 | English World Level 2 | 52 |
| عبودي | Grade 2 | Mathematics Level 2A | 24 |
| عبودي | Grade 2 | Mathematics Level 2B | 24 |
| عبودي | Grade 2 | Macmillan Science Level 2 | 134 |
| عبودي | Grade 2 | Maths Xpress Book 2 | 15 |

هذه الأعداد تمثل الأنشطة المرتبطة بالكتب والدروس في كتالوج الويب، ولا تمثل إجمالي بنك الأسئلة أو الأنشطة الإضافية غير المرتبطة بعد.

## أحدث إصدار Android متاح للتثبيت

- **الإصدار الإنتاجي:** 0.3.5 — versionCode 9.
- **Application ID:** `com.asimalimikial.aas2`.
- **نوع الحزمة:** APK إنتاجي موقّع بشهادة الإصدار المعتمدة؛ تم التحقق من بصمة الشهادة قبل النشر.
- **[تنزيل APK الموقّع v0.3.5](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/download/v0.3.5/Ali-Aboudy-Scholars-2-v0.3.5.apk)**.
- **حجم APK:** 60,133,167 bytes.
- **SHA-256:** `cc868410e21e0589e39c29ee00288a99fabf14cab40ade1e47f1e1252acc0fa3`.
- **[صفحة GitHub Release v0.3.5](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/tag/v0.3.5)**.
- **[سجل بناء وتوقيع ونشر APK #50276173073](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/50276173073)**.

### نسخة Preview السابقة للاختبار

- **الإصدار:** v0.3.4-preview.1 — versionCode 8.
- **[تنزيل Debug Preview v0.3.4](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/download/v0.3.4-preview.1/Ali-Aboudy-Scholars-0.3.4-preview.1.apk)**.
- هذه نسخة Debug قديمة للاختبار، وليست ملف التسليم الحالي.

**ملاحظة قبول:** تم اجتياز اختبارات CI والمحاكي والتحقق من توقيع APK. لكن اختبار Force Stop واستعادة تقدم الطفلين على هاتف حقيقي لم يُنفذ بعد، ويظل مطلوباً قبل اعتبار قبول الهاتف الفعلي مكتملاً.

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:cc4d817dce252967c2f76a81a90b3623d5504392f533d649cfc3307bd5531f67 -->

قبل اعتماد الإصدار، اختبر حفظ تقدم التدريب على هاتف Android فعلي. استخدم **Force Stop (فرض الإيقاف)** من إعدادات التطبيق، ثم أعد فتحه وتحقق من استعادة التقدم. اتبع [قائمة التحقق الكاملة](README.en.md#required-physical-device-acceptance--force-stop-persistence) لفحص الإجابة المحفوظة وعدم تكرار المحاولات، وكرّر الاختبار للمتعلم الآخر للتأكد من بقاء تقدمهما منفصلاً.

<!-- /coderabbit-ai-generated:v1 -->

## طريقة عمل التطبيق

- تعلم دون اتصال بالإنترنت (Offline-first)؛ لا يحتاج المسار التعليمي الأساسي إلى حساب أو خدمة سحابية.
- حاوية Android باستخدام Kotlin وJetpack Compose، وواجهة المتعلم الحالية عبر WebView للمحافظة على التطابق مع Vercel.
- Room هو مصدر الحقيقة لتقدم الممارسة داخل Android؛ ويُستخدم localStorage فقط لمعاينة المتصفح/Vercel. DataStore لإعدادات التطبيق.
- حزم محتوى JSON ذات إصدارات، مع التحقق من سلامة المحتوى والوسائط.
- فصل بيانات علي عن عبودي، بما في ذلك المحاولات والتقدم.
- محاولتان للإجابة عن السؤال؛ وبعد المحاولة الثانية الخاطئة تظهر الإجابة الصحيحة.
- لوحة ولي الأمر تعرض التقدم والمراجعات، وبداخلها Error Notebook للأخطاء التي تحتاج مراجعة.
- Learning Coach يرتب التوصيات: الأخطاء المتكررة، المراجعات المستحقة، ثم المهارات الجديدة.
- Learning Studio يضم Phonics Studio وWord Collector وأوضاع Sound Safari وWord Builder وNumber Trail.
- الصوت الإنجليزي Offline: 2,976 ملف OGG تغطي 496 نشاطاً بسرعة 70%.
- المحتوى التعليمي والوسائط أصلية أو مرخصة؛ لا تُنسخ صفحات الكتب أو نصوصها أو رسومها المحمية.
- بيانات التقييمات المخصصة محلية في المتصفح، منفصلة عن دقة التدريب والإتقان، ولا تتم مزامنتها بين الأجهزة.

## البنية التقنية

- **Android:** Kotlin host، WebView learner runtime، Room لتقدم الممارسة، وDataStore لإعدادات التطبيق.
- **المحتوى:** JSON versioned content packs.
- **الويب:** كتالوج تعلم وملفات محلية قابلة للتخزين المؤقت Offline cache.
- **الاختبارات:** JVM unit tests، والتحقق من المحتوى والوسائط، واختبارات Android على المحاكي؛ ويجب التمييز بينها وبين اختبار الجهاز الفعلي.

## التحقق والبناء

المتطلبات: JDK 17، وAndroid SDK Platform 35، وGradle 8.11.1.

```bash
gradle :app:testDebugUnitTest
```

تشغّل GitHub Actions اختبارات Kotlin وAndroid lint، وتجميع تطبيق Debug وملفات Android Test، والتحقق من مخططات Room، واختبارات API 35 على المحاكي. اختبار الهاتف الفعلي يظل بوابة قبول منفصلة.

## سياسة المشروع

- هذا المستودع خاص بمشروع **AAS2-NEW**، وهو مستقل عن المستودع القديم `Ali-andd-aboudy-scholars`.
- `main` هو الفرع الأساسي الحالي. الفروع التاريخية محفوظة ولا تُستبدل أو تُحذف لمجرد توحيد المصدر.
- لا تغيّر Package ID أو صلاحيات Android أو إعدادات التوقيع أو مفاتيح التوقيع دون طلب ومراجعة منفصلين.
- لا تنقل ملفات أو محتوى من المستودع القديم إلى هذا المشروع تلقائياً.
- لا تُعلن أن مراجعة تربوية أو اختبار جهاز فعلي قد اكتمل ما لم يوجد دليل موثق.

## الدليل باللغة الإنجليزية

للاطلاع على التفاصيل التقنية والتاريخ الكامل وسجل الإصدارات باللغة الإنجليزية، افتح [README.en.md](README.en.md).
