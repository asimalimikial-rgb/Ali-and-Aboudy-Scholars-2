# علي وعبودي — Scholars 2

**التطبيق التعليمي لعلي (KG2) وعبودي (Grade 2)**

تطبيق تعليمي مستقل يعمل دون اتصال بالإنترنت (Offline-first) لعلي وعبودي. يستضيف Android التطبيق باستخدام Kotlin، بينما واجهة المتعلم الفعلية تعمل عبر WebView لمطابقة تجربة Vercel. يستخدم محرك تعلم مشتركاً مع مسارين منفصلين لكل طفل؛ بحيث تبقى المواد والأنشطة والمحاولات والتقدم والتوصيات مستقلة.

> **اللغة:** العربية هي لغة هذا الدليل والوثائق الأساسية. يمكن فتح [الدليل الإنجليزي الكامل](README.en.md) عند الحاجة. داخل التطبيق، تُعرض واجهات ولي الأمر باللغة التي يختارها (اتباع لغة الجهاز / English / العربية)، بينما تظل أنشطة الطفل باللغة الإنجليزية وفق تصميم التعلم المعتمد.

## حالة المشروع

- **الفرع الأساسي:** `main` هو المصدر المعتمد لتطبيق Android وموقع الويب والمحتوى.
- **آخر دمج:** PR [#29](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/pull/29) لإصلاحات حفظ التقدم، وPR [#30](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/pull/30) لتقوية أمان إعادة ضبط بيانات المتعلم وعزل جلسات التدريب؛ كلاهما مدمج في 5 ديسمبر 2026.
- **آخر Commit على main:** `fc6f7e176b38a136cb49c21b3ff6638ac6d55334`.
- **Android CI:** نجح [run #47501196553](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/47501196553)، بما يشمل JVM tests وAndroid lint وتجميع Debug وAndroidTest والتحقق من Room schema v1–v4 واختبارات API 35 emulator.
- **Content Validation:** نجح [run #47501196439](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/47501196439) على آخر main.
- **أحدث APK Preview:** الإصدار v0.3.4-preview.1، بُني من آخر Commit اجتاز Android CI، وهو Debug للاختبار على الهاتف وليس Production-signed.
- **موقع الويب:** [https://aas2-web.vercel.app](https://aas2-web.vercel.app).
- **الإصدار الإنتاجي السابق:** v0.3.4، منشور في 1 ديسمبر 2026. لا يُستبدل مفتاح التوقيع أو Package ID.
- **التوقيع والنشر الإنتاجي:** مسار منفصل يدوي عبر `workflow_dispatch`؛ يتحقق من بصمة شهادة التوقيع قبل النشر، ثم يرفق APK الموقّع داخل GitHub Release باسم `Ali-Aboudy-Scholars-2-v<VERSION_NAME>.apk` (مثال: `Ali-Aboudy-Scholars-2-v0.3.5.apk`). ملفات Debug وArtifacts مخصصة للاختبار وCI وليست ملف التسليم النهائي.
- **تدقيق الأذونات:** لا يطلب التطبيق حالياً أي Android permissions؛ راجع [تقرير تدقيق الأذونات](docs/android-permissions-audit-v0.3.5.md).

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

## أحدث نسخة Android متاحة للاختبار

- **الإصدار:** 0.3.4 Preview 1 — versionCode 8.
- **Application ID:** `com.asimalimikial.aas2`.
- **نوع الحزمة:** Debug Preview قابلة للتثبيت، وليست نسخة Production-signed.
- **حجم APK:** 64,176,378 bytes.
- **[تنزيل APK v0.3.4-preview.1](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/download/v0.3.4-preview.1/Ali-Aboudy-Scholars-0.3.4-preview.1.apk)**.
- **SHA-256:** `0eb2644f77094d913d47bb44821cc27a4c4f68e66efa50a88d039a2756485b46`.
- **[ملف checksum الرسمي](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/download/v0.3.4-preview.1/Ali-Aboudy-Scholars-0.3.4-preview.1.apk.sha256)**.
- **[سجل نشر Preview #47501674200](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/47501674200)**.
- **[Android CI #47501196553](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/47501196553)**.

**تنبيه:** هذه نسخة Debug للاختبار الشخصي وليست بديلاً عن الإصدار الإنتاجي الموقّع. نجاح CI والمحاكي لا يثبت اختبار الهاتف الفعلي؛ يجب اختبار التثبيت وتجربة الطفلين والصوت والصور وحفظ التقدم على الهاتف قبل اعتماد الإصدار النهائي.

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
