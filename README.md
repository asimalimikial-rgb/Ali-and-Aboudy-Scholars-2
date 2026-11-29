# علي وعبودي — Scholars 2

**التطبيق التعليمي لعلي (KG2) وعبودي (Grade 2)**

تطبيق تعليمي مستقل يعمل دون اتصال بالإنترنت (Offline-first)، ويجمع تطبيق Android أصلياً وتجربة ويب مرافقة. يستخدم محرك تعلم مشتركاً مع مسارين منفصلين لكل طفل؛ بحيث تبقى المواد والأنشطة والمحاولات والتقدم والتوصيات مستقلة.

> **اللغة:** العربية هي لغة هذا الدليل والوثائق الأساسية. يمكن فتح [الدليل الإنجليزي الكامل](README.en.md) عند الحاجة. داخل التطبيق، تُعرض واجهات ولي الأمر باللغة التي يختارها (اتباع لغة الجهاز / English / العربية)، بينما تظل أنشطة الطفل باللغة الإنجليزية وفق تصميم التعلم المعتمد.

## حالة المشروع

- **الفرع الأساسي:** `main`، وهو المصدر المعتمد لتطبيق Android وموقع الويب والمحتوى.
- **عمليات الدمج الأخيرة:** PR [#13](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/pull/13) لتصحيح كتالوج الويب، ثم PR [#10](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/pull/10) لإضافة الانتقال المباشر للسؤال التالي بعد الإجابة الصحيحة. تم دمج PR #10 في `main` بالالتزام [`ce6eca3`](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/commit/ce6eca3c9d5f78b3078120d9c3374974ceef0581)، واجتاز فرعه Android CI #467.
- **موقع الويب:** [https://aas2-web.vercel.app](https://aas2-web.vercel.app).
- **التحقق من المحتوى:** نجح Content Validation رقم [#207](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46281710644) على الالتزام المشار إليه.
- **ميزة إدارة الاختبارات بواسطة ولي الأمر:** ما زالت قيد التطوير، ومسجلة في [Issue #14](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/issues/14).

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

- آخر APK متاح حالياً هو `0.2.0` — `versionCode 3`، وقد بُني قبل دمج PR #10؛ لذلك لا يحتوي على تحديث التنقل الجديد.
- **إصدار Preview جديد بعد دمج PR #10 لم يُنشر بعد**؛ يجب بناء APK من `main` بعد الدمج والتحقق منه قبل نشره.
- نوع الحزمة الحالية: **Debug Preview** للاختبار الشخصي، وليست نسخة إنتاجية موقعة.
- حجم APK: نحو 63.7 MB.
- [تنزيل APK](https://raw.githubusercontent.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/delivery/apk-debug-47-7403876c/Ali-Aboudy-Scholars-2-v0.2.0-debug.apk).
- [ملف SHA-256](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/blob/delivery/apk-debug-47-7403876c/SHA256SUMS.txt).
- [سجل بناء Android CI #47](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46278488373).

**تنبيه الإصدار:** لا يُعلن إصدار إنتاجي (Production Release) قبل اجتياز بوابات الاختبار ومراجعة المحتوى والتجربة على جهاز Android فعلي. إعدادات التوقيع والإنتاج تبقى كما هي ولا تُغيّر ضمن تحديث التوثيق.

## طريقة عمل التطبيق

- تعلم دون اتصال بالإنترنت (Offline-first)؛ لا يحتاج المسار التعليمي الأساسي إلى حساب أو خدمة سحابية.
- تطبيق Android أصلي باستخدام Kotlin وJetpack Compose.
- تخزين محلي باستخدام Room وDataStore.
- حزم محتوى JSON ذات إصدارات، مع التحقق من سلامة المحتوى والوسائط.
- فصل بيانات علي عن عبودي، بما في ذلك المحاولات والتقدم.
- محاولتان للإجابة عن السؤال؛ وبعد المحاولة الثانية الخاطئة تظهر الإجابة الصحيحة.
- لوحة ولي الأمر تعرض مؤشرات كل طفل بصورة مستقلة.
- المحتوى التعليمي والوسائط أصلية أو مرخصة؛ لا تُنسخ صفحات الكتب أو نصوصها أو رسومها المحمية.

## البنية التقنية

- **Android:** Kotlin، Jetpack Compose، Room، DataStore.
- **المحتوى:** JSON versioned content packs.
- **الويب:** كتالوج تعلم وملفات محلية قابلة للتخزين المؤقت Offline cache.
- **الاختبارات:** JVM unit tests، والتحقق من المحتوى والوسائط، واختبارات Android على المحاكي؛ ويجب التمييز بينها وبين اختبار الجهاز الفعلي.

## التحقق والبناء

المتطلبات: JDK 17، وAndroid SDK Platform 35، وGradle 8.11.1.

```bash
gradle :app:testDebugUnitTest
```

تشغّل GitHub Actions اختبارات Kotlin، وتجميع تطبيق Debug وملفات Android Test، والتحقق من مخططات Room، واختبارات المحاكي عند تفعيل مسار CI المناسب.

## سياسة المشروع

- هذا المستودع خاص بمشروع **AAS2-NEW**، وهو مستقل عن المستودع القديم `Ali-andd-aboudy-scholars`.
- `main` هو الفرع الأساسي الحالي. الفروع التاريخية محفوظة ولا تُستبدل أو تُحذف لمجرد توحيد المصدر.
- لا تغيّر Package ID أو صلاحيات Android أو إعدادات التوقيع أو مفاتيح التوقيع دون طلب ومراجعة منفصلين.
- لا تنقل ملفات أو محتوى من المستودع القديم إلى هذا المشروع تلقائياً.
- لا تُعلن أن مراجعة تربوية أو اختبار جهاز فعلي قد اكتمل ما لم يوجد دليل موثق.

## الدليل باللغة الإنجليزية

للاطلاع على التفاصيل التقنية والتاريخ الكامل وسجل الإصدارات باللغة الإنجليزية، افتح [README.en.md](README.en.md).
