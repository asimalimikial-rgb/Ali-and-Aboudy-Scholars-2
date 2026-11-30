# سجل نقل وتكييف الكود — AAS2

تاريخ التحديث: 2026-11-30  
الفرع: `feat/learning-engine-and-source-adoption`

## منهجية النقل

الهدف هو نقل المكوّنات البرمجية المفيدة لا نقل التطبيقات كما هي. لكل مشروع نحدد الوظيفة المطلوبة، ونراجع الكود والترخيص والاعتماديات، ثم نعيد بناء الجزء المناسب داخل طبقات AAS2 الحالية. لا نُدخل Flutter أو React أو Web APIs إلى تطبيق Android لمجرد أن المصدر يستخدمها، ولا ننقل بيانات أو قصصاً أو صوراً أو صوتاً مع ترخيص الكود.

## سجل التكييف الفعلي

| المصدر | النمط البرمجي المفيد | تطبيقه داخل AAS2 | نوع النقل والحالة |
|---|---|---|---|
| [Brightleap](https://github.com/brightleap-app/brightleap) — MIT | مراجعات Due أولاً، ثم محتوى جديد، ثم المراجعات المستقبلية؛ جلسات قصيرة وغير عقابية | `SpacedReviewScheduler.orderSkillsForSession` مع اختبارات ترتيب Due → Unseen → Future، وجدولة learner/skill من سجل Room | إعادة تنفيذ أصلية في Kotlin؛ لم تُنسخ ملفات JavaScript أو بيانات Year 6 |
| [Yara Reads](https://github.com/finereli/yarareads) — كود MIT، والقصص/الصور/الصوت منفصلة | فحص تغطية grapheme صريح للكلمات ضمن progression | `GraphemeCoverageAnalyzer` يتحقق من segmentation صريح للكلمة ومن أن كل grapheme سبق تدريسه؛ هو coverage gate فقط ولا يثبت phoneme correspondence أو pronunciation؛ اختبارات للحروف المركبة، والمقاطع غير المدروسة، وصحة التقسيم | تكييف للمفهوم في Kotlin؛ لا نسخ قصص أو صور أو تسجيلات أو قاموس خارجي |
| [Phonix](https://github.com/ajanec01/phonix) — MIT | فصل curriculum عن repository/service/progress/audio، مع اختبارات لكل طبقة | الحفاظ على فصل تعريف المحتوى في ContentPack، ومنطق التعلم في learning، والحفظ في data، والعرض في ui؛ لا إدخال Flutter أو نقل Dart | اعتماد معماري وتكييف تدريجي؛ لم يُنسخ كود Dart |
| [Read Steps](https://github.com/Squidly1408/read-steps) — MIT | placement ثم learner path وتقدم محلي | مرشح لمرحلة لاحقة: تحديد مستوى غير عقابي يوجّه الطفل إلى نشاط مناسب، مع حفظ النتيجة محلياً | لم يُنفذ بعد؛ لا قصص أو Web Speech API أو browser storage |
| [Buzzphonics](https://github.com/hellodeborahuk/buzzphonics) — MIT للكود | Sound chart وبطاقات المطابقة البصرية | مرشح لبناء Phonics Studio بواجهة Compose وبصور AAS2 الأصلية | لم تُنقل أيقونات Freepik أو التسجيلات؛ لا كود UI منقول بعد |
| [Phonicorn](https://github.com/onatm/phonicorn) — MIT للكود | بطاقة كلمة منظمة: spelling / IPA / sound segments | مرشح لتوسيع بطاقة الكلمة بعد مراجعة IPA والنطق حسب العمر | لا تُنقل بيانات الكلمات أو الصوت قبل تدقيق مصدرها |
| [Kolibri](https://github.com/learningequality/kolibri) — MIT للكود | Offline-first content channels، فصل الحزم عن runtime | الاستفادة من مبدأ حزم المحتوى الثابتة والتحقق المحلي وتحديث المحتوى دون اعتماد الشبكة في وقت التعلم | مرجع معماري؛ لا نسخ منصة Python/Django إلى Android |
| [Phonics Pronunciation Coach](https://github.com/alfredang/phonicsapp_android) | Android Compose، تسجيلات Offline، تمييز أصوات | مرجع UX/تقني فقط | لم يُعثر على LICENSE للكود؛ ممنوع النسخ حتى يثبت الترخيص |

## قرارات الاستبعاد

- GCompris: AGPL-3.0؛ لا يُنقل كوده أو أصوله إلى AAS2 في هذا المسار.
- Open Source Phonics: CC BY-NC-SA 4.0؛ لا تُدمج مواده في التطبيق.
- PhET وOpenStax وCK-12: شروط NC أو قيود توزيع/استخدام؛ تُستخدم للمقارنة التربوية فقط وفق السجل القانوني.
- تسجيلات Phonicademy: لا تُستخدم إلا إذا أمكن إثبات أن الملف من المجموعة المرخصة، مع attribution داخل التطبيق؛ لا توزيع مستقل ولا AI training.
- أي مصدر لا يملك LICENSE واضحاً: لا نسخ للكود حتى إثبات الحق.

## ضوابط هندسية عند كل Port

1. **Boundary mapping:** تحديد الطبقة المقابلة في AAS2 قبل كتابة الكود (content / learning / data / ui / media).
2. **Dependency audit:** استبدال الاعتماديات غير المناسبة بـ AndroidX/Kotlin الموجودة، وعدم إضافة مكتبة جديدة دون ضرورة.
3. **Domain adaptation:** تكييف الوظيفة لعمر KG2 وGrade 2، ولتعريفات النشاط والمهارة الحالية؛ لا نقل محتوى مستويات عمرية أخرى.
4. **Offline-first:** لا تتطلب الوظيفة اتصالاً أثناء التعلم، ولا تعتمد Web Speech أو خدمات TTS سحابية.
5. **Data safety:** فصل learnerId وcontentPackId/version؛ عدم خلط تقدم علي وعبودي.
6. **Compatibility:** لا تغيير لسياسة المحاولتين، أو بنك الأسئلة، أو Room schema، أو package/signing configuration دون قرار مستقل.
7. **Tests:** اختبارات domain قبل ربط Compose، ثم اختبارات integration/Android.
8. **Attribution:** عند نسخ كود MIT فعلياً، يُحفظ نص LICENSE وحقوق المؤلف وNOTICE المناسب. لا يكفي ذكر اسم المشروع في README.
9. **Content rights:** ترخيص الكود لا يغطي تلقائياً الصور أو الصوت أو القصص أو الخطوط أو بيانات الكلمات.
10. **Review gate:** لا merge إلى main قبل مراجعة diff ونجاح CI وContent Validation.

## النتيجة الحالية

- نُفذت جدولة مراجعة زمنية وترتيب queue في Kotlin، مع اختبارات.
- نُفذت أداة domain لفحص تغطية grapheme في الكلمات، مع اختبارات.
- لم تُنسخ ملفات كود خارجية حرفياً في هذه التغييرات؛ التكييف الحالي مستقل ومخصص لبنية AAS2.
- لم تُنقل أصول صوت/صورة/قصص خارجية.
- ما زال دمج Phonics Studio، placement، parent dashboard، والرسم/التتبع ضمن الأعمال التالية.


## تحديث حالة التنفيذ — 1 ديسمبر 2026

- تم تدقيق التنفيذ الحالي على فرع العمل: شاشة Parent Dashboard موجودة وتعرض مؤشرات المحاولات والدقة والأنشطة والدروس والمراجعة ومهارات الطفل؛ المطلوب تحسينها وتوسيعها.
- تم تنفيذ Offline audio للأنشطة الإنجليزية عبر `OfflineAudioController` وربطه في `ActivityRenderer`. تدقيق الملفات recursive أثبت وجود 2,976 ملف OGG بحجم إجمالي 47,339,154 bytes.
- Content Validation يثبت تغطية 496 نشاطاً إنجليزياً بمقاطع prompt وoption وcorrect feedback وincorrect feedback، مع فحص manifest والملفات وSHA-256 والنصوص. لا توجد مراجع صوتية مفقودة لهذه الأنشطة.
- Phonics Studio المستقلة لم تُنفذ بعد؛ أداة grapheme coverage لا تعادلها.
- Error Notebook وWord Collector وLearning Coach ليست لها واجهات مستقلة حتى الآن، وتظل في قائمة التنفيذ.
- لا تنسخ أي صوت أو صور من مشروع سابق؛ استخدم الأصول الحالية المرخصة/الموثقة فقط.


## تصحيح حالة الميزات — 1 ديسمبر 2026

هذا السجل يحل محل العبارات السابقة التي قالت إن الوحدات التالية لم تُنفذ:
- Learning Coach أصبح مرتبطاً بمحرك توصية review-first في MainActivity.kt وLearningCoachRecommendationEngine.kt.
- Learning Studio أضيفت إلى واجهة الطفل وتشمل Phonics Studio المعتمدة على الوسوم الصريحة، Word Collector المحفوظ في DataStore لكل متعلم، وSound Safari / Word Builder / Number Trail المعتمدة على الأنشطة الحالية.
- Error Notebook أضيفت إلى Parent Dashboard من سجل Room وقائمة ReviewQueue.
- لا يوجد نسخ حرفي لكود أو أصول من مشاريع خارجية؛ لا تزال حدود الترخيص لكل asset منفصلة عن ترخيص الكود.
- Android CI على commit 4b5b599 نجح في JVM tests والتجميع وفحوص Room/SHA، لكن PersonalBookShelfFlowTest أخفق بمهلة Compose. نُقل زر Learning Studio إلى ما بعد قائمة المجالات، وأضيف وصف تشخيصي للاختبار، ويعاد تشغيل CI. لا تُعلن النتيجة نهائية قبل نجاح rerun.
- اختبار إضافي للتحقق من استمرار Word Collector وعزل المتعلمين أضيف إلى instrumentation.
- لم تُضف Room migration أو dependency جديدة أو محتوى/أسئلة أو أصول خارجية.


## إغلاق سجل النقل — 1 ديسمبر 2026

- Learning Coach وLearning Studio وPhonics Studio وWord Collector وSound Safari وWord Builder وNumber Trail وError Notebook نُفذت في PR #16 ودُمجت إلى main.
- Android CI run 46535280450 نجح بالكامل على commit 6009467، بما في ذلك اختبار واجهة PersonalBookShelfFlowTest بعد نقل زر Learning Studio إلى ما بعد Switch learner، واختبار استمرار كلمات Word Collector وعزلها لكل طفل.
- Android CI على main run 46535970165 نجح؛ Content Validation run 46536423969 نجح.
- Parent assessment manager دُمج في PR #17، ونجح Content Validation run 46536168053. النتائج مستقلة عن practice progress وتخزن محلياً في المتصفح.
- APK v0.3.0 / versionCode 4 نُشر في GitHub pre-release tag v0.3.0-preview.1 عبر run 46536727942. APK Debug وليس production-signed.
- لا توجد PRs أو Issues مفتوحة. الفروع التاريخية محفوظة.
- الحدود الوحيدة غير القابلة للتحقق سحابياً: اختبار الهاتف الفعلي، ومعايرة فواصل المراجعة تربوياً. لا تُعلن هذه الخطوات مكتملة دون دليل.
