# علي وعبودي — Scholars 2

**التطبيق التعليمي لعلي (KG2) وعبودي (Grade 2)**

تطبيق تعليمي مستقل يعمل دون اتصال بالإنترنت (Offline-first) لعلي وعبودي. يستضيف Android التطبيق باستخدام Kotlin، بينما واجهة المتعلم الفعلية تعمل عبر WebView لمطابقة تجربة Vercel. يستخدم محرك تعلم مشتركاً مع مسارين منفصلين لكل طفل؛ بحيث تبقى المواد والأنشطة والمحاولات والتقدم والتوصيات مستقلة.

> **اللغة:** العربية هي لغة هذا الدليل والوثائق الأساسية. يمكن فتح [الدليل الإنجليزي الكامل](README.en.md) عند الحاجة. داخل التطبيق، تُعرض واجهات ولي الأمر باللغة التي يختارها (اتباع لغة الجهاز / English / العربية)، بينما تظل أنشطة الطفل باللغة الإنجليزية وفق تصميم التعلم المعتمد.

## حالة المشروع

- **الفرع الأساسي:** main، وهو المصدر المعتمد لتطبيق Android وموقع الويب والمحتوى.
- **الدمج:** PR [#16](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/pull/16) لميزات محرك التعلم وLearning Studio، وPR [#17](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/pull/17) لإدارة التقييمات بواسطة ولي الأمر، كلاهما مدمج. مراجعة تقرير الكود الحالية محفوظة في PR #28، وتُراجع قبل دمجها.
- **مصدر الكود المنشور:** main بعد دمج PR #16 و#17؛ آخر APK منشور هو Preview v0.3.0 من commit dafa2ea. قيمة المصدر الحالية في فرع المراجعة هي versionName 0.3.4 / versionCode 8 ولم تُنشر بعد.
- **Android CI:** آخر تشغيل ناجح موثق على main هو [run #46535970165](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46535970165). مسار المراجعة يضيف lint وRoom schema v3 واختبارات الجسر قبل اعتماده.
- **Content Validation:** نجح [run #46536423969](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46536423969) على الالتزام الرئيسي الحالي.
- **APK Debug:** نجح بناء وتسليم [run #46535970163](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46535970163)، والإصدار 0.3.0 / versionCode 4.
- **موقع الويب:** [https://aas2-web.vercel.app](https://aas2-web.vercel.app)؛ نشر Vercel للالتزام الحالي Ready.
- **إدارة التقييمات:** أُدمجت في PR #17 وأُغلق Issue #14. التعريفات والنتائج ورمز PIN محلية في المتصفح، ولا توجد مزامنة سحابية.
- **التوقيع والإنتاج:** نشر Production-signed APK أصبح يدوياً فقط عبر workflow_dispatch؛ لا يُنشر إصدار تلقائياً عند تعديل ملفات المصدر أو workflow.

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

- **الإصدار:** 0.3.0 — versionCode 4.
- **Application ID:** com.asimalimikial.aas2.
- **نوع الحزمة:** Debug Preview للاختبار الشخصي، وليست نسخة إنتاجية موقعة.
- **الحجم:** 63,798,539 bytes (نحو 60.8 MiB).
- **[تنزيل APK v0.3.0 — GitHub Release](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/download/v0.3.0-preview.1/Ali-Aboudy-Scholars-0.3.0-preview.1.apk)**.
- **SHA-256:** `6b1f9af1f0002d7db7a0081ac31966d25976730adbd87e229475fbb6fd1b31d5`.
- **[ملف checksum الرسمي](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/releases/download/v0.3.0-preview.1/Ali-Aboudy-Scholars-0.3.0-preview.1.apk.sha256)**.
- **[نسخة التسليم الاحتياطية](https://raw.githubusercontent.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/delivery/apk-debug-v0.3.0-54-dafa2ea4/Ali-Aboudy-Scholars-2-v0.3.0-debug.apk)** (SHA-256: `651ab4608b8a4ee204fbeaa882e37223ace0615b44080ab65519d5c4c9b98ff8`).
- **[سجل بناء وتسليم APK #46535970163](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46535970163)**.
- **[Android CI #46535970165](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46535970165)**.

**تنبيه:** هذه نسخة Debug وليست Production-signed. نجاح CI والمحاكي لا يغني عن اختبار التثبيت والصوت والصور وForce Stop على هاتف Android فعلي قبل اعتماد إصدار إنتاجي. لم تتغير مفاتيح التوقيع أو Package ID.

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
