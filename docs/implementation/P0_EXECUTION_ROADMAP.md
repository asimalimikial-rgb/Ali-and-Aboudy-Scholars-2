# خطة التنفيذ المتوازي — AAS2

تاريخ البدء: 2026-11-30
فرع العمل: `feat/learning-engine-and-source-adoption`
قاعدة العمل: `main` دون تعديل مباشر.

## مسارات التنفيذ

### P0-A — استمرارية حالة السؤال (تنفيذ أولي في PR #16)
- أُضيفت استعادة حالة آخر إجابة مسجلة من Room بحسب learner + activity + pack id/version.
- تُستعاد الإجابة الصحيحة أو الخاطئة والتغذية الراجعة وعدد الأخطاء المتتالية بعد إعادة إنشاء Compose/process.
- أُضيفت اختبارات لعزل الطفلين والـ pack version واستعادة المحاولة الأولى والنجاح والخطأ النهائي.
- لا توجد Room migration؛ يعتمد الحل على أعمدة snapshot الموجودة في schema v2.
- لا يزال حفظ موضع الدرس/ترتيب النشاط الكامل (lesson-level cursor) عملاً لاحقاً؛ هذه الخطوة تستعيد حالة السؤال الجاري فقط.
- الحفاظ على سياسة المحاولتين.

### P0-B — مواءمة كتالوج الكتب
- مقارنة bookId وruntimeMappedActivities وunit/lesson mapping مع content packs الفعلية.
- لا تُغيّر status أو أعداد التغطية قبل تحديد دلالة كل حقل ومصدره.
- إضافة validator يمنع اختلاف counts والمراجع غير الموجودة، ويصدر تقريراً يميز authored عن runtime mapped وعن Additional Practice.

### P1-A — Spaced Retrieval
- تنفيذ أولي deterministic مشتق من سجل المحاولات، دون Room migration.
- الخطأ due now؛ الصحيح بمساعدة +1 يوم؛ الاسترجاع المستقل يوسع 1/3/7/14/30 يوماً.
- هذه فواصل تجريبية وليست عتبات علمية ثابتة؛ تُعاير بعد بيانات استخدام ومراجعة تربوية.
- لا تتغير سياسة المحاولتين.

### P1-B — معايرة الإتقان
- إبقاء عتبات الإتقان provisional.
- حساب الإتقان على skill-level عبر أنشطة مستقلة وجلسات متعددة.
- عدم اعتبار hints أو تكرار نفس السؤال دليلاً مكافئاً للاسترجاع المستقل.

### P2 — تجربة الطفل وولي الأمر
- إعادة تصميم Phonics، والألعاب، والرسم والتتبع، ودفتر الأخطاء.
- لوحة ولي الأمر تعرض اتجاهات ومهارات وتوصيات قصيرة، لا تصنيفات عقابية أو streak pressure.
- الأنشطة مرتبطة بمهارة ودرس ومصدر؛ لا أسئلة/إجابات تولد وقت التشغيل.

## بوابات الدمج
- لا تعديل على main مباشرة.
- لا نسخ أصول قبل توثيق الترخيص على مستوى الأصل.
- لا تغيير بنك الأسئلة أو بيانات الكتب دون content validation.
- CI وUnit Tests وContent Validation كلها مطلوبة.
- مراجعة PR والتقرير قبل الدمج.
- لا تغييرات في Package ID أو signing أو مفاتيح التوقيع.

## الحالة
- تم إنشاء الفرع المستقل من main.
- أضيفت أول نسخة من SpacedReviewScheduler واختباراته إلى الفرع.
- سجل اعتماد المصادر والخطة موجودان في docs/implementation.
- لم يتم الدمج أو نشر إصدار.


## تحديث التنفيذ المتوازي — 30 نوفمبر 2026

- اكتمل Android CI السابق على commit `159c50a` بنجاح، بما في ذلك JVM وDebug APK وRoom وAndroid emulator tests.
- حُسّن تقرير مطابقة الكتب ليستخدم `docs/data/learning-library.json` مرجعاً canonical: book-level `activityIds` هي الإسناد الصريح، وlesson-level IDs يجب أن تطابقها. الاستدلال من skill-to-lesson أصبح تشخيصاً فقط ولا يُستخدم لتعيين كتاب.
- نتيجة المقارنة الأولية: KG2 لديه 139 نشاطاً في runtime، منها 103 إسناد صريح إلى الكتب، و36 نشاطاً إضافياً/غير مسند. Grade 2 لديه 367 نشاطاً، منها 249 إسناداً صريحاً، و118 نشاطاً إضافياً/غير مسند. كل الـ352 IDs الصريحة موجودة في runtime، ولا توجد تكرارات أو اختلافات بين book-level وlesson-level في بيانات المرجع التي فُحصت.
- أضيف `PhonicsCoverageAnalyzer.kt` واختباراته: فحص segmentation صريح للكلمات مع graphemes التي سبق تدريسها، دون تخمين pronunciation أو إدخال محتوى خارجي.
- أضيف `PORTING_LEDGER.md` لتوثيق المصدر، والميزة، وطبقة AAS2 المستهدفة، وطريقة التكييف، والقيود القانونية.
- هذه التغييرات على الفرع فقط. CI الجديد مطلوب قبل اعتبارها validated؛ PR #16 يبقى Draft ولا merge حتى انتهاء المراجعة.


## تصحيح الحالة والتحقق — 30 نوفمبر 2026

هذا القسم الأحدث supersedes أي وصف سابق متعارض في هذه الخطة:

- PR #16 الحالي مفتوح كـ Draft على الفرع `feat/learning-engine-and-source-adoption`، والرأس الذي جرى التحقق منه هو `a6c5af962771317f271d2824b7a24ec15fafeaac`.
- Android CI run [46442432150](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46442432150) اكتمل بنجاح. جميع خطوات JVM unit tests، وتجميع Debug APK وInstrumentation APK، وRoom schema verification، وAndroid API 35 emulator instrumentation tests كانت `completed/success`.
- Content validation run [46442432444](https://github.com/asimalimikial-rgb/Ali-and-Aboudy-Scholars-2/actions/runs/46442432444) اكتمل بنجاح، بما في ذلك catalog/media validation، وcatalog-to-pack diagnostic، وbook coverage، وJavaScript syntax، وweb book-to-lesson mapping.
- Vercel status على الرأس الحالي Success، ومعاينة الفرع Ready: https://aas2-web-git-feat-learning-engine-and-source-adoption-mikial.vercel.app
- لا توجد inline review threads أو submitted PR reviews في الفحص الحالي. تعليق PR الوحيد المرئي هو تعليق Vercel bot الخاص بالمعاينة، وليس فشلاً برمجياً.
- وصف PR السابق الذي يقول إن اختبارات المحاكي ما زالت قيد التشغيل أصبح قديماً؛ يجب تحديثه ليعكس نجاح run أعلاه.
- لا تزال اختبارات process-death/force-stop على جهاز فعلي، ومراجعة UX المرئية، واستكمال Phonics Studio والصوت Offline، وتوسعة Parent Dashboard وError Notebook وWord Collector وLearning Coach، ومعايرة فواصل المراجعة تربوياً، بوابات مستقلة لم تُثبت بعد.
- لا يوجد APK Release نهائي ولا دمج إلى main في هذه المرحلة. نجاح Debug APK compilation لا يساوي إصداراً موقعاً ومختبراً للتوزيع.


## تقوية تحقق استعادة الجلسة — 30 نوفمبر 2026

- أثناء مراجعة مسار الاستعادة، ظهر أن السياسة السابقة تتحقق من وجود معرفات الأنشطة وعدم تكرارها وصحة المؤشر، لكنها لا تقارن قائمة الأنشطة المحفوظة بالترتيب canonical للدرس/المجال الحالي.
- عولجت الفجوة بإضافة `expectedActivityIds` إلى `LearningSessionCheckpointPolicy`؛ يجب أن تتطابق قائمة checkpoint وترتيبها تماماً مع القائمة المتوقعة التي يعيد بناءها `LearningExperienceScreen` من حزمة المحتوى.
- أضيف فحص توافق المجال مع الكتاب المحفوظ، حتى لا يستعاد مسار يجمع domain وbook غير متطابقين.
- أضيف اختبار JVM يرفض queue بترتيب مختلف أو عضوية مختلفة، ويقبل المطابقة الدقيقة.
- التغييرات على الفرع فقط، ولا تمس بنك الأسئلة أو Room schema أو سياسة المحاولتين.
- Android CI وContent Validation مطلوبان على أحدث commit بعد هذا الإصلاح قبل تسجيله Verified.
